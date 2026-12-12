# Segurança dos serviços no ambiente dev

Este documento descreve a fronteira de confiança atual entre Keycloak,
Autenticação, Identidade, Pagamentos, Cofre e os containers de desenvolvimento.
Ele não substitui revisão de firewall, balanceador ou regras de rede da nuvem.

## Emissor de JWT

Há dois serviços Docker distintos na stack: `eickrono-keycloak` é o servidor
Keycloak e emite os access tokens OIDC/JWT; `eickrono-autenticacao` é a API
Java que coordena fluxos e expõe endpoints. O JAR `modulo-eickrono-keycloak` é
uma extensão carregada pelo servidor Keycloak, não um segundo emissor. A API de
Autenticação não mantém outro assinador local de access tokens.
`eickrono-identidade-servidor`, Pagamentos e Cofre validam tokens emitidos pelo
mesmo Keycloak.

O `X-Device-Token` usado pelo app é uma credencial opaca, não um JWT. Identidade
gera um valor aleatório e persiste um HMAC dele; essa credencial não muda quem é
o emissor OIDC.

As APIs de Autenticação e Identidade validam assinatura, validade, emissor
esperado e audiência do serviço. Pagamentos também exige a audiência
`eickrono-pagamento-servidor` e o escopo `pagamentos:operar`. O Cofre exige JWT
de serviço com a audiência própria, escopos separados para leitura/gravação e
isolamento pelo `sub`, além de mTLS. Uma rota pública de login/cadastro é uma
exceção deliberada e limitada; as demais rotas permanecem autenticadas ou
negadas por padrão.

A consulta de entitlement do THIMISU usa o escopo opcional
`pagamentos:entitlement:consultar`, definido nos realms não produtivos para o
cliente técnico `thimisu-backend`. Esse escopo inclui a audiência de Pagamentos
e autoriza somente a rota de consulta; não substitui nem concede o escopo geral
`pagamentos:operar`. A integração permanece desativada no backend até a
configuração de banco, HTTPS/mTLS e endpoint por ambiente.

A consulta de falhas terminais Stripe usa outra identidade: o client confidencial
`suporte-pagamentos`, com somente o escopo opcional
`pagamentos:webhooks:consultar`, audiência `eickrono-pagamento-servidor` e
tokens vinculados ao certificado mTLS (`cnf.x5t#S256`). Em dev, o client foi
provisionado no realm fonte e no Keycloak ativo; emissão real confirmou `azp`,
aud, escopo e thumbprint do certificado. O certificado próprio é gerado por
`gerar_certificados.sh --servico suporte-pagamentos`. Não existe ainda consumidor de suporte. A rota HTTPS/mTLS real de Pagamentos
retornou 200 com evento terminal sintético em PostgreSQL efêmero; UUID
desconhecido retornou 404 e certificado ausente/divergente retornou 401. O teste
usou tabela mínima manual, sem Flyway ou evento real de gateway. Não aplicar o client/segredo de dev a outros ambientes.

## Pendência crítica: autenticação OAuth com senha

O único uso restante de `grant_type=password` (ROPC) é o login humano: o fluxo
encaminha a senha da pessoa usuária ao Keycloak, e os clientes públicos
`app-flutter-*` mantêm `directAccessGrantsEnabled=true` nos realms. O
[RFC 9700](https://www.rfc-editor.org/rfc/rfc9700.html#section-2.4) determina
que ROPC não deve ser usado. A migração do login para Authorization Code com
PKCE continua pendente; não desligue Direct Access Grants antes dela, pois o
login atual deixaria de funcionar.

A Admin API do Keycloak já não usa `admin-cli`, usuário ou senha de
administrador no serviço. `ClienteAdministracaoCadastroKeycloakHttp` usa o
cliente confidencial `eickrono-autenticacao-admin` no realm `eickrono`, com
`client_credentials`. A conta de serviço recebe somente `manage-users`,
`query-users` e `view-users` do cliente `realm-management`; não recebe funções
do realm `master`. Os templates de realm declaram esse cliente e as mesmas
funções. O Compose entrega o segredo próprio do cliente à API e ao Keycloak por
variáveis separadas por ambiente. Em dev, o cliente real já foi provisionado:
a emissão do token e uma consulta à Admin API responderam HTTP 200. Essa
validação confirma OAuth e permissões do cliente administrativo, não vínculo do
JWT a certificado. O listener HTTPS do Keycloak dev usa
`KC_HTTPS_CLIENT_AUTH=request` e confia na CA local de backchannel: solicita
certificado cliente, mas não o exige para todos os fluxos. O cliente
`thimisu-backend` está configurado com
`tls.client.certificate.bound.access.tokens=true`; assim, o Keycloak vincula
seus access tokens ao certificado apresentado no token endpoint pelo claim RFC
8705 `cnf.x5t#S256`. Pagamentos compara esse thumbprint ao certificado folha do
handshake TLS. Em dev, o token real com audiência e escopo de entitlement foi
validado no listener HTTPS/mTLS de Pagamentos: o certificado correspondente
passou pela autenticação e chegou à rota sem controller (404), pois a
persistência estava desligada no smoke; sem certificado ou com outro
certificado confiável, a resposta foi 401. Pagamentos
usou uma URL JWKS local para buscar as chaves, mantendo o `iss` canônico do
Keycloak e sem publicar a porta na rede. HML/STG e a rota de negócio com
persistência habilitada ainda não foram validados.

HML e STG ainda precisam importar/provisionar o cliente no Keycloak em execução,
validar as operações e reiniciar a API com o segredo correspondente. Produção
precisa receber um segredo aleatório exclusivo pelo mecanismo de implantação e
passar pela mesma validação antes do rollout. Não reutilize segredos entre
ambientes. Preserve TOTP no fluxo interativo e só desligue Direct Access Grants
depois de migrar e testar o login humano. Até essa migração e a validação dos
ambientes restantes, a autenticação ainda não deve ser considerada pronta para
produção.

A task definition STG da Identidade também deixou de injetar a referência antiga
à senha administrativa do Keycloak, que o código da Identidade não consumia. O
segredo original no Secrets Manager não foi removido nem alterado.

## Certificados e mTLS

TLS protege o canal; o certificado de servidor identifica o destino e o
certificado cliente mTLS identifica o serviço chamador. São usos diferentes.
No dev, os arquivos de certificado e as chaves privadas ficam na pasta local
`infraestrutura/dev/certificados`, fora do Git, com montagem somente leitura
nos containers. O Cofre não guarda o próprio certificado/chave nem as chaves
necessárias para o cliente iniciar a conexão com ele: essa dependência seria
circular. O bootstrap inicial do Keycloak no Cofre é autorizado por um
certificado cliente mTLS específico.

Os certificados não são renovados a cada transação nem há rotação automática
configurada hoje. A política operacional deve renová-los antes da expiração e
imediatamente se houver suspeita de comprometimento ou mudança de função. A
troca deve permitir um período curto de confiança sobreposta entre a nova CA ou
certificado e o anterior, atualizar keystores/truststores e validar a conexão
antes de retirar o material antigo. Em produção, use uma PKI interna com
renovação automatizada e distribuição controlada; não copie certificados de
dev.

## Portas e redes Docker de dev

Uma porta publicada sem endereço de host pode ser exposta em todas as
interfaces. Por isso, a configuração atual limita o Compose direto a
`127.0.0.1`; o script de preparação do iPhone substitui o binding pelo IP local
do Mac para os listeners HTTPS usados pelo app. Esse acesso à rede local é
intencional e deve ficar ativo somente enquanto o teste físico for necessário.
O Docker publica portas em todas as interfaces quando o endereço do host é
omitido; os bindings explícitos seguem a
[documentação oficial do Docker](https://docs.docker.com/engine/network/port-publishing).

Autenticação, Identidade, Keycloak, Thimisu e PostgreSQL conversam pelos nomes
de serviço em redes Docker privadas. As portas mTLS ficam só nos containers;
PostgreSQL, Radar PostgreSQL, depuradores e MailHog ficam publicados apenas em
loopback. Cofre e Radar não publicam portas de API no host. A configuração das
portas está em `infraestrutura/dev/docker-compose.yml`, nos Compose dos outros
projetos e no guia [servicos-docker-dev.md](servicos-docker-dev.md).

As portas HTTPS de Keycloak, Autenticação, Identidade/avatar e Thimisu são as
únicas que o app de iPhone precisa alcançar. O script faz binding no endereço
local escolhido; o roteador/firewall do Mac ainda deve impedir encaminhamento
dessas portas para a Internet.

## Limites conhecidos fora de dev

- Os Compose de HML e STG não publicam mais portas JDWP ou MailHog, e Swagger e
  OpenAPI estão desabilitados. Ainda usam HTTP em algumas conexões internas
  com Keycloak e publicam listeners de aplicação. Não exponha essas stacks
  fora de redes privadas enquanto a migração TLS e o filtro de entrada não
  forem concluídos.
- Pagamentos agora exige HTTPS, JWT e certificado cliente mTLS no perfil
  `prod`. Ainda não há Compose nem provisionamento de runtime de Pagamentos; o
  perfil deve falhar se certificados, truststore ou emissor não forem
  fornecidos.
- O perfil HML do Thimisu Backend contém credenciais fixas no arquivo de
  configuração versionado
  [`application-hml.yml`](../../eickrono-thimisu-backend/modulos/thimisu-backend/src/main/resources/application-hml.yml).
  Os valores foram preservados; não exponha esse perfil até migrá-los para
  segredos de implantação obrigatórios.
- As variáveis de ambiente do backend não ficam automaticamente visíveis a um
  visitante do site, mas o administrador do Docker consegue inspecionar a
  configuração dos containers. Segredos de produção devem ser montados como
  Docker Secrets/arquivos protegidos ou fornecidos por um gerenciador de
  segredos, e nunca compilados no app Flutter nem impressos em logs. O Compose
  monta cada segredo somente nos serviços autorizados; veja a
  [documentação oficial](https://docs.docker.com/compose/how-tos/use-secrets/).
- Existe uma credencial de provedor com aparência de segredo de produção em
  `documentacao/SEGREDOS_LOCAIS.md`. Ela não foi alterada. Confirme a validade,
  revogue/rotacione se ainda puder ser usada e retire-a do histórico publicado
  antes de compartilhar o repositório.

## Validação desta revisão

Esta revisão valida as configurações locais e os testes dos módulos citados;
ela não representa pentest, auditoria de cloud, firewall externo ou certificação
de segurança. Consulte os comandos e resultados registrados na resposta da
revisão antes de considerar qualquer ambiente pronto para produção.
