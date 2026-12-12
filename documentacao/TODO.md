# TODO Local do Servidor de Autenticacao

Este arquivo e a agenda local do `eickrono-autenticacao-servidor`.

Ele nao substitui os documentos canonicos de migracao. Ele existe para:

- transformar a migracao em agenda executavel do repositorio;
- separar o que e prioridade de agora do que deve entrar depois;
- evitar que pendencias locais se percam no meio do backlog cross-service.

Documentos de referencia:

- [consolidado_migracao_autenticacao_identidade_thimisu.md](consolidado_migracao_autenticacao_identidade_thimisu.md)
- [matriz_migracao_autenticacao_identidade_thimisu_backend.md](matriz_migracao_autenticacao_identidade_thimisu_backend.md)
- [backlog_cross_service_autenticacao_oidc_dispositivo.md](backlog_cross_service_autenticacao_oidc_dispositivo.md)

## Como Ler Esta Agenda

- `Agora`: trabalho que faz sentido puxar imediatamente neste repositorio.
- `Proximo`: trabalho importante, mas que depende de estabilizar o que esta em andamento.
- `Depois da migracao`: pendencias relevantes, mas que nao devem roubar foco do corte arquitetural atual.
- `Observacao`: regra de leitura para nao misturar backlog local com backlog cross-service.

## Agora

### 0. Eliminar os fluxos OAuth de senha (ROPC)

O único uso restante de `grant_type=password` é o login humano, que encaminha a
senha da pessoa ao Keycloak. O RFC 9700 determina que ROPC não deve ser usado.
Desligar Direct Access Grants antes de migrar o login interrompe a autenticação.

Já foi substituído o acesso da Admin API: `ClienteAdministracaoCadastroKeycloakHttp`
usa `client_credentials` com o cliente dedicado
`eickrono-autenticacao-admin`, restrito ao realm Eickrono. Dev foi provisionado
e a emissão do token e consulta da Admin API responderam HTTP 200. O listener
HTTPS de dev solicita certificado cliente (`KC_HTTPS_CLIENT_AUTH=request`), mas
essa validação administrativa não usa JWT vinculado a certificado. O cliente
`thimisu-backend` está configurado com
`tls.client.certificate.bound.access.tokens=true`; uma emissão real com seu
certificado confirmou o claim RFC 8705 `cnf.x5t#S256` correspondente. Pagamentos
compara esse claim ao certificado folha do handshake. Em dev, o listener
HTTPS/mTLS de Pagamentos aceitou o token real vinculado: o certificado
correspondente passou pela autenticação e chegou à rota sem controller (404),
pois a persistência estava desligada no smoke; sem certificado ou com outro
certificado confiável, recebeu 401. O processo usou JWKS local e preservou o emissor canônico, sem expor a porta do
Keycloak na rede. A rota funcional com persistência habilitada e HML/STG ainda
precisam ser validados. Os templates de realm e Compose de dev/HML/STG também
foram atualizados; os segredos desses ambientes são distintos.

Próximas etapas:

- migrar o login humano para Authorization Code com PKCE no app e Keycloak;
- preservar MFA/TOTP no fluxo interativo;
- importar/provisionar e validar o cliente de serviço no Keycloak em execução
  de HML e STG, e iniciar a API com o segredo de cada ambiente;
- gerar e cadastrar um segredo exclusivo de produção no mecanismo de
  implantação antes do primeiro rollout de produção;
- concluir e documentar a migração do login humano e atualizar os guias desse
  fluxo;
- somente após migrar e testar o login, desativar Direct Access Grants nos
  clientes públicos de todos os realms.

Definição de pronto:

- nenhum serviço encaminha senha de usuário ou de administrador ao token endpoint;
- login e TOTP funcionam com Authorization Code + PKCE;
- chamadas Admin API usam identidade de serviço restrita ao realm Eickrono;
- Direct Access Grants ficam desligados em dev, HML, STG e produção.

### 1. Encerrar A Etapa 5 Da Migracao

Objetivo:

- sair de uma preparacao parcial da separacao de banco para uma operacao controlada por servico.

O que ja ficou pronto:

- `dev` e execucao do profile `stg` via Docker com variaveis de banco por servico;
- `rollout_stg_service.sh` preparado para host, porta, banco, usuario e segredo por servico;
- validacao automatica dos templates renderizados;
- resumo automatizado da configuracao de banco usada por cada servico em `stg`.

O que ainda falta fechar:

- decidir quando `stg` vai continuar no mesmo host RDS com bancos separados por nome e quando passara a usar separacao fisica por host ou instancia;
- aplicar esse mesmo padrao de configuracao no ambiente real quando a infraestrutura estiver pronta;
- registrar no historico operacional a primeira rodada que usar overrides reais por servico;
- confirmar se a conta `contas` tambem deve seguir a mesma estrategia de isolamento fisico no mesmo momento.

Definicao de pronto:

- o caminho operacional de `stg` deixa claro o estado atual;
- o rollout aceita separacao fisica por servico sem refactor novo;
- a equipe consegue inspecionar o layout efetivo de banco de `stg` sem leitura manual de JSON.

### 2. Fechar O Que Restar Da Limpeza Pos-Etapa 4

Objetivo:

- garantir que a mudanca de semantica de `identidade` para `perfil do sistema` nao deixou sobra local relevante no servidor de autenticacao.

Checklist local:

- revisar se ainda existe linguagem antiga em DTOs, logs e mensagens internas;
- revisar se o caminho novo de `usuario + sistema` ja e o unico caminho real de decisao, deixando o legado apenas onde for contrato externo temporario;
- revisar se os testes do modulo local cobrem os nomes novos de forma suficiente;
- revisar se a documentacao local do repositorio nao contradiz mais a semantica nova.

Definicao de pronto:

- nao sobra nome legado relevante em fluxo novo do servidor;
- qualquer resquicio restante fica documentado como compatibilidade temporaria.

## Proximo

### 3. Fila De Pendencias De Integracao Com Produto

Objetivo:

- preparar o servidor de autenticacao para lidar com falhas do backend do produto sem perder o cadastro central.

Escopo ja consolidado:

- sondagem operacional simples antes de criar, alterar ou apagar algo no produto;
- fila persistida de pendencias;
- nova tentativa automatica;
- parametrizacao de tempo entre tentativas e limite maximo no banco da `autenticacao`.

Modelo minimo ja decidido:

- `uriEndpoint`
- `metodoHttp`
- `payloadJson`
- `concluido`
- `statusPendencia`
- `produtoAlvo`
- `idempotencyKey`
- `versaoContrato`
- `ultimaTentativaEm`
- `proximaTentativaEm`
- `tentativasRealizadas`
- `codigoUltimoErro`
- `mensagemUltimoErro`

Observacao:

- esta frente deve entrar depois que a migracao principal deixar de consumir energia diaria;
- ela e importante, mas nao deve competir com o fechamento do ownership entre `autenticacao`, `identidade` e `thimisu`.

### 4. Governanca De Sessao E Dispositivo

Objetivo:

- amadurecer o controle de sessao e confianca de dispositivo no ecossistema.

Backlog local:

- implementar revogacao remota de sessoes e de `X-Device-Token`;
- permitir encerramento de todas as sessoes ativas de um usuario;
- manter lista de dispositivos confiaveis com historico de uso e ultimo acesso;
- introduzir bloqueio por risco, expiracao por inatividade e reautenticacao para operacoes sensiveis.

Observacao:

- esta trilha conversa com `app`, `identidade` e Keycloak;
- a parte local deste repositorio deve focar no contrato e na governanca central.

## Depois Da Migracao

### 5. Fluxo De Cadastro Pendente

Objetivo:

- revisar o modelo de estados de `cadastros_conta` quando a validacao canonica de telefone entrar no fluxo.

Pontos ja conhecidos:

- hoje apenas `PENDENTE_EMAIL` pode ser apagado automaticamente;
- `EMAIL_CONFIRMADO` nao deve ser apagado no modelo atual;
- quando a validacao de telefone entrar, um e-mail confirmado sem telefone confirmado nao devera mais liberar o usuario imediatamente.

Decisao futura esperada:

- reavaliar a politica de limpeza e o desenho de estados antes de colocar telefone como etapa canonica obrigatoria.

### 6. Entregabilidade E Contexto De E-mail

Objetivo:

- amadurecer o canal de e-mail transacional do ecossistema.

Pendencias:

- publicar `DMARC` para o dominio de envio;
- validar cabecalho real dos provedores-alvo;
- separar `fluxoId` interno de `protocoloSuporte` externo;
- evoluir o contexto exibido no e-mail por canal, produto, marca e ambiente;
- persistir `locale` e `timeZone` nos fluxos publicos;
- definir fallback de renderizacao de horario;
- exibir horario local e `UTC` quando fizer sentido.

#### Subagenda De Negocio: Migracao Para E-mail Transacional

Passo 1:

- autenticar o dominio no provedor escolhido.

Passo 2:

- trocar SMTP pessoal por API transacional.

Passo 3:

- receber webhooks do provedor.

Passo 4:

- ligar webhooks a auditoria e suporte.

Passo 5:

- evoluir templates versionados por evento e idioma.

### 7. Monitoramento E Antifraude

Objetivo:

- ampliar seguranca operacional alem do rate limit.

Pendencias:

- ampliar mascaramento de dados sensiveis em logs e eventos;
- integrar eventos criticos de autenticacao com alerta e monitoramento;
- implementar estrategia de antifraude operacional com deteccao, bloqueio progressivo, quarentena e resposta.

### 8. Seguranca Do App Movel

Objetivo:

- endurecer a seguranca do lado cliente para complementar a autenticacao central.

Pendencias:

- deteccao de root e jailbreak alem da atestacao nativa;
- sinais de Frida, hooking e adulteracao do app;
- revisao de armazenamento local, screenshot, clipboard e cache.

### 9. Padronizacao OIDC Entre Ambientes

Objetivo:

- manter o contrato OIDC uniforme entre `dev`, `stg` e `prod`.

Pendencias:

- padronizar realm `eickrono` em todos os ambientes;
- separar claramente hosts `id-*` e `oidc-*`;
- alinhar `issuer`, callbacks, exports de realm, configs Spring e configs do app.

Observacao:

- ver plano detalhado em `plano-padronizacao-realm-unico.md`.

## Backlog De Duplicacoes Encontradas No Workspace

Os itens abaixo registram candidatos encontrados na analise de duplicacao do
workspace. Cada item tem um prompt independente para uma futura execucao. Os
itens que atravessam repositorios devem respeitar os limites de servico e nao
devem ser resolvidos criando uma biblioteca compartilhada sem justificativa.

### 10. Definir Ownership E Remover Implementacoes Duplicadas De Identidade (P1)

Andamento em 2026-11-28:

- os endpoints públicos e internos de atestação de Identidade e os três fluxos
  públicos de login agora encaminham criação e validação de desafios para o
  serviço central de Autenticação pela integração já existente;
- as rotas de Identidade mantêm seus contratos; o encaminhamento preserva IP e
  User-Agent e traduz respostas `422` de volta para o erro de domínio com seu
  código e mensagem;
- foram removidos de Identidade os validadores oficiais Google/Apple, a lógica
  local de desafios, os adaptadores de persistência e as dependências exclusivas
  dessas validações; as migrations históricas e suas tabelas separadas foram
  mantidas, sem remoção ou alteração de dados;
- a compilação (`clean package`) passou; os três testes HTTP focados e o teste de
  bind das propriedades passaram. O Checkstyle direcionado não apontou alertas
  nas novas declarações de atestação; ainda lista dois avisos de nome de tipo
  exterior nos adaptadores de persistência e nove números mágicos nos offsets
  usados para gerar o UUID determinístico;
- a checagem SpotBugs encontrou quatro achados introduzidos pela remoção da
  persistência local e pelo novo encaminhamento; eles foram corrigidos. A
  verificação ainda falha por 24 achados em outros arquivos, sem ocorrência no
  cliente de atestação ou nas propriedades alteradas;
- a suíte de `AvaliacaoSegurancaAplicativoServiceTest` não pôde ser executada
  porque o Mockito/Byte Buddy não conseguiu anexar seu agente ao JDK 21 neste
  ambiente. As integrações com PostgreSQL também não foram executadas.

Andamento em 2026-11-27:

- a autenticacao por senha agora e encaminhada de Identidade para o endpoint
  interno de Autenticacao `/identidade/sessoes/interna`; a derivacao do pepper e
  a criacao da sessao continuam no servico dono;
- renovacao de refresh token e troca de credencial social tambem passaram a
  usar endpoints internos autenticados da Autenticacao; as rotas publicas de
  Identidade continuam com o mesmo contrato;
- a redefinicao de senha e o encerramento das sessoes da conta central agora
  sao executados pela Autenticacao; Identidade continua controlando seu codigo
  e estado local de recuperacao;
- a consulta de conta por e-mail usada na recuperacao agora tambem e feita pela
  Autenticacao;
- a confirmacao de e-mail e a ativacao da conta agora tambem sao encaminhadas
  pela rota interna de Autenticacao;
- a remocao de contas pendentes tambem passou para Autenticacao; a rota mantem
  a remocao idempotente quando a conta ja nao existe;
- criacao, consulta e remocao de vinculos federados agora passam pela
  Autenticacao; o provedor `x` foi alinhado ao realm, que ja o exportava;
- o provisionamento da conta pendente agora tambem ocorre em Autenticacao,
  preservando o username separado do e-mail e a derivacao da senha inicial;
- o cliente `eickrono-autenticacao-interno` autentica o backchannel da
  Identidade para a Autenticacao; `thimisu-backend` segue como cliente das
  integracoes de cadastro e atestacao do Thimisu;
- as rotas de sessao e administracao central agora aceitam somente o cliente
  configurado para Identidade; a validacao interna de token de dispositivo
  aceita somente o cliente configurado para Keycloak;
- a consulta interna de disponibilidade de perfil agora aceita somente os
  clientes de Identidade e Thimisu configurados para esse fluxo; o fixture de
  integracao foi alinhado ao `client_id` real `thimisu-backend`;
- `PerfisSistemaInternoControllerTest` ja cobre a rejeicao de cliente nao
  configurado na consulta de disponibilidade; a verificacao focada desse teste
  e do Checkstyle passou em 2026-11-28;
- as rotas internas de cadastro e atestacao aceitam somente o cliente
  `thimisu-backend`, usado por esse backchannel e presente nos realms exportados;
  o fixture de atestacao foi alinhado ao mesmo client_id;
- as pilhas Compose locais expoem os identificadores como valores de ambiente;
  em stacks separados, overrides de `client_id` precisam manter o mesmo valor
  nos dois servicos;
- Identidade deixou de carregar credenciais administrativas do Keycloak; seu
  adaptador encaminha as operacoes de conta pelas rotas internas autenticadas;
- os testes existentes de delegacao foram ajustados em etapas anteriores;
- `SessaoInternaControllerTest` usa MockMvc standalone nas rotas de criacao,
  ativacao e remocao de usuario pendente, e vinculacao, consulta e remocao de
  identidades federadas; verifica caminhos, JSON, status, cliente autorizado e
  rejeicao de cliente desconhecido antes de chamar o servico. Os 7 testes
  passaram e Checkstyle encontrou 0 violacoes em 2026-11-28;
- o contexto completo de Spring Boot continua sem validacao local: o endpoint
  Docker retornou HTTP 400 e nao havia PostgreSQL escutando em `localhost:5432`;
  assim, a cadeia real de filtros e a integracao com banco nao foram exercitadas;
- no servidor de Autenticacao, a lista global foi removida: sessoes aceitam
  `eickrono-autenticacao-interno`, cadastro/atestacao aceitam `thimisu-backend`,
  validacao de device aceita `eickrono-keycloak` e disponibilidade de perfil
  aceita os clientes configurados para esse fluxo;
- na copia ainda ativa de Identidade, a lista global tambem foi removida:
  sessao/cadastro/atestacao aceitam `thimisu-backend`, confirmacao de Pessoa e
  avatares aceitam `eickrono-autenticacao-interno`, e validacao de device aceita
  `eickrono-keycloak`. Novas rotas precisam declarar seus clientes.
- a suíte do módulo foi reexecutada após corrigir a configuração de SMS do teste
  de contexto, os stubs sem uso dos testes de sessão e handler e a expectativa do
  provedor social `x`; dos 202 testes, restou 1 falha e 0 erros;
- a falha restante é `ArquiteturaTest`: 13 ciclos entre `adaptador`, `aplicacao`
  e `apresentacao`. Ela exige corrigir dependências entre camadas no código; as
  regras arquiteturais permanecem ativas.
- `VinculoOrganizacionalService` agora retorna resultados da aplicação, sem
  depender de DTOs de apresentação; o controller REST foi movido ao adaptador
  e usa `MapeadorResultadosRest`, preservando rotas e formato HTTP. `PerfilService`
  também retorna `PerfilIdentidadeResultado`. As dependências diretas da
  aplicação para DTOs caíram de 12 arquivos para 10; 6 testes focados passaram
  e Checkstyle encontrou 0 violações. `ArquiteturaTest` continua apontando 13
  ciclos, causados pelas dependências entre camadas ainda restantes.
- `OfflineDispositivoService` agora recebe `EventoOfflineDispositivoComando` e
  devolve `PoliticaOfflineDispositivoResultado`; o controller converte os tipos
  REST na borda, mantendo as mesmas rotas e respostas. Restam 9 arquivos da
  aplicação com import direto de DTO; os 16 testes focados passaram e Checkstyle
  encontrou 0 violações. `ArquiteturaTest` continua em 13 ciclos.
- `AvaliacaoSegurancaAplicativoService` agora recebe um comando da aplicação;
  `FluxoPublicoController` converte a requisição REST uma vez antes dos três
  usos. O campo `assinaturaSha256`, não consumido pelo serviço, permaneceu só no
  contrato REST. Restavam 7 arquivos da aplicação com import direto de DTO; os 13
  testes unitários e 17 testes de `FluxoPublicoControllerIT` passaram após
  reutilizar a configuração falsa de SMS. Checkstyle encontrou 0 violações;
  `ArquiteturaTest` continua apontando 13 ciclos.
- `VinculoSocialService` agora recebe comandos e devolve resultados da aplicação;
  os dois controllers REST e o handler associado foram movidos para o adaptador,
  mantendo rotas, payloads e tratamento de erro. Os 20 testes unitários focados
  passaram. O teste de integração não iniciou porque não há Docker local; o
  relatório de arquitetura ainda aponta 13 ciclos, sem regras desativadas.
- O fluxo de registro de dispositivo agora usa `SolicitarRegistroDispositivoComando`,
  `ConfirmarRegistroDispositivoComando`, `ReenviarCodigosDispositivoComando` e
  resultados da aplicação. O serviço de registro silencioso e o cálculo de
  fingerprint usam `DispositivoSessaoComando`; o controller converte na borda
  mantendo os contratos HTTP. Restam 4 arquivos da aplicação com imports de
  apresentação, todos ligados ao fluxo de exclusão de cadastro. Os 34 testes
  focados passaram, Checkstyle encontrou 0 violações e `git diff --check` passou.
  `ArquiteturaTest` continua em 13 ciclos; as regras seguem ativas.
- O fluxo de exclusão de cadastro agora recebe `ExclusaoCadastroProdutoComando`
  e usa os resultados da aplicação também nos contratos dos resolvedores e do
  materializador. O controller mantém os DTOs HTTP e faz as conversões na borda;
  o formato de `plano_json` preserva os mesmos campos. Os 18 testes focados
  passaram após recompilação limpa e Checkstyle encontrou 0 violações. Os imports
  da aplicação para apresentação caíram de 4 arquivos para 0; `ArquiteturaTest`
  agora aponta 8 ciclos, com todas as regras ativas. A suíte completa não foi
  reexecutada.
- O restante das dependências cíclicas também foi removido: os quatro modelos
  duplicados da fila de integração agora reutilizam os tipos já existentes no
  domínio; controllers internos usam a configuração da aplicação e o validador
  está na camada de apresentação; os serviços de aplicação recebem contratos
  de configuração implementados pelos beans de propriedades, e o payload de
  provisionamento agora pertence ao modelo da aplicação. Não há imports de
  infraestrutura na aplicação nem ciclos reportados pelo ArchUnit. Os testes
  focados e a compilação passaram; Checkstyle encontrou 0 violações e
  `git diff --check` passou. `ArquiteturaTest` avançou para a regra seguinte e
  falhava por 320 dependências técnicas (Spring/JPA) dentro do pacote de domínio.
  `AuditoriaEventoIdentidade`, `VinculoOrganizacional` e `DesafioAtestacaoApp`
  agora usam entidades JPA anotadas na infraestrutura e portas sem dependência
  Spring no domínio. A reidratação de `DesafioAtestacaoApp` preserva o provedor
  persistido e o estado de consumo; a gravação explícita mantém a atualização
  depois de remover o dirty checking do domínio.
  `ChaveAppleAppAttest`, usada somente pelo validador Apple, e seu repositório
  também foram movidos à infraestrutura, preservando as anotações existentes.
  Após rebuild limpo, 36 testes focados passaram e Checkstyle encontrou 0
  violações. `ArquiteturaTest` agora aponta 257 dependências restantes; a suíte
  completa não foi executada. O Testcontainers não negociou a API do Docker; os
  testes de integração usaram o schema temporário local do helper (a IT de
  atestação precisou selecionar o canal SMS `log` por propriedade de teste).
- A entidade `RecuperacaoSenha` agora e um modelo de dominio puro; mapeamento e
  consultas JPA ficaram em `RecuperacaoSenhaJpa`, `RecuperacaoSenhaJpaRepositorio`
  e `RecuperacaoSenhaJpaAdaptador`. O adaptador preserva protocolo, hashes,
  contadores, datas e estados de confirmacao/redefinicao ao restaurar o modelo;
  o servico grava explicitamente as transicoes bem-sucedidas. Os 4 testes focados
  passaram, Checkstyle encontrou 0 violacoes e `git diff --check` passou.
  `ArquiteturaTest` caiu de 257 para 237 dependencias tecnicas restantes; os
  outros modelos e repositorios de dominio ainda precisam ser desacoplados. A
  suite completa nao foi executada.
- A projecao `PerfilIdentidade` tambem deixou as anotacoes JPA no dominio; a
  persistencia preserva as tabelas de perfis e papeis, atualizando as colecoes
  gerenciadas sem substituir seus wrappers do Hibernate. Os testes focados de
  perfil, provisionamento e registro passaram (20 testes); Checkstyle encontrou
  0 violacoes e `git diff --check` passou. `ArquiteturaTest` caiu de 237 para
  213 dependencias tecnicas restantes. A suite completa nao foi executada.
- `EventoOfflineDispositivo` agora e um modelo puro, com entidade e repositorio
  JPA na infraestrutura; a porta so expoe o registro e o IT consulta o resultado
  com JDBC. Os 10 testes focados (servico e mapeamento) e os 7 testes de
  `RegistroDispositivoControllerIT` passaram; Checkstyle encontrou 0 violacoes
  e `git diff --check` passou. `ArquiteturaTest` caiu de 213 para 192
  dependencias tecnicas restantes. O Testcontainers recebeu HTTP 400 da API
  Docker e o helper usou o schema PostgreSQL temporario local; o IT foi executado
  com o fornecedor SMS `teste` configurado no perfil, sem override.
- `CadastroConta` agora e um modelo puro; entidade, consultas e adaptador JPA
  ficam na infraestrutura. A restauracao preserva estado, protocolo e contadores,
  e o servico persiste as transicoes bem-sucedidas sem depender de dirty checking.
  Os 27 testes focados de servico e mapeamento passaram; Checkstyle encontrou 0
  violacoes. `ArquiteturaTest` caiu de 192 para 150 dependencias tecnicas
  restantes. Nenhum IT de banco foi executado nesta rodada.
- `FormaAcesso` agora e um modelo puro; as anotacoes e consultas foram movidas
  para `FormaAcessoJpa`, `FormaAcessoJpaRepositorio` e `FormaAcessoJpaAdaptador`,
  mantendo nomes de operacoes e tabela. Os 20 testes focados de servico e
  mapeamento passaram; Checkstyle encontrou 0 violacoes e `git diff --check`
  passou. A IT de vinculos sociais passou em 8 de 9 casos; o caso restante
  recebeu 409 ao atualizar avatar preferido no caminho JDBC, antes de consultar
  o adaptador de formas de acesso. `ArquiteturaTest` caiu de 150 para 128
  dependencias tecnicas restantes. A regra continua ativa e ainda falha pelos
  modelos JPA restantes no dominio.
- `Pessoa` tambem deixou de conter JPA; `PessoaJpa`, seu repositorio e adaptador
  assumiram a persistencia e mantiveram as colecoes de perfis/papeis gerenciadas.
  A associacao de `FormaAcessoJpa` agora usa `PessoaJpa`, sem apontar ao modelo
  puro. Os 21 testes focados passaram, Checkstyle encontrou 0 violacoes e
  `git diff --check` passou. `ArquiteturaTest` caiu de 128 para 104 dependencias
  tecnicas restantes. A IT de banco nao foi repetida apos esta mudanca.
- `TokenDispositivo` agora e um modelo puro, com consultas e anotacoes em
  `TokenDispositivoJpa`, seu repositorio e adaptador. `EventoOfflineDispositivoJpa`
  referencia a entidade de infraestrutura. As revogacoes agora salvam o token
  explicitamente, sem depender de dirty checking; a IT consulta o motivo por JDBC
  em vez de expor `findAll()` na porta de dominio. Os 34 testes focados passaram,
  Checkstyle encontrou 0 violacoes e `git diff --check` passou. `ArquiteturaTest`
  caiu de 104 para 68 dependencias tecnicas restantes. A IT de banco nao foi
  executada nesta etapa.
- `RegistroDispositivo`, `CodigoVerificacao` e `DispositivoIdentidade` agora sao
  modelos puros; seus mapeamentos e repositorios JPA estao na infraestrutura.
  Foram mantidos tabelas, colunas, restricao unica, cascata, remocao de codigos
  orfaos, referencias de token/evento e persistencia explicita das transicoes.
  Os 36 testes focados passaram, Checkstyle encontrou 0 violacoes e
  `git diff --check` passou. A primeira regra de `ArquiteturaTest` (dominio sem
  dependencias tecnicas) deixou de apontar violacoes; o teste agora para na regra
  seguinte, com 1.293 dependencias tecnicas da camada de aplicacao. Nenhuma IT de
  banco foi executada nesta etapa.
- O endpoint JWKS agora usa `ObterChavesPublicasCasoUso` e a porta de entrada;
  `ChavesPublicasHttpAdaptador` continua como unico dono do HTTP/cache, e o
  `ChavesPublicasService` duplicado foi removido. A configuracao de infraestrutura
  registra o caso de uso e os testes de caso de uso/adaptador preservam a cobertura
  de busca e cache. Os 4 testes focados passaram, Checkstyle encontrou 0 violacoes
  e `git diff --check` passou. `ArquiteturaTest` caiu de 1.293 para 1.280
  dependencias tecnicas na aplicacao; a regra permanece ativa e ainda falha.
- `ResolvedorProjetoFluxoPublicoJdbc` foi movido da aplicacao para
  `adaptador/saida/persistencia`, continuando a implementar a mesma interface e
  preservando normalizacao do codigo, consulta de projeto ativo e erro 403. Os
  testes do adaptador e dos controllers somaram 24 aprovacoes; Checkstyle encontrou
  0 violacoes e `git diff --check` passou. `ArquiteturaTest` caiu de 1.280 para
  1.262 dependencias tecnicas na aplicacao; a regra permanece ativa e ainda falha.
- `CanalEnvioCodigoSms` agora e um servico de aplicacao sem dependencias Spring;
  o fornecedor de log foi movido para o adaptador SMS e o registro de ambos os
  beans ficou na configuracao de infraestrutura, preservando o filtro por perfil.
  A falha de fornecedor ausente usa uma excecao da aplicacao, mapeada pelos dois
  handlers para os mesmos status e corpos de erro anteriores. Os 20 testes focados
  passaram, Checkstyle encontrou 0 violacoes e `git diff --check` passou.
  `ArquiteturaTest` caiu de 1.262 para 1.254 dependencias tecnicas na aplicacao;
  a regra permanece ativa e ainda falha.
- `SincronizacaoModeloMultiappService` e `AvatarSocialProjetoJdbc` foram movidos
  para adaptadores de persistencia, mantendo consultas, comandos, transacoes,
  tratamento de erros e nomes dos beans. Os oito consumidores da sincronizacao e
  os tres consumidores de avatar agora dependem de portas da aplicacao; o tipo
  `PreferenciaAvatarProjeto` passou a ser um modelo da aplicacao, preservando os
  mesmos valores de preferencia. Os 57 testes focados e os 4 testes do contexto
  local passaram, Checkstyle encontrou 0 violacoes e `git diff --check` passou.
  `ArquiteturaTest` caiu de 1.254 para 922 dependencias tecnicas (332 removidas
  neste lote), sem enfraquecer a regra; ela ainda falha pelas dependencias
  restantes.
- O transporte HTTP, o parsing da resposta do Keycloak e a traducao de erros
  sairam de `AutenticacaoSessaoInternaServico` para `ClienteSessaoInternaKeycloakHttp`,
  implementando uma porta de saida. O caso de uso reteve a normalizacao do login,
  a derivacao da senha e as operacoes de administracao; os consumidores de login,
  renovacao e login social passaram a depender da porta de entrada. `ArquiteturaTest`
  caiu de 922 para 800 dependencias tecnicas, sem alterar ou desativar regras.
  Checkstyle encontrou 0 violacoes; SpotBugs caiu de 81 para 80 findings e nao
  apontou a nova implementacao. Os 28 testes focados passaram numa execucao;
  uma reexecucao foi bloqueada pelo `AttachNotSupportedException` do Mockito/
  Byte Buddy no JDK 21, antes das assercoes. A regra de arquitetura continua ativa
  e ainda falha pelas dependencias restantes.
- As consultas SQL e a leitura do plano persistido de
  `ExclusaoCadastroProdutoExecucaoService` foram movidas para
  `ExclusaoCadastroProdutoJdbcAdaptador`, por uma porta de saida. O planejamento
  de `ExclusaoCadastroProdutoDryRunService`, suas contagens e a gravacao da
  auditoria foram movidos para `PlanejarExclusaoCadastroProdutoJdbcAdaptador`;
  a ordem das etapas, os estados de auditoria e as transacoes foram mantidos.
  `ArquiteturaTest` caiu de 800 para 748 e depois para 685 dependencias tecnicas,
  sem alterar a regra. Checkstyle encontrou 0 violacoes; SpotBugs caiu de 80 para
  79 e nao apontou os arquivos alterados. A compilacao das fontes de producao e
  teste passou, mas os 16 testes focados nao chegaram as assercoes: o Mockito nao
  conseguiu anexar o agente Byte Buddy no JDK 21/macOS. A regra de arquitetura
  segue ativa e ainda falha pelas 685 dependencias restantes.
- `ValidadorCredencialSocialNativaService` agora implementa uma porta de entrada;
  os controllers usam essa porta. As chamadas HTTP ao UserInfo do Google e a
  decodificacao Nimbus do token Apple estao em `CredencialSocialNativaHttpAdaptador`.
  As verificacoes de issuer, audiences, nonce, tipos dos claims e e-mail Google
  verificado continuam no caso de uso, sem confiar no e-mail declarado pelo app.
  `ArquiteturaTest` caiu de 685 para 645 dependencias tecnicas; a regra segue
  ativa. Checkstyle encontrou 0 violacoes; SpotBugs caiu de 79 para 78 sem
  apontamentos nos arquivos alterados. As fontes compilaram e os 2 testes focados
  passaram; `ArquiteturaTest` ainda falha pelas 645 dependencias restantes.
- Revalidado em 2026-11-28 apos recompilar as 436 fontes de producao e 71 fontes
  de teste: `mvn -Dtest=ArquiteturaTest test` passou (1 teste, 0 falhas). A
  contagem historica de 645 dependencias nao se reproduz no estado atual; nao ha
  falha de `ArquiteturaTest` pendente neste modulo nesta validacao.
- Em 2026-11-28, `PerfisSistemaInternoControllerTest` passou e confirmou que um
  cliente nao configurado recebe 403 na rota interna de disponibilidade de
  perfil. `mvn -Dtest=PerfisSistemaInternoControllerTest test` e
  `mvn checkstyle:check` passaram; a cobertura de contrato das demais rotas
  internas e a suite completa dos dois servidores continuam pendentes.
- Em 2026-11-28, os schedulers de cadastro pendente e expiracao de dispositivo
  de Identidade foram movidos de `aplicacao.servico` para
  `adaptador.entrada.agendador`; ambos mantem seus intervalos e o comportamento.
  O `@SuppressFBWarnings` do scheduler de cadastro foi removido e a dependencia
  passou a ser uma referencia de metodo `IntSupplier`. A compilacao e o
  Checkstyle direcionado passaram; SpotBugs caiu de 19 para 18 achados e nao
  aponta os dois schedulers. `ArquiteturaTest`, executado isolando o Checkstyle
  de documentacao apenas nessa chamada, ainda falha por outras dependencias de
  camada; os itens reportados cairam de 33 para 31 classes e de 526 para 521
  metodos. A execucao normal parou antes do teste, com 2629 erros do Checkstyle
  de documentacao.

Estado observado:

- Inventario em 2026-11-28: `eickrono-autenticacao-servidor/modulos/modulo-eickrono-autenticacao/src/main/java/com/eickrono/api/identidade/`
  e `eickrono-identidade-servidor/src/main/java/com/eickrono/api/identidade/`
  contem agora 54 pares de arquivos Java de producao identicos (927 linhas) e
  nenhum par de teste identico nos mesmos caminhos; os testes ainda nao foram
  comparados por similaridade;
- esses 54 pares se dividem em 47 tipos (19 records, 17 enums de dominio, 8
  interfaces, 2 enums da aplicacao e 1 excecao) referenciados nos dois servicos,
  e 7 classes de infraestrutura. Duas contem comportamento de seguranca
  (`ConversorJwtFapi` e `FiltroWhitelistIp`); as outras sao propriedades e
  configuracoes Spring carregadas por componente/perfil;
- nao existe atualmente um artefato de runtime compartilhado apropriado: a
  biblioteca Java comum contem regras de arquitetura e qualidade. Remover os
  47 tipos locais exigiria criar e publicar um novo contrato compartilhado,
  acoplando a evolucao de dois servicos independentes; a decisao permanece
  separada do trabalho de ownership do item 10;
- decisao do usuario em 2026-11-28: manter os contratos locais por servico e nao
  criar artefato compartilhado para os 47 tipos. Os 7 pares de infraestrutura
  foram avaliados separadamente: as configuracoes Spring e os componentes de
  JWT/whitelist atendem ao runtime de cada app e permanecem locais enquanto nao
  houver um artefato de runtime compartilhado aprovado.
  O item 10 continua aberto para migrar responsabilidades de negocio que ainda
  estejam sob ownership incorreto, nao para apagar estes 54 pares mecanicamente;
- a analise anterior encontrou outros 34 pares muito similares; esse inventario
  ainda precisa ser revalidado depois dos lotes atuais;
- a documentacao distingue o runtime de autenticacao do contexto canonico de
  identidade, mas descreve a localizacao atual e o alvo de migracao em etapas
  diferentes. Consultar `README.md`,
  `documentacao/consolidado_migracao_autenticacao_identidade_thimisu.md` e
  `documentacao/analise_fronteiras_funcionais_autenticacao_identidade_thimisu_backend.md`.

Escopo da futura correcao:

- mapear cada classe duplicada para a responsabilidade e o servico que devem
  ser seus donos, usando as decisoes arquiteturais vigentes;
- localizar controllers, beans, chamadas, configuracoes, rotas, testes,
  dependencias Maven e empacotamento que usam cada implementacao;
- migrar em lotes pequenos as implementacoes para o servico dono e remover a
  copia somente depois de atualizar todos os consumidores necessarios;
- manter contratos HTTP, autorizacao, validacoes, tratamento de erros,
  comentarios uteis e cobertura de comportamento;
- alinhar a documentacao de ownership que estiver contraditoria;
- nao introduzir dependencia compartilhada entre os dois runtimes apenas para
  reduzir linhas duplicadas.

Definicao de pronto:

- cada implementacao tem um unico dono claro, ou a duplicacao remanescente tem
  justificativa concreta de contrato ou implantacao;
- os endpoints e seus comportamentos externos continuam compativeis;
- testes dos dois projetos cobrem os fluxos tocados e passam;
- nao ha remocao de classe antes de confirmar todos os usos e artefatos.

Prompt pronto para usar:

```text
Corrija a duplicacao de implementacoes entre eickrono-autenticacao-servidor e
eickrono-identidade-servidor registrada no TODO local. Use as decisoes
arquiteturais vigentes para atribuir ownership por classe. Antes de mover ou
apagar qualquer arquivo, procure todos os callers, beans, rotas, configuracoes,
testes, dependencias e etapas de empacotamento nos dois projetos. Faca a
migracao em lotes pequenos para o servico dono, preservando contratos,
validacoes, autorizacao, tratamento de erros, comentarios e testes relevantes.
Nao crie uma biblioteca compartilhada apenas para esconder a duplicacao. Se a
documentacao nao permitir decidir com seguranca quem e o dono de uma classe,
pare nesse lote, documente a decisao pendente e nao apague a implementacao.
Execute os testes Maven dos modulos afetados e atualize a documentacao de
ownership. Nao acesse nem altere AWS ou producao.
```

### 11. Compartilhar A Regra De Selecao Da Exclusao No Thimisu (P1; concluido)

Andamento em 2026-11-27:

- a resolucao/deduplicacao de perfis, a selecao de pessoas removiveis e a
  validacao de texto agora ficam em `RegraSelecaoExclusaoCadastroProduto`, usada
  tanto pela simulacao quanto pela execucao;
- a execucao continua exigindo correlacao e anonimizando os historicos antes de
  remover perfis e pessoas;
- os testes cobrem a previsao sem remocao, a preservacao de pessoas com outro
  perfil local e a remocao efetiva somente depois da anonimização;
- `mvn -f modulos/thimisu-backend/pom.xml test` passou: 87 testes, 0 falhas,
  0 erros; Checkstyle encontrou 0 violacoes.

Arquivos envolvidos:

- `eickrono-thimisu-backend/modulos/thimisu-backend/src/main/java/com/eickrono/thimisu/backend/aplicacao/servico/DryRunExclusaoCadastroProdutoServico.java`;
- `eickrono-thimisu-backend/modulos/thimisu-backend/src/main/java/com/eickrono/thimisu/backend/aplicacao/servico/ExecucaoExclusaoCadastroProdutoServico.java`.

Estado observado:

- ambos repetem `resolverPerfis`, `perfisDaPessoa` e `temTexto`;
- os dois calculam quais `pessoas_produto_local` podem ser removidas comparando
  a quantidade de perfis locais com a quantidade de perfis selecionados;
- a simulacao calcula uma contagem e a execucao monta a lista de IDs. A regra
  examinada esta alinhada hoje, mas pode divergir e fazer a previa prometer um
  resultado diferente da exclusao real;
- `validarAlvo` e `validarComando` nao sao equivalentes: a execucao tambem exige
  correlacao e essa validacao precisa continuar exclusiva do caminho real.

Definicao de pronto:

- a regra pura que seleciona perfis e pessoas removiveis tem uma unica
  implementacao reaproveitada pelos dois casos de uso;
- simulacao continua sem escrita, anonimizacao ou outro efeito colateral;
- execucao continua validando correlacao, anonimizando historicos e removendo
  somente pessoas sem perfil local que precise ser preservado;
- testes cobrem a previa e a execucao com pessoas que tem outros perfis e com
  pessoas cujos unicos perfis estao no alvo.

Prompt pronto para usar:

```text
Refatore a regra repetida entre DryRunExclusaoCadastroProdutoServico e
ExecucaoExclusaoCadastroProdutoServico no eickrono-thimisu-backend. Procure
primeiro um helper existente apropriado. Reutilize uma unica regra para
resolver/deduplicar perfis e selecionar pessoas removiveis, sem unir os dois
casos de uso. Preserve a validacao adicional de correlacao na execucao, a
  simulacao sem efeitos colaterais, a anonimizacao antes da remocao e a protecao
de pessoas com outros perfis. Atualize ou acrescente testes dos dois caminhos
para comprovar que a previa e os IDs realmente removidos concordam. Rode os
testes Maven do modulo afetado; nao acesse AWS nem producao.
```

### 12. Reutilizar A Implementacao Do Cliente De Token Backchannel (P2; implementacao e cobertura concluidas)

Status:

- a logica comum foi extraida para `ClienteTokenBackchannelKeycloak`, que agora
  rejeita `access_token` ausente/vazio e `expires_in` presente fora do formato
  inteiro positivo; a ausencia de `expires_in` mantem o fallback atual;
- `ClienteTokenBackchannelKeycloakTest` cobre reutilizacao e isolamento do cache,
  renovacao antecipada, chamadas concorrentes, respostas invalidas, timeout e
  URL base com barra final; os 6 testes focados passaram;
- a verificacao Checkstyle do modulo encontrou 0 violacoes;
- a ultima execucao completa do modulo (202 testes) terminou com 1 falha e 0
  erros; a falha restante, em `ArquiteturaTest` por 13 ciclos entre camadas, esta
  registrada no item 10 e segue como proxima tarefa de ownership/migracao.

Arquivos principais:

- `eickrono-autenticacao-servidor/modulos/modulo-eickrono-autenticacao/src/main/java/com/eickrono/api/identidade/infraestrutura/integracao/ClienteTokenBackchannelIdentidadeKeycloak.java`;
- `eickrono-autenticacao-servidor/modulos/modulo-eickrono-autenticacao/src/main/java/com/eickrono/api/identidade/infraestrutura/integracao/ClienteTokenBackchannelPerfilKeycloak.java`.

Estado observado:

- os dois clientes repetem requisicao `client_credentials`, configuracao de
  timeout, cache do bearer token, renovacao 30 segundos antes do vencimento,
  sincronizacao concorrente, validacao da resposta e normalizacao da URL;
- variam o tipo e o namespace das propriedades, as mensagens de erro e os
  callers. O cliente de Identidade e usado por
  `ConfirmadorPessoaCadastroHttp`, `UploadAvatarCadastroIdentidadeHttp` e
  `MaterializadorPendenciaRemocaoAvatarIdentidadeHttp`; o cliente de Perfil e
  usado por `ExecutorPendenciaIntegracaoProdutoHttp`,
  `ClienteContextoPessoaPerfilSistemaHttp`, `ProvisionadorPerfilSistemaHttp` e
  `ResolvedorExclusaoCadastroProdutoThimisuHttp`.

Definicao de pronto:

- a logica repetida de requisicao/cache fica em uma implementacao interna
  comum, sem alterar os callers publicos do modulo;
- cada namespace continua com suas proprias propriedades, credenciais,
  mensagens de validacao e instancia/cache de token;
- testes cobrem cache reutilizado, renovacao antecipada, chamadas concorrentes,
  resposta sem `access_token`, timeout e URL base com barra final.

Prompt pronto para usar:

```text
Reduza a duplicacao entre ClienteTokenBackchannelIdentidadeKeycloak e
ClienteTokenBackchannelPerfilKeycloak no modulo de autenticacao. Reaproveite
uma implementacao comum interna e mantenha os dois clientes e todos os callers
atuais. Preserve propriedades e credenciais separadas, mensagens adequadas a
cada namespace, cache independente por cliente, timeout, renovacao 30 segundos
antes da expiracao, sincronizacao concorrente e falhas quando o token nao vier.
Inspecione os testes/callers antes da mudanca, acrescente testes para os casos
da definicao de pronto e rode os testes Maven do modulo.
```

### 13. Consolidar O Codigo Compartilhado Dos Reprodutores De Casos FSRS (P2)

Andamento em 2026-11-27 e 2026-11-28:

- conversao de avaliacao/estado, configuracao do agendador, montagem do cartao,
  resumo de resultado, calculo por deslocamento e processamento de cada revisao
  foram movidos para `reprodutor_casos_dart_compartilhado.dart`;
- os dois runners mantem seus formatos de entrada, parser UTC estrito versus
  flexivel, semente, duracao, normalizacao UTC de saida e captura de erro por
  caso; os comparadores Python continuam apontando para os mesmos CLIs;
- `dart format` para os tres arquivos Dart alterados passou; os dois runners
  iniciam a ponte Rust uma vez quando ha casos para processar, corrigindo o
  `StateError` que antes aparecia em cada revisao;
- a analise completa do pacote FSRS agora termina com `No issues found`; o unico
  `prefer_conditional_assignment` anterior foi resolvido com `??=`;
- a analise direcionada dos dois runners continua mostrando 17 avisos de
  Dartdoc; nao foram alterados conforme a orientacao do usuario de deixar
  Dartdoc para depois;
- os runners processaram os casos diretamente: 7 casos/33 passos padrao e 247
  casos de cobertura, dos quais 242 tiveram status `ok` e 5 casos `invalido_*`
  retornaram os `ArgumentError` esperados;
- a comparacao Python/Dart continua pendente: o checkout `py-fsrs-main` esperado
  ao lado do pacote nao existe neste workspace, portanto a equivalencia entre os
  resultados das duas linguagens ainda nao foi confirmada.

Arquivos e callers envolvidos:

- `eickrono-thimisu/dart-mobile-fsrs-rs-pt/tool/reprodutor_casos_dart.dart`,
  chamado por `ferramentas/comparar_py_dart.py`;
- `eickrono-thimisu/dart-mobile-fsrs-rs-pt/tool/reprodutor_casos_dart_cobertura.dart`,
  chamado por `ferramentas/comparar_cobertura_total_py_dart.py`.

Estado observado:

- os dois scripts repetem leitura JSON, conversao de avaliacao e estado,
  configuracao do agendador, criacao/resumo do cartao e processamento dos
  eventos;
- o reprodutor normal exige datas UTC e le o campo `casos`;
- o reprodutor de cobertura aceita datas flexiveis e `casos_scheduler`, usa
  semente para reproduzir aleatoriedade, aceita duracao da revisao e registra
  erros por caso/passo.

Definicao de pronto:

- a logica realmente comum tem uma implementacao reutilizada pelos dois CLIs;
- caminhos de entrada, tratamento de erro, campos de saida, datas/UTC,
  aleatoriedade com semente e compatibilidade com os dois scripts Python
  continuam preservados;
- os dois comparadores ainda invocam seus reprodutores e comparam os mesmos
  resultados antes e depois da refatoracao.

Prompt pronto para usar:

```text
Reduza a duplicacao entre os dois reprodutores Dart de casos FSRS. Antes de
alterar, verifique os callers nos dois comparadores Python e fixtures. Extraia
somente o processamento que e realmente comum, mantendo ambos os comandos e
seus contratos: `casos` versus `casos_scheduler`, datas UTC versus flexiveis,
semente aleatoria, duracao da revisao, captura de erro por caso e formato JSON
de saida. Evite criar uma camada configuravel maior que os scripts. Rode as
verificacoes/testes Dart e os dois comparadores Python existentes para
confirmar que as saidas continuam equivalentes.
```

### 14. Escolher Uma Fonte Para Os Scripts De Renderizacao De Realms (P3; concluido)

Status:

- concluido localmente em 2026-11-26: as copias do modulo foram removidas e
  sua documentacao agora aponta para `autorizacao/realms`.

Estado observado no `eickrono-autenticacao-servidor`:

- `autorizacao/realms/render-realms.sh` e
  `modulos/modulo-eickrono-keycloak/realms/render-realms.sh` sao identicos;
- `autorizacao/realms/gerar-apple-client-secret-jwt.sh` e a copia no modulo
  tambem sao identicos;
- Compose e Docker operacional apontam para `autorizacao/realms`; nao foram
  encontrados callers dos scripts na pasta `modulo-eickrono-keycloak/realms`;
- o POM atual empacota `src/main/resources` e `src/main/resources-filtradas`,
  enquanto o README do modulo descreve exports de realms. Confirmar se ha outro
  processo de release que consuma essas copias antes de removê-las.

Definicao de pronto:

- todas as referencias em Compose, Docker, CI, documentacao e empacotamento
  foram verificadas;
- existe uma fonte canonica para cada script e nenhuma etapa necessaria depende
  da copia removida;
- o fluxo de renderizacao continua substituindo somente placeholders de
  credenciais e preservando placeholders nativos do Keycloak.

Prompt pronto para usar:

```text
Resolva as copias identicas de render-realms.sh e
gerar-apple-client-secret-jwt.sh entre autorizacao/realms e
modulos/modulo-eickrono-keycloak/realms. Procure todos os usos em compose,
Dockerfiles, scripts, CI, documentacao e empacotamento. Confirme se a pasta do
modulo deve conter exports ou se essas duas copias nao sao consumidas. Mantenha
uma fonte canonica, remova apenas copias comprovadamente sem uso e atualize
referencias necessarias. Preserve validacoes, seguranca de segredos e o
comportamento de renderizacao seletiva; execute os testes/checks existentes dos
scripts.
```

### 15. Avaliar Os Conversores JWT Repetidos Sem Acoplar Os Servicos (P2)

Estado observado:

- `ConversorJwtFapi` tem implementacao identica nos projetos Autenticacao,
  Contas, Identidade e Thimisu Backend;
- os arquivos estao em
  `eickrono-autenticacao-servidor/modulos/modulo-eickrono-autenticacao/src/main/java/com/eickrono/api/identidade/infraestrutura/configuracao/ConversorJwtFapi.java`,
  `eickrono-contas-servidor/src/main/java/com/eickrono/api/contas/infraestrutura/configuracao/ConversorJwtFapi.java`,
  `eickrono-identidade-servidor/src/main/java/com/eickrono/api/identidade/infraestrutura/configuracao/ConversorJwtFapi.java` e
  `eickrono-thimisu-backend/modulos/thimisu-backend/src/main/java/com/eickrono/thimisu/backend/infraestrutura/configuracao/ConversorJwtFapi.java`;
- ela converte `scope`, `realm_access.roles`, `resource_access.*.roles` e
  `preferred_username`;
- tambem existem classes de configuracao Spring com nomes iguais ou estrutura
  proxima (`CorsProperties`, `FapiProperties`, `FiltroWhitelistIp`,
  `TlsMutuoProperties` e classes Swagger), mas nem todas tem exatamente os
  mesmos campos. `TlsMutuoProperties` inclui `portaInterna` em alguns servicos
  e nao em outros.
- a biblioteca `eickrono-arquitetura-clean-java` e voltada a regras de
  arquitetura e qualidade; nao deve ser usada como deposito de runtime de
  seguranca sem uma decisao propria.

Definicao de pronto:

- cada classe foi comparada em comportamento, config e testes, nao somente por
  nome ou similaridade textual;
- o conversor so e centralizado se existir um modulo de runtime apropriado e a
  cadencia de release nao acoplar indevidamente os servicos;
- se permanecer local, testes de cada servico documentam os mesmos contratos
  de claims e diferencas intencionais;
- propriedades de mTLS/Swagger/CORS divergentes continuam explicitas onde
  forem diferentes.

Prompt pronto para usar:

```text
Revise os clones de ConversorJwtFapi nos quatro servicos e as classes de
configuracao FAPI/CORS/mTLS/Swagger semelhantes. Compare codigo, callers,
configuracao efetiva e testes de cada servico. Centralize somente o
comportamento que tiver dono comum e puder ser consumido sem acoplamento de
release inseguro; nao use a biblioteca de regras arquiteturais como runtime
por conveniencia e nao crie novo modulo apenas para eliminar poucas linhas.
Mantenha as diferencas explicitas, especialmente portaInterna em mTLS. Garanta
testes de escopos, papeis de realm, papeis por recurso e nome de usuario em
cada servico afetado. Documente quais clones foram removidos e quais precisam
continuar locais.
```

### 16. Reduzir O Esqueleto Repetido Dos Heros Legados Do Site Eickrono (P3)

Arquivos e paginas envolvidos:

- `Eickrono/src/features/contato/components/SecaoHeroContatoLegado.jsx`, usado
  por `PaginaContato`;
- `Eickrono/src/features/impacto/components/SecaoHeroImpactoLegado.jsx`, usado
  por `PaginaImpacto`;
- `Eickrono/src/features/quem-somos/components/SecaoHeroQuemSomosLegado.jsx`,
  usado por `PaginaQuemSomos`.

Estado observado:

- os tres repetem estrutura de imagem responsiva, dimensoes estaticas,
  conteiner, grade, animacao e titulo;
- as classes CSS sao especificas por pagina e os dados diferem: Contato usa
  `subtitulo`, Impacto permite subtitulo opcional e Quem Somos usa `sobretitulo`
  antes do titulo;
- existem testes de componente e CSS associado a cada pagina. As diferencas
  podem ser intencionais no layout legado.

Definicao de pronto:

- reaproveita-se um componente comum existente se ele representar os layouts
  sem alterar o HTML/CSS visivel;
- classes, ordem de titulo, quebras de linha, midia responsiva, atributos de
  acessibilidade e prioridade de carregamento continuam iguais;
- testes dos tres componentes e verificacao visual das tres paginas passam;
- nao e criado um componente generico com muitas opcoes apenas para reduzir
  repeticao.

Prompt pronto para usar:

```text
Avalie a duplicacao entre os tres SecaoHero*Legado de Eickrono. Verifique o
componente SecaoDestaque e demais componentes comuns existentes, os tres
callers, folhas CSS e testes. Reutilize o que ja existe ou extraia o menor
trecho comum somente se os seletores e a apresentacao permanecerem iguais.
Preserve a ordem e semantica dos titulos, as diferencas subtitulo/sobretitulo,
imagens responsivas, dimensoes, acessibilidade, animacoes e classes usadas
pelas folhas CSS. Nao crie um componente mega-configuravel. Rode os testes das
3 paginas e valide visualmente os layouts afetados.
```

### 17. Revisar A Configuracao De Qualidade Java Repetida (P4; implementado no workspace)

Andamento em 2026-11-28:

- as tres copias locais do Checkstyle foram substituidas pelo recurso comum de
  `com.eickrono:eickrono-arquitetura-clean-qualidade-config:1.0.0-SNAPSHOT`, no
  projeto modelo `eickrono-arquitetura-clean-java`;
- o filtro SpotBugs comum de Autenticacao e Contas foi movido para o mesmo
  artefato; Identidade combina o filtro-base com suas tres excecoes locais;
- o artefato de recursos foi separado do artefato Checkstyle de documentacao,
  preservando as regras Javadoc existentes. Nenhuma regra ou severidade foi
  removida para reduzir alertas;
- as versoes existentes do plugin Checkstyle (`3.3.1`) e do motor (`10.14.2`)
  foram preservadas; `inputEncoding` substitui o parametro antigo que o Maven
  reportava como desconhecido;
- os quatro modulos consumidores (Autenticacao, Keycloak, Contas e Identidade)
  apontam para os recursos compartilhados; as verificacoes Checkstyle diretas
  reportaram zero violacoes. SpotBugs passou em Autenticacao, Contas e
  Identidade; no Keycloak, a verificacao completa manteve cinco achados de
  codigo descritos abaixo;
- `make verify` passou no projeto modelo. `make security` concluiu BOM e
  Gitleaks sem achados, mas o OSV Scanner nao acessou `api.osv.dev` por falha de
  DNS;
- o `verify` completo de Contas e Identidade continua falhando no Checkstyle
  herdado de documentacao (194 e 2646 achados, respectivamente). No modulo
  Keycloak, o SpotBugs completo encontrou cinco achados de codigo que nao
  correspondem ao filtro compartilhado e, portanto, foram mantidos;
- o novo artefato e SNAPSHOT e ainda nao foi publicado; foi instalado somente no
  `~/.m2` deste ambiente. Os quatro modulos consumidores resolveram os recursos
  em execucao offline; outros ambientes precisam instalar o modulo do modelo ou
  consumir o SNAPSHOT pelo repositorio Maven corporativo.

### 18. Consolidar Overlays Repetidos De Abertura De Carta No App (P3; concluido)

Andamento em 2026-11-28:

- os fluxos de selecao e cadastro agora usam `BloqueioAbrirRegistroCarta`, que
  guarda uma unica implementacao da estrutura visual;
- os pesos foram preservados nos chamadores: `w700` na selecao e `w600` no
  cadastro; cor, opacidade, mensagem, indicador e absorcao de toques tambem
  permanecem iguais;
- a classe `BloqueioPosicionamentoCartaRegistro`, o helper
  `construirCorpoComBloqueioInicial` e a view duplicada foram removidos depois
  de uma busca no workspace confirmar que nao tinham outros callers;
- os testes widget da selecao (8, incluindo a verificacao explicita de `w600`
  e `w700`) e do cadastro (19) passaram; `dart format` passou;
- a analise Dart global ainda reporta cinco avisos em outros arquivos; o plugin
  `analysis_server_plugin` nao foi instalado por falta de acesso ao `pub.dev`;
- a analise de metricas do dart_code_linter ainda aponta limites no controlador
  grande `controlador_criar_deck.dart`; o helper novo nao recebeu alertas;
- `scripts/check_padroes_visuais.sh` ainda falha em quatro linhas de
  `lib/apresentacao/widgets/ilustracao_erro_critico.dart`, arquivo nao alterado
  nesta tarefa.

Arquivos envolvidos:

- `eickrono-thimisu/eickrono-thimisu-app/lib/apresentacao/paginas/decks/pagina_selecionar_cartas_agrupamento.dart`;
- `eickrono-thimisu/eickrono-thimisu-app/lib/apresentacao/paginas/decks/bloqueio_abrir_registro_carta.dart`;
- `eickrono-thimisu/eickrono-thimisu-app/lib/apresentacao/paginas/home/pagina_registro_carta.dart`;
- `eickrono-thimisu/eickrono-thimisu-app/lib/apresentacao/paginas/home/registro_carta/componentes_auxiliares_registro_carta.dart`;
- `eickrono-thimisu/eickrono-thimisu-app/lib/apresentacao/paginas/home/registro_carta/bloqueio_posicionamento_carta_registro.dart` (removido por nao ter callers).
- `eickrono-thimisu/eickrono-thimisu-app/test/apresentacao/paginas/decks/pagina_selecionar_cartas_agrupamento_widget_test.dart`.

Definicao de pronto:

- cada overlay usado tem uma unica implementacao;
- a mensagem traduzida, opacidade, indicador, absorcao de toques e aparencia
  continuam iguais em cada tela;
- componentes sem callers sao removidos somente depois de confirmar que nao sao
  consumidos por outro pacote ou por referencias dinamicas.

Prompt pronto para usar:

```text
Consolide os overlays repetidos de abertura/posicionamento de carta no app
Thimisu. Antes de remover arquivos, confira todos os callers em lib, test e
exports. Reutilize BloqueioAbrirRegistroCarta ou o componente de posicionamento
existente, mantendo mensagem, cores, opacidade, indicador, absorcao de toques e
o peso tipografico especifico de cada tela. Remova somente componentes/helpers
sem consumidores confirmados. Rode dart format, analise Dart do app e os testes
widget da selecao de cartas e do cadastro de carta.
```

### 19. Centralizar A Regra De Edicao De Rascunhos No App (P4; concluido)

Andamento em 2026-11-28:

- a regra comum foi centralizada em `edicaoRascunhoBloqueada`, usada nas 15
  operacoes do controlador e dos modulos de edicao de cartas, imagens, tags e
  sugestoes;
- o helper retorna bloqueado somente quando `modoEdicao` e `ignorandoAlteracoes`
  sao falsos, preservando a permissao temporaria usada durante a hidratacao;
- um teste unitario cobre as quatro combinacoes dos dois booleanos e passou; a
  busca confirmou 15 usos e nenhum guard inline antigo.

Arquivos envolvidos:

- `eickrono-thimisu/eickrono-thimisu-app/lib/funcionalidades/cartas/aplicacao/controladores/criar_deck/edicao_cartas_rascunho.dart`;
- `eickrono-thimisu/eickrono-thimisu-app/lib/funcionalidades/cartas/aplicacao/controladores/criar_deck/edicao_imagens_rascunho.dart`;
- `eickrono-thimisu/eickrono-thimisu-app/lib/funcionalidades/cartas/aplicacao/controladores/criar_deck/tags_e_sugestoes_rascunho.dart`;
- `eickrono-thimisu/eickrono-thimisu-app/lib/funcionalidades/cartas/aplicacao/controladores/controlador_criar_deck.dart`;
- `eickrono-thimisu/eickrono-thimisu-app/lib/funcionalidades/cartas/aplicacao/controladores/criar_deck/politica_edicao_rascunho.dart`.
- `eickrono-thimisu/eickrono-thimisu-app/test/funcionalidades/cartas/aplicacao/politica_edicao_rascunho_test.dart`.

Prompt pronto para usar:

```text
Consolide a regra de bloqueio de alteracao de rascunho em
`edicaoRascunhoBloqueada`, usando-a nas 15 operacoes do controlador e dos
modulos de edicao de cartas, imagens, tags e sugestoes. Preserve o bloqueio fora
do modo de edicao e a permissao durante hidratacao (`ignorandoAlteracoes`).
Mantenha o helper pequeno, sem ampliar a API publica do app. Rode o teste
`politica_edicao_rascunho_test.dart`, os testes dos controladores afetados e a
analise Dart.
```

## Duplicacoes Que Nao Devem Ser Removidas Sem Nova Evidencia

- Os arquivos `eickrono_arquitetura.yaml` presentes em consumidores Dart sao
  configuracao exigida localmente pelo modelo de integracao Dart; manter as
  copias por projeto enquanto esse contrato continuar vigente. Isso inclui os
  consumidores Autenticacao Cliente, FSRS, Thimisu Core e Thimisu App.
- Migrations de atestacao semelhantes entre Identidade (`V6`) e Thimisu (`V4`)
  pertencem a historicos de schema separados; no Thimisu uma migration
  posterior (`V13`) ainda remove tabelas antigas. Nao apagar nem combinar
  migrations ja aplicadas; novas mudancas devem ser aditivas e especificas do
  banco dono.
- Arquivos de localizacao Dart e bindings Rust gerados devem ser regenerados
  pela ferramenta de origem, nao editados nem consolidados manualmente.
- `flashcard` aponta para `eickrono-thimisu` por symlink; nao e uma segunda
  copia do codigo.
- `eickrono-documentos/biblioteca/especificacoes` guarda copias de documentos,
  nao outra implementacao de runtime. A biblioteca e sincronizada pelo script
  do proprio repositorio.
- Os workflows CI identicos encontrados sao muito pequenos. Nao criar workflow
  remoto reutilizavel para eles sem evidencia de manutencao frequente que
  compense a dependencia entre repositorios.
- `ConfirmadorPessoaCadastroHttp` e `ProvisionadorPerfilSistemaHttp` compartilham
  trechos de montagem de requisicao HTTP, mas executam operacoes e contratos
  diferentes. Nao criar um cliente generico para esses dois adaptadores sem
  encontrar uma regra de negocio ou protocolo comum alem do boilerplate HTTP.

## Observacao Final

Quando uma frente atravessar app, Keycloak, `identidade`, `contas` e infraestrutura
ao mesmo tempo:

- usar o documento cross-service ou o consolidado como fonte principal;
- deixar aqui apenas o desdobramento local que realmente pertence ao
  `servidor de autenticacao`.

## Andamento em 2026-12-07 — cliente OAuth de Pagamentos para Identidade

- Adicionado o cliente confidencial `eickrono-pagamento-servidor` às fontes dos
  realms não produtivos de dev, HML, homologação e STG, com audiência
  `api-identidade-eickrono`, conta de serviço e sem fluxos de login de usuário.
- `render-realms.sh` agora substitui o segredo desse cliente quando o placeholder
  existir. Foram criados segredos distintos em dev, HML e STG; a fonte antiga de
  homologação compartilha a variável de HML. Nenhuma credencial anterior ou
  configuração de produção foi alterada.
- A instância Keycloak dev em execução recebeu o cliente. O segredo OAuth foi
  armazenado no Cofre dev no alias `provedor/dev/identidade-pagamento-oauth-client-secret`
  e verificado por leitura. O smoke real leu essa credencial do Cofre, emitiu
  token de client credentials e chamou a Identidade com o certificado de
  Pagamentos e o segredo interno; um `sub` sintético inexistente recebeu `404`.
  Nenhum registro foi alterado.
- HML/STG foram atualizados apenas nas fontes e arquivos de ambiente; seus
  Keycloaks em execução não foram alterados nem testados. A porta e o adaptador
  Java de Pagamentos existem; nenhum caso de uso financeiro os chama ainda.

## Segurança do Compose local STG — 2026-12-07

- [x] Keycloak e listeners Spring configurados com HTTPS; as APIs locais são vinculadas apenas a `127.0.0.1`.
- [x] Portas de backchannel `mTLS` removidas das publicações do host; autenticação, identidade e Thimisu usam a rede privada `eickrono-interno-stg`.
- [x] Gerador STG preserva as senhas existentes, aplica permissões restritas às chaves privadas e cria truststore de runtime com CAs públicas e CA STG. Certificados locais foram regenerados porque o certificado do Keycloak anterior não tinha uso `serverAuth`.
- [x] Sintaxe Compose e certificados validados com valores temporários apenas no processo; nenhum placeholder foi gravado.
- [ ] A stack ainda não pode ser iniciada com o `.env` atual: faltam valores para `DOCUMENTACAO_SWAGGER_AUTENTICACAO_SENHA`, `DOCUMENTACAO_SWAGGER_SENHA`, `INTEGRACAO_IDENTIDADE_JWT_INTERNO_CLIENT_SECRET`, `INTEGRACAO_PERFIL_JWT_INTERNO_CLIENT_SECRET` e `INTEGRACAO_AUTENTICACAO_JWT_INTERNO_CLIENT_SECRET` do Thimisu. Obter os valores existentes correspondentes sem gerar substitutos e validar o fluxo entre contêineres.
- [ ] Validar separadamente os listeners e grupos de segurança da implantação STG na AWS; os task definitions ainda contêm chamadas internas HTTP ao Keycloak em `auth-stg-interno...:8080` e publicam a porta `8443` dentro da VPC. O repositório não declara as regras dos grupos de segurança, então ainda não está confirmado que `8443` aceita tráfego apenas dos serviços pares. A configuração local do Docker não restringe a rede da AWS.
## Consulta operacional Stripe em dev — 2026-12-08

- [x] Adicionar ao realm fonte o client confidencial `suporte-pagamentos` e o escopo opcional `pagamentos:webhooks:consultar`, com audiência exclusiva de Pagamentos, conta de serviço, sem login de usuário e sem escopos padrão.
- [x] Provisionar a mesma identidade no Keycloak dev ativo e validar emissão `client_credentials` com `azp`, audiência, escopo e vínculo RFC 8705 ao certificado cliente dedicado.
- [x] Incluir geração seletiva do certificado `suporte-pagamentos` no gerador canônico e documentar seu uso.
- [x] Validar consulta HTTP/mTLS 200 a evento terminal sintético em PostgreSQL efêmero com metadados sanitizados; UUID desconhecido 404 e certificado ausente/divergente 401. O esquema foi mínimo e manual, sem Flyway ou evento real de gateway.
- [ ] Criar/selecionar consumidor de suporte e validar com o esquema migrado e uma ocorrência real persistida em Pagamentos. HML, STG e produção não foram alterados.
