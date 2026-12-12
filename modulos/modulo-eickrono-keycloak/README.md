# Modulo Eickrono Keycloak

Esta pasta contém customizações do Keycloak/RH-SSO utilizadas pela Eickrono:

- `temas-login-ptbr`: temas de login totalmente em português.  
- `mapeamentos-atributos`: mapeamentos adicionais de claims e atributos.  
- `configuracoes-fapi`: políticas de PAR/JAR/JARM, mTLS e client policies.  
- `scripts-spi`: código Java/JS para integrações via SPI.

O módulo gera um JAR com utilidades compartilhadas e serve como ponto de empacotamento para as customizações do servidor de autorização.

Os exports operacionais de realms por ambiente ficam em
`../../autorizacao/realms` e são consumidos pelo Compose e pelo Docker.

## Papel na arquitetura móvel canônica

No fluxo móvel atual:

- a borda pública final do app pertence ao domínio de `autenticacao`, não a
  este módulo diretamente;
- este módulo sustenta a parte de Keycloak/RH-SSO do ecossistema, com credenciais, tokens, `required actions`, políticas de cliente e refresh;
- a `identidade` deve ficar apenas em backchannel interno quando ainda for
  necessária durante a migração;
- login, recuperação de senha e demais fluxos sensíveis continuam
  centralizados na autenticação.

Observação estrutural:

- a existência atual de `modulo-eickrono-autenticacao` neste repositório
  deve ser lida como estado físico transitório do código;
- qualquer referência a `api-contas-eickrono` neste repositório deve ser lida
  como histórico de extração ou como cliente técnico do Keycloak;
- a arquitetura alvo aprovada continua sendo `eickrono-autenticacao-servidor`
  como projeto simples, central e genérico, sem módulo interno de `contas`.

## SPI de senha derivada

Este módulo também fornece providers customizados para derivar a senha efetiva usada pelo Keycloak a partir de:

- `senha informada pelo usuario`
- `pepper` lido da variável de ambiente `EICKRONO_PASSWORD_PEPPER`
- `createdTimestamp` interno do usuário no Keycloak

Fórmula aplicada:

- `senha_efetiva = senha + pepper + createdTimestamp`

Providers registrados:

- `eickrono-username-password-form`
- `eickrono-registration-password`
- `eickrono-update-password`

Observação:

- os realms deste repositório já ligam os providers aos fluxos de browser, registro e `requiredActions`;
- o alias `UPDATE_PASSWORD` do realm aponta para `eickrono-update-password`, então reset de senha e required action passam pela derivação customizada;
- o `createdTimestamp` é garantido na criação do usuário e, se necessário, é materializado pela própria SPI antes da primeira gravação da credencial;
- a derivação usa apenas o `createdTimestamp` nativo do usuário; atributos livres como `data_criacao_conta` não participam mais desse cálculo;
- o `docker-compose` monta o JAR gerado em `/opt/keycloak/providers/modulo-eickrono-keycloak.jar`, então é preciso empacotar o módulo antes de subir o ambiente.

Empacotamento:

```bash
mvn -pl modulo-eickrono-keycloak -am package -DskipITs
```

## Client policy de refresh por device token

Este módulo também publica o executor de client policy `eickrono-device-token-refresh`.

Responsabilidade:

- interceptar `grant_type=refresh_token`;
- exigir o parâmetro adicional `device_token` no refresh;
- consultar a API pública de autenticação em `/api/conta/dispositivos/token/validacao/interna`;
- bloquear o refresh quando o dispositivo perdeu confiança.

Configuração esperada no ambiente do Keycloak:

- `EICKRONO_AUTENTICACAO_API_BASE_URL`
- `EICKRONO_INTERNAL_SECRET`
- `EICKRONO_IDENTIDADE_TIMEOUT_MS`
- `EICKRONO_INTERNO_MTLS_HABILITADO`
- `EICKRONO_INTERNO_MTLS_KEYSTORE_ARQUIVO`
- `EICKRONO_INTERNO_MTLS_KEYSTORE_SENHA`
- `EICKRONO_INTERNO_MTLS_TRUSTSTORE_ARQUIVO`
- `EICKRONO_INTERNO_MTLS_TRUSTSTORE_SENHA`

Observação de `mTLS`:

- este módulo usa `mTLS` como cliente ao consultar a API de identidade no refresh por `device token`;
- ele não sobe um endpoint próprio com `mTLS`;
- o detalhamento completo do fluxo e da geração de certificados está em `../../documentacao/guia-mtls.md`.

### Bootstrap do segredo OAuth do próprio Keycloak pelo Cofre

O executor pode obter `client_secret` do cliente `eickrono-keycloak` antes de
pedir o JWT. Habilite `EICKRONO_COFRE_BOOTSTRAP_HABILITADO=true` e informe
`EICKRONO_COFRE_API_BASE_URL` como URL HTTPS. Nesse modo, o valor local de
`EICKRONO_AUTENTICACAO_CLIENT_SECRET_INTERNO` é ignorado; o módulo chama
`GET /api/v1/bootstrap/keycloak/segredo` com o certificado mTLS existente e
usa a resposta em memória na requisição OAuth `client_credentials`.

O bootstrap não provisiona o cliente OAuth no banco do Keycloak. Na primeira
importação do realm, a implantação ainda fornece
`KEYCLOAK_CLIENT_EICKRONO_KEYCLOAK_SECRET`; o mesmo valor deve ser gravado no
Cofre por um provisionador autenticado. A opção remove somente a cópia de
runtime usada pelo SPI, não a configuração inicial do cliente no realm.

O servidor Cofre deve confiar na CA do certificado cliente e autorizar seu DN
RFC 2253. O truststore usado pelo módulo deve confiar no certificado servidor
do Cofre. A consulta ocorre sob demanda, sem impedir a inicialização do
Keycloak se o Cofre estiver indisponível; uma falha será tentada novamente na
próxima operação. O plugin mantém o segredo em memória depois da primeira
leitura bem-sucedida. A recarga por notificação ainda não existe; até ela ser
implementada, uma rotação exige reiniciar o Keycloak depois de atualizar o
segredo no Cofre e no cliente do realm.

Em dev, o bootstrap está habilitado por padrão no Compose. O Cofre local já
contém o segredo do serviço e a chamada de leitura foi validada por mTLS. O
Keycloak de dev usa `KC_HOSTNAME` igual a `KEYCLOAK_FRONTEND_URL` para manter o
claim `iss` igual quando os serviços acessam o OIDC pela rede interna HTTPS.
Esse fluxo é usado somente pela validação de `device token` no refresh; ele não
participa do login normal dos usuários nos aplicativos.

O realm versionado de dev inclui o resource server `eickrono-radar`, o cliente
de serviço `eickrono-cofre-servidor` com `radar:ocorrencias:criar` e o
provisionador `eickrono-cofre-provisionador-dev` com `cofre:escrever`. Os dois
clientes são exclusivos do backchannel; não habilite fluxo de login de usuário
nem reutilize seus segredos em outros ambientes.

O cliente `eickrono-pagamento-cofre` usa o mesmo `sub` para acessar os segredos
que pertencem ao serviço de Pagamentos. Os escopos `cofre:ler` e
`cofre:escrever` são opcionais e solicitados separadamente: leitura consulta
segredos próprios; gravação é usada para guardar e renovar tokens OAuth de
vendedores. Não conceda `cofre:excluir` a essa identidade. Manter o mesmo
sujeito é necessário porque o Cofre inclui o `sub` na chave de propriedade de
cada segredo. A configuração de dev está em
`autorizacao/realms/desenvolvimento-realm.json`.

### Rotação de segredo no Keycloak 26.8

O servidor e as dependências deste módulo foram atualizados para Keycloak
26.8.0. Nessa versão, a rotação de segredo de cliente é suportada e permite
manter dois segredos válidos durante uma janela de sobreposição. A
funcionalidade não gira segredos sozinha: uma política de cliente precisa ser
configurada e a rotação deve ser disparada por uma ação administrativa. O
intervalo do segredo anterior deve exceder o tempo máximo de propagação e
validação em todos os consumidores.

A política e a notificação durável do Cofre ainda não estão configuradas.
Antes de ativar, o fluxo precisa gravar o novo segredo no Cofre, acionar a
atualização do cliente no Keycloak, avisar o SPI, fazer o SPI buscar e validar
o segredo novo, confirmar a troca e só então permitir que o segredo anterior
expire. Atualizar o servidor, sozinho, não implementa essa coordenação. O dump
do banco dev deve ser preservado antes de qualquer atualização de versão; não
há rollback do esquema apenas trocando a imagem.

Se o bootstrap estiver desabilitado, o comportamento permanece o anterior e
`EICKRONO_AUTENTICACAO_CLIENT_SECRET_INTERNO` é obrigatório. O segredo nunca é
registrado em logs pelo módulo.

Os realms versionados já saem com:

- `clientProfiles` contendo `eickrono-device-token-refresh-profile`;
- `clientPolicies` contendo `eickrono-device-token-refresh-policy`;
- o cliente `app-flutter-local` marcado com `eickrono.device-token-refresh=true`.

## Provedores sociais versionados

Os exports versionados por ambiente agora carregam cinco brokers de identidade com aliases estáveis:

- `google` com `providerId=google`
- `apple` com `providerId=oidc`
- `facebook` com `providerId=facebook`
- `linkedin` com `providerId=linkedin-openid-connect`
- `instagram` com `providerId=instagram`

Observações operacionais:

- A documentação do módulo passa a adotar o padrão `KEYCLOAK_IDP_<APP>_<PROVEDOR>_<CREDENCIAL>`, usando `THIMISU` como slug de app nos exemplos operacionais.
- Apple entra como broker OIDC genérico e usa `clientSecret` no formato JWT, documentado na convenção `KEYCLOAK_IDP_<APP>_APPLE_CLIENT_SECRET_JWT`.
- Facebook segue o broker social nativo do Keycloak com `defaultScope=email`, o suficiente para o fluxo atual de autenticação social.
- Instagram continua no broker `instagram`, com `defaultScope=user_profile`, e permanece deprecated no Keycloak 26.5.5. Para o import aceitar `providerId=instagram`, o servidor precisa subir com `--features=instagram-broker`.
- O setup atual de `Instagram Business Login` / Graph API da Meta não está materializado nesses exports. Publicação, mensageria e permissões como `instagram_business_*` ou `pages_*` pedem integração dedicada no servidor, não apenas ajuste de broker social.
- Por causa disso, o app Flutter esconde temporariamente o caminho visual de `Instagram` e mantém apenas `Facebook` como login Meta exposto ao usuário final.
- Os valores `${KEYCLOAK_IDP_<APP>_*}` nos realms são placeholders de credencial. Em `infraestrutura/dev` e `infraestrutura/stg`, o startup do Keycloak passa por `render-realms.sh`, que substitui apenas esses placeholders antes do `--import-realm`.
- A renderização é seletiva de propósito: placeholders nativos do próprio Keycloak como `${username}` precisam continuar literais dentro do realm export.
- Os exemplos de `.env` em `infraestrutura/dev` e `infraestrutura/stg` já listam as chaves esperadas para facilitar esse preenchimento.

Teste do módulo:

```bash
mvn -pl modulo-eickrono-keycloak -am test
```
