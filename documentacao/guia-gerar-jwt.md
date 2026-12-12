# Guia: Gerar um JWT para testes

Este passo a passo foi escrito para quem está gerando tokens pela primeira vez. Ele mostra como usar o Keycloak local (ambiente `dev`) e, ao final, explica as diferenças para staging (`stg`).

### Mapa rápido dos passos

| Etapa | Objetivo | Fase | Frequência |
|-------|----------|------|-----------|
| 1. Preparar o ambiente | Garantir que o stack `dev` (Keycloak + APIs) está em execução | Configuração | Sempre que iniciar um novo ciclo de testes |
| 2. Entrar no console administrativo | Acessar o Keycloak como administrador e selecionar o realm correto | Configuração | Toda vez que precisar criar/ajustar clientes ou usuários |
| 3. Conferir/criar o cliente OIDC | Registrar o app público ou cliente confidencial do backend | Configuração | Uma vez por cliente (ajuste apenas quando mudar requisitos) |
| 4. Guardar segredo do backend | Obter `client_secret` somente para cliente confidencial de serviço | Configuração | Sempre que criar o cliente ou regerar o segredo |
| 5. Garantir que os escopos estejam disponíveis | Associar os escopos/roles que as APIs exigem | Configuração | Uma vez por cliente; revise ao surgir novo escopo |
| 6. Criar usuário de testes | Provisionar usuário para Authorization Code + PKCE e testes legados locais | Configuração | Quando precisar simular usuários novos |
| 7. Emitir token de usuário | Login do app ainda usa ROPC legado; migração para Authorization Code + PKCE pendente | Teste | Em dev, use o login do app; não considere o fluxo pronto para produção |
| 8. Emitir token (`client_credentials`) | Gerar token de serviço (sem usuário) | Teste | Quando validar integrações servidor-servidor |
| 9. Usar o token nas APIs | Aplicar o token via Swagger/cURL | Teste | Todas as chamadas que forem exercitadas |

> Observação: os comandos de linha de comando a seguir utilizam `jq` para manipular JSON. Em macOS, instale com `brew install jq`; em Debian/Ubuntu, `sudo apt-get install jq`.
> O realm padrão do Keycloak local agora chama-se `eickrono`.

## 1. Preparar o ambiente

1. Certifique-se de que o Docker Compose de desenvolvimento está rodando:
   ```bash
   cd infraestrutura/dev
   docker compose up --build -d
   ```
2. Abra `https://localhost:8443/` no navegador. Você deve ver a tela inicial do Keycloak com o botão **Administration Console**.

**Validação rápida (CLI)**
```bash
# Confere se o container do Keycloak subiu e está healthy
cd infraestrutura/dev
docker compose ps eickrono-keycloak-dev

# Alternativa: testa se o endpoint responde com HTTP 200
curl --cacert certificados/backchannel-ca.crt -I https://localhost:8443
```

## 2. Entrar no console administrativo

1. Clique em **Administration Console**.
2. Informe o usuário e a senha do administrador configurados nas variáveis `KEYCLOAK_ADMIN` e `KEYCLOAK_ADMIN_PASSWORD` do arquivo `.env`.
3. Após entrar, verifique no canto superior esquerdo se o *realm* selecionado é `eickrono`. Caso veja outro nome, abra o seletor (nome do realm atual) e escolha `eickrono`.

**Comandos equivalentes (kcadm)**
```bash
# Carrega as variaveis do arquivo .env (ajuste o caminho/ambiente conforme necessario)
set -a
source infraestrutura/dev/.env
set +a
REALM=eickrono

# Garante que o Keycloak recebeu as credenciais administrativas
docker exec -it eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh config credentials \
  --server https://localhost:8443 \
  --realm master \
  --user "$KEYCLOAK_ADMIN" \
  --password "$KEYCLOAK_ADMIN_PASSWORD"
```

**Validação**
```bash
# Lista o realm `eickrono` para confirmar acesso
docker exec -it eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh get realms/${REALM} --fields id,realm,enabled
```

## 3. Conferir (ou criar) o cliente confidencial

1. No menu lateral, clique em **Clients**.
2. Use o campo de busca para localizar o `client_id` desejado (ex.: `app-flutter-local`). Se o cliente já existir, clique nele e pule para a etapa 4.
3. Para criar um novo cliente:
   - Clique em **Create client**.
   - Em **Client ID**, use um nome que identifique claramente a origem e o ambiente (ex.: `app-flutter-local`). No projeto, adotamos a convenção `app-<canal>-<ambiente>` para facilitar auditoria.
   - Em **Client name** (opcional), preencha uma descrição amigável como “App Flutter (dev)”. Esse texto aparece em telas administrativas e ajuda a equipe a reconhecer o cliente.
   - Em **Description**, registre o propósito do cliente (ex.: “Aplicativo Flutter local consumindo APIs Identidade/Contas”). É útil para auditorias futuras.
   - Mantenha **Always display in UI** desmarcado. Habilite apenas se quiser que o cliente apareça na tela de escolha de aplicações do Keycloak; no monorepo isso não é necessário.
   - Mantenha **Client type = OpenID Connect**, o protocolo usado pelas APIs.
   - Clique em **Next**.
   - Na etapa **Capabilities**, configure da seguinte maneira:
     - Para `app-flutter-*`, deixe **Client authentication** desmarcado: o app móvel é um cliente público e não pode guardar `client_secret`.
     - **Standard flow**: habilite Authorization Code com PKCE para o login interativo do app.
     - **Direct access grants**: não habilite em clientes novos. O realm atual ainda mantém essa opção por compatibilidade com o login legado, que usa `grant_type=password`; migrar esse fluxo é uma pendência crítica descrita em `seguranca_ecossistema_dev.md`.
     - **Service accounts roles**: deixe desmarcado em `app-flutter-*`. Chamadas `client_credentials` exigem um cliente confidencial separado, usado apenas por um backend.
     - **Authorization**: deixe desmarcado. Esse recurso habilita políticas de autorização fina dentro do Keycloak (ABAC/RBAC). As APIs Eickrono já implementam suas próprias regras, então ativar aqui só adicionaria complexidade.
     - **Implicit flow**, **Device authorization grant** e demais opções especiais: mantenha desmarcadas, pois não são utilizadas no monorepo.
     - **OAuth 2.0 Device Authorization Grant**: continue desmarcado. Esse fluxo é pensado para dispositivos sem navegador completo (TVs, consoles), cenário que não atendemos hoje.
   - Clique em **Next** para revisar as demais abas:
     - **Login settings**: registre somente as URIs de retorno exatas configuradas no app. Para cliente nativo, permita HTTP apenas no callback de loopback quando esse for o mecanismo realmente usado.
     - **General settings**: valide que o `Root URL` e `Home URL` estão vazios e que `Service Accounts Enabled` está desabilitado para `app-flutter-*`.
     - **Capability config**: confirme se os itens habilitados na primeira tela permanecem marcados. Não é necessário ativar mais nada aqui.
   - Por fim, clique em **Save**.

**Comandos (criação/atualização via CLI)**

O exemplo abaixo corresponde ao cliente público `app-flutter-local` já usado
pelo login legado em dev. Ele mantém Direct Access Grants temporariamente para
não interromper esse fluxo; não copie essa opção para um cliente novo nem para
outro ambiente. A desativação depende da migração do login para PKCE descrita
em `seguranca_ecossistema_dev.md`.

```bash
REALM=eickrono
CLIENT_ID=app-flutter-local
CLIENT_NAME="App Flutter (dev)"
CLIENT_DESCRIPTION="Aplicativo Flutter local consumindo APIs Identidade/Contas"

# Verifica se o cliente já existe (usa jq para extrair o ID)
CLIENT_UUID=$(docker exec -i eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh get clients \
  -r ${REALM} \
  -q clientId="${CLIENT_ID}" \
  --fields id | jq -r '.[0].id // empty')

if [ -z "$CLIENT_UUID" ]; then
  # Cria o cliente confidencial com os fluxos necessários
  docker exec -i eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh create clients \
    -r ${REALM} \
    -f - <<EOF
{
  "clientId": "${CLIENT_ID}",
  "name": "${CLIENT_NAME}",
  "description": "${CLIENT_DESCRIPTION}",
  "protocol": "openid-connect",
  "publicClient": true,
  "standardFlowEnabled": true,
  "directAccessGrantsEnabled": true,
  "serviceAccountsEnabled": false,
  "redirectUris": [
    "http://localhost/*",
    "http://127.0.0.1/*"
  ]
}
EOF
else
  # Atualiza as configurações principais sem recriar o cliente
  docker exec -i eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh update "clients/${CLIENT_UUID}" \
    -r ${REALM} \
    -f - <<EOF
{
  "name": "${CLIENT_NAME}",
  "description": "${CLIENT_DESCRIPTION}",
  "standardFlowEnabled": true,
  "directAccessGrantsEnabled": true,
  "serviceAccountsEnabled": false,
  "redirectUris": [
    "http://localhost/*",
    "http://127.0.0.1/*"
  ]
}
EOF
fi
```

**Validação**
```bash
REALM=eickrono
# Lista o cliente e verifica se os fluxos desejados estão habilitados
docker exec -it eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh get clients \
  -r ${REALM} \
  -q clientId=app-flutter-local \
  --fields 'id,clientId,name,redirectUris,standardFlowEnabled,directAccessGrantsEnabled,serviceAccountsEnabled'
```

## 4. Segredo de cliente servidor

`app-flutter-*` é público e não tem segredo. Para `client_credentials`, use um
cliente confidencial separado, com service account e escopos mínimos; mantenha
o segredo apenas no backend/cofre. Nunca copie segredo de serviço para o app.

1. Na página do cliente confidencial do backend, clique na aba **Credentials**.
2. Em **Client secret**, clique em **Copy** para copiar o valor existente ou em **Regenerate** para criar um novo.
3. Salve o segredo em algum local temporário. Ele será necessário para chamadas com `client_credentials`.

**Comandos**
```bash
REALM=eickrono
CLIENT_ID=app-flutter-local
CLIENT_UUID=$(docker exec -i eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh get clients \
  -r ${REALM} \
  -q clientId="${CLIENT_ID}" \
  --fields id | jq -r '.[0].id')

# Mostra o segredo atual (não exibe se o cliente for público)
docker exec -it eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh get "clients/${CLIENT_UUID}" \
  -r ${REALM} \
  --fields secret

# Para regerar e já armazenar em variável
NEW_SECRET=$(docker exec -i eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh update "clients/${CLIENT_UUID}/client-secret" \
  -r ${REALM} \
  | jq -r '.value')
echo "Novo segredo: ${NEW_SECRET}"
```

**Validação**
```bash
REALM=eickrono
# Confere se o segredo está cadastrado e ativo
docker exec -it eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh get "clients/${CLIENT_UUID}" \
  -r ${REALM} \
  --fields clientId,secret
```

## 5. Garantir que os escopos estejam disponíveis

1. Com o cliente aberto, use as abas horizontais logo abaixo do título (ex.: **Settings**, **Credentials**, **Client scopes**...) e clique em **Client scopes**.
2. Observe as tabelas **Assigned default client scopes** e **Assigned optional client scopes**. Confira se os escopos que as APIs esperam (`openid`, `contas:ler`, `identidade:ler` etc.) aparecem em uma dessas listas. No projeto deixamos `openid` como *default* e os demais como *optional*, pois chamamos explicitamente via `scope=...`.
3. Caso o escopo não exista ainda:
   - Volte ao menu lateral e clique em **Client scopes** (fora do cliente).
   - Pressione **Create client scope**, informe o nome exato (ex.: `contas:ler`), deixe o tipo como `Default` e clique em **Save**.
   - Retorne ao cliente (menu **Clients** > selecione o `client_id`), entre novamente na aba **Client scopes**, clique em **Add client scope**, escolha o escopo recém-criado e marque como **Optional**.

**Comandos**
```bash
REALM=eickrono
CLIENT_ID=app-flutter-local
CLIENT_UUID=$(docker exec -i eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh get clients \
  -r ${REALM} \
  -q clientId="${CLIENT_ID}" \
  --fields id | jq -r '.[0].id')

# Lista escopos existentes
docker exec -it eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh get client-scopes -r ${REALM} --fields id,name

# Cria o escopo se ele ainda não existir
SCOPE_NAME="contas:ler"
docker exec -i eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh get client-scopes \
  -r ${REALM} \
  -q name="${SCOPE_NAME}" \
  --fields id | jq -e '.[0].id' >/dev/null 2>&1 || \
docker exec -it eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh create client-scopes \
  -r ${REALM} \
  -s name="${SCOPE_NAME}" \
  -s protocol=openid-connect

# Recupera o ID do escopo e associa como optional ao cliente
SCOPE_ID=$(docker exec -i eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh get client-scopes \
  -r ${REALM} \
  -q name="${SCOPE_NAME}" \
  --fields id | jq -r '.[0].id')

docker exec -it eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh create "clients/${CLIENT_UUID}/optional-client-scopes/${SCOPE_ID}" \
  -r ${REALM}

# Para escopos default (ex.: openid), basta trocar "optional-client-scopes" por "default-client-scopes"
```

> Observação: o `kcadm` pode retornar “Resource not found” ao tentar anexar client scopes opcionais em versões recentes do Keycloak. Quando isso ocorrer, conclua manualmente pelo console em **Clients > app-flutter-local > Client scopes > Add client scope**, marcando `contas:ler` e `identidade:ler` como *Optional*. Em seguida, execute o bloco de validação abaixo para confirmar que os escopos apareceram na lista.

**Validação**
```bash
REALM=eickrono
# Mostra os escopos opcionais associados ao cliente
docker exec -it eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh get "clients/${CLIENT_UUID}/optional-client-scopes" \
  -r ${REALM} \
  --fields name

# Verifica os escopos default
docker exec -it eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh get "clients/${CLIENT_UUID}/default-client-scopes" \
  -r ${REALM} \
  --fields name
```

## 6. Criar (ou ajustar) um usuário de testes

1. No menu lateral, clique em **Users** e depois em **Add user**.
2. Preencha **Username** (ex.: `teste.dev`). Os demais campos são opcionais neste momento.
3. Clique em **Create**.
4. Abra o usuário recém-criado e vá à aba **Credentials**.
5. Clique em **Set password**, informe a senha desejada, desmarque **Temporary** (para evitar troca obrigatória no primeiro login) e clique em **Save**.
6. Vá para a aba **Role mapping**:
   - Em **Client roles**, selecione o cliente que expõe as permissões (ex.: `api-identidade` ou `api-contas`).
   - Selecione e adicione as roles necessárias (`contas:ler`, `identidade:ler`, `openid` etc.).
   - Caso alguma role não exista, crie em **Clients** > `<cliente>` > **Roles** > **Add role** e repita a atribuição.
   - Preencha também **Email**, **First name** e **Last name** na aba **Details** e marque **Email verified** para evitar o erro “Account is not fully set up”.

**Comandos**
```bash
REALM=eickrono
USER_USERNAME=teste.dev
USER_PASSWORD='SenhaForte123!'
USER_EMAIL='teste.dev@exemplo.com'

# Cria o usuário se ainda não existir
USER_ID=$(docker exec -i eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh get users \
  -r ${REALM} \
  -q username="${USER_USERNAME}" \
  --fields id | jq -r '.[0].id // empty')

if [ -z "$USER_ID" ]; then
  USER_ID=$(docker exec -i eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh create users \
    -r ${REALM} \
    -s username="${USER_USERNAME}" \
    -s enabled=true \
    -i)
fi

# Define a senha definitiva
docker exec -it eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh set-password \
  -r ${REALM} \
  --userid "${USER_ID}" \
  --new-password "${USER_PASSWORD}" \
  --temporary false

# Preenche dados básicos e marca o e-mail como verificado
docker exec -it eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh update "users/${USER_ID}" \
  -r ${REALM} \
  -s email="${USER_EMAIL}" \
  -s emailVerified=true \
  -s firstName='Teste' \
  -s lastName='Dev'

# Atribui roles do cliente
CLIENT_ID=app-flutter-local
docker exec -it eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh add-roles \
  -r ${REALM} \
  --uusername "${USER_USERNAME}" \
  --cclientid "${CLIENT_ID}" \
  --rolename contas:ler \
  --rolename identidade:ler \
  --rolename openid
```

**Validação**
```bash
REALM=eickrono
# Confere dados básicos do usuário
docker exec -it eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh get "users/${USER_ID}" -r ${REALM} --fields username,enabled

# Lista as roles de cliente associadas
CLIENT_UUID=$(docker exec -i eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh get clients -r ${REALM} -q clientId="${CLIENT_ID}" --fields id | jq -r '.[0].id')
docker exec -it eickrono-keycloak-dev /opt/keycloak/bin/kcadm.sh get "users/${USER_ID}/role-mappings/clients/${CLIENT_UUID}" \
  -r ${REALM} \
  --fields roles
```

## 7. Registro do fluxo legado com `grant_type=password`

Os comandos desta seção ficam apenas como registro do fluxo legado; não os
execute nem substitua os exemplos por credenciais. A senha na linha de comando
pode ficar no histórico do shell ou ser visível no processo. O RFC 9700
determina que ROPC não deve ser usado; não copie esse grant para o app nem para
produção. O login humano ainda precisa migrar para Authorization Code com PKCE.

```bash
curl --cacert infraestrutura/dev/certificados/backchannel-ca.crt -X POST https://localhost:8443/realms/eickrono/protocol/openid-connect/token \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  -d 'client_id=app-flutter-local' \
  -d 'grant_type=password' \
  -d 'username=<usuario_ou_email>' \
  -d 'password=<senha>' \
  -d 'scope=openid contas:ler identidade:ler'
```

O trecho acima não é um procedimento de teste. Para obter token humano durante
a migração, use o login do app; para tokens de serviço, use a seção
`client_credentials` deste guia.

O exemplo de validação abaixo também é mantido apenas como registro histórico;
não o execute nem forneça uma senha real nas variáveis do shell.
```bash
RESPONSE=$(curl --cacert infraestrutura/dev/certificados/backchannel-ca.crt -s https://localhost:8443/realms/eickrono/protocol/openid-connect/token \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  -d 'client_id=app-flutter-local' \
  -d 'grant_type=password' \
  -d "username=${USER_EMAIL:-${USER_USERNAME}}" \
  -d "password=${USER_PASSWORD}" \
  -d 'scope=openid contas:ler identidade:ler')

ACCESS_TOKEN=$(echo "$RESPONSE" | jq -r '.access_token')
echo "Token emitido? $( [ -n "$ACCESS_TOKEN" ] && echo SIM || echo NAO )"

# Testa um endpoint protegido usando o token
curl --cacert infraestrutura/dev/certificados/backchannel-ca.crt -s -o /dev/null -w '%{http_code}\n' \
  -H "Authorization: Bearer ${ACCESS_TOKEN}" \
  https://127.0.0.1:8081/actuator/health

# Se o endpoint acima exigir autenticacao diferente, teste uma rota funcional da API (ex.: /api/conta/vinculos-organizacionais) para validar os escopos.
```

## 8. Emitir token com `grant_type=client_credentials`

Use somente para integração servidor-servidor. Substitua as variáveis abaixo por
um cliente confidencial provisionado para o serviço e nunca use `app-flutter-*`.

```bash
SERVICE_CLIENT_ID='<cliente_confidencial_do_backend>'
SERVICE_CLIENT_SECRET='<segredo_do_backend>'
curl --cacert infraestrutura/dev/certificados/backchannel-ca.crt -X POST https://localhost:8443/realms/eickrono/protocol/openid-connect/token \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  -d "client_id=${SERVICE_CLIENT_ID}" \
  -d "client_secret=${SERVICE_CLIENT_SECRET}" \
  -d 'grant_type=client_credentials' \
  -d 'scope=openid contas:ler identidade:ler'
```

- Substitua `CLIENT_SECRET` pelo valor copiado na etapa 4.
- O Keycloak retornará um `access_token` sem `refresh_token` (como esperado para client credentials).

**Validação**
```bash
SERVICE_RESPONSE=$(curl --cacert infraestrutura/dev/certificados/backchannel-ca.crt -s https://localhost:8443/realms/eickrono/protocol/openid-connect/token \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  -d "client_id=${SERVICE_CLIENT_ID}" \
  -d "client_secret=${SERVICE_CLIENT_SECRET}" \
  -d 'grant_type=client_credentials' \
  -d 'scope=openid contas:ler identidade:ler')

SERVICE_TOKEN=$(echo "$SERVICE_RESPONSE" | jq -r '.access_token')
echo "Token de serviço emitido? $( [ -n "$SERVICE_TOKEN" ] && echo SIM || echo NAO )"

# Verifica acesso a um endpoint que aceita escopo de serviço
curl -s -o /dev/null -w '%{http_code}\n' \
  -H "Authorization: Bearer ${SERVICE_TOKEN}" \
  http://localhost:18082/actuator/health

# Se o health ainda responder 401, valide se o serviço está em execução ou teste um endpoint que realmente exija os escopos `contas:ler`/`identidade:ler`.
```

## 9. Usar o token para testar as APIs

1. Abra o Swagger desejado (`https://127.0.0.1:8081/swagger-ui/index.html` para Autenticacao, `http://127.0.0.1:18082/swagger-ui/index.html` para Contas).
2. Clique no botão **Authorize** (cadeado).
3. Selecione `bearer-jwt` e preencha com `Bearer <access_token>`.
4. Clique em **Authorize**. A partir daí, todas as chamadas feitas pelo Swagger usarão o token informado.
5. Para trocar o token, clique em **Authorize** novamente e use **Logout** antes de colar o novo valor.

**Comandos**
```bash
# Reutiliza o ACCESS_TOKEN ou SERVICE_TOKEN obtido acima
curl --cacert infraestrutura/dev/certificados/backchannel-ca.crt -H "Authorization: Bearer ${ACCESS_TOKEN}" https://127.0.0.1:8081/api/conta/vinculos-organizacionais

# Para a API de contas:
curl -H "Authorization: Bearer ${SERVICE_TOKEN}" http://localhost:18082/contas
```

**Validação**
```bash
# Verifica se a chamada retornou HTTP 200
curl --cacert infraestrutura/dev/certificados/backchannel-ca.crt -s -o /dev/null -w '%{http_code}\n' \
  -H "Authorization: Bearer ${ACCESS_TOKEN}" \
  https://127.0.0.1:8081/api/conta/vinculos-organizacionais
```

## 10. Adaptando para staging (`stg`)

1. **Suba o stack de staging**
   ```bash
   cd infraestrutura/stg
   docker compose up --build -d
   ```
   Esse ambiente replica os certificados e variáveis usados em staging real.

2. **Ajuste DNS/hosts para o hostname externo**
   - Adicione a linha `127.0.0.1  oidc-stg.eickrono.store` em `/etc/hosts` (ou configure seu proxy corporativo) para que o navegador resolva o domínio quando estiver testando localmente.

3. **Acesse o admin do Keycloak de staging**
   - URL: `https://oidc-stg.eickrono.store/admin/`
   - Realm: `eickrono`
   - Credenciais: utilize o usuário administrador exclusivo de `stg` (definido no cofre corporativo). Não reaproveite o admin de `dev`.

4. **Replique o cliente com o nome do ambiente**
   - Siga as etapas da seção 3 escolhendo um `client_id` coerente (ex.: `app-flutter-stg`).
   - Garanta que os redirecionamentos (`Valid redirect URIs`) apontem para os domínios de staging (`https://auth-stg.eickrono.store/*`, `http://localhost/*` se precisar testar localmente via tunnel).
   - Segredo, roles e escopos são próprios desse ambiente: gere novos valores em **Credentials** e atribua as roles conforme a política de staging.

5. **Atualize as requisições `curl`**
   ```bash
   SERVICE_CLIENT_ID='<cliente_confidencial_de_stg>'
   SERVICE_CLIENT_SECRET='<segredo_do_backend_em_stg>'
   curl -X POST https://oidc-stg.eickrono.store/realms/eickrono/protocol/openid-connect/token \
     -H 'Content-Type: application/x-www-form-urlencoded' \
     -d "client_id=${SERVICE_CLIENT_ID}" \
     -d "client_secret=${SERVICE_CLIENT_SECRET}" \
     -d 'grant_type=client_credentials' \
     -d 'scope=openid contas:ler identidade:ler'
   ```
   - Substitua `grant_type` e escopos conforme o fluxo que estiver exercitando.

6. **Use credenciais e usuários específicos de staging**
   - Crie usuários de teste próprios para `stg` (ex.: `teste.stg`).
   - Configure senhas e escopos respeitando as mesmas regras de produção (sem habilitar `Temporary = On`).

## 11. Adaptando para produção (`prd`)

1. **Acesso restrito**
   - O Keycloak de produção (realm `eickrono`) não fica exposto para uso local. Apenas administradores autorizados podem acessar via VPN corporativa e console oficial. Solicite acesso ao time de Segurança antes de qualquer alteração.

2. **Criação e ajustes de clientes**
   - Siga o mesmo checklist do ambiente `stg`, porém utilize `client_id` com o sufixo `-prd` (ex.: `app-flutter-prd`).
   - `Valid redirect URIs` e `Web origins` devem apontar apenas para domínios oficiais (`https://id.eickrono.com/*`, `https://oidc.eickrono.com/*`).
   - Preserve o mínimo de capabilities: evite habilitar `Direct access grants` em produção; use principalmente `Standard flow` (para apps interativos) e `Service accounts roles` (para integrações sem usuário).

3. **Segredos e guarda segura**
   - Gere os segredos em **Credentials** e armazene no cofre corporativo (ex.: HashiCorp Vault / AWS Secrets Manager).
   - Nunca comite segredos de produção em repositórios.

4. **Usuários e roles**
   - Usuários finais não são gerenciados manualmente em produção; utilize somente usuários de serviço estritamente necessários.
   - As roles (ex.: `contas:ler`, `identidade:ler`) devem estar alinhadas às políticas aprovadas pelo time jurídico/segurança.

5. **Requisições de token**
   - Os endpoints seguem o mesmo padrão, trocando o host e o realm:
     `https://oidc.eickrono.com/realms/eickrono/protocol/openid-connect/token`.
   - Todos os chamados devem ocorrer a partir de infra autorizada (BFF, backoffice, serviços internos). Evite rodar `curl` diretamente na máquina local sem VPN/aprovação.

6. **Auditoria e monitoração**
   - Registre cada cliente criado com justificativa e responsável. O monitoramento de produção dispara alertas se surgirem clientes novos sem ticket associado.
   - Se um segredo for vazado, revogue o cliente imediatamente e acione o processo de resposta a incidentes.

7. **Boas práticas finais**
   - Repita em produção apenas o que já foi validado em `stg`.
   - Mantenha documentação atualizada com os `client_id` ativos, responsáveis e escopos concedidos.

## 11. Dicas de validação

- Se o token não tiver o escopo esperado, as APIs vão retornar 403. Use um decodificador JWT (ex.: `jwt.io`) para conferir o conteúdo.
- A cada mudança nos escopos ou roles, gere um novo token; tokens antigos não recebem permissões retroativas.
- Caso receba erro `invalid_client`, confira se o cliente está com **Client authentication** ligado e se o segredo está correto.
