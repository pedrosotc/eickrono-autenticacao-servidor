# Serviços Docker do ambiente de desenvolvimento

Este guia rápido explica, de forma acessível para quem está começando, os serviços extra que sobem quando executamos `docker compose up` em `infraestrutura/dev`. O foco está nos containers `eickrono-keycloak-dev` e `eickrono-otel-collector-dev`.

---

## eickrono-keycloak-dev

- **O que é:** uma instância do Keycloak (servidor de autorização) configurada com o realm `eickrono`. Ele cuida do login, emissão de tokens e regras de segurança.
- **Configuração:** fica no container `eickrono-keycloak` definido em `infraestrutura/dev/docker-compose.yml`. Usa a imagem `quay.io/keycloak/keycloak:26.8.0`.

### Quando usar

1. **Gerar tokens para testes** — acessar `https://localhost:8443/`, entrar no realm `eickrono` e criar/usar usuários para chamar as APIs via Swagger.
2. **Conferir configurações de clientes e escopos** — útil para validar se o app ou BFF está com as permissões corretas.
3. **Verificar logs de autenticação** — ajuda a entender quando um token é negado ou expira.

### Comandos úteis

- **Ver logs em tempo real:**
  ```bash
  cd infraestrutura/dev
  docker compose logs -f eickrono-keycloak
  ```

- **Entrar no shell do container:**
  ```bash
  docker exec -it eickrono-keycloak-dev /bin/bash
  ```
  (apenas se estiver rodando uma imagem que tenha `bash`; caso contrário, use `/bin/sh`).

- **Reiniciar o serviço sem derrubar o restante:**
  ```bash
  cd infraestrutura/dev
  docker compose restart eickrono-keycloak
  ```

### Como obter informações pelo Keycloak

- **Console administrativo:** `https://localhost:8443/`. Confie na CA local usando `infraestrutura/dev/certificados/backchannel-ca.crt` antes de abrir o endereço. Entre com `KEYCLOAK_ADMIN` / `KEYCLOAK_ADMIN_PASSWORD` definidos no `.env`.
- **Endpoints OpenID Connect:**  
  - Descoberta: `https://localhost:8443/realms/eickrono/.well-known/openid-configuration`
  - JWKs: `https://localhost:8443/realms/eickrono/protocol/openid-connect/certs`

---

## eickrono-otel-collector-dev

- **O que é:** um coletor do OpenTelemetry. Ele recebe métricas e traces das APIs e encaminha para ferramentas de observabilidade. Em dev, geralmente usamos apenas para garantir que os serviços estão exportando dados corretamente.
- **Configuração:** container `otel-collector` em `infraestrutura/dev/docker-compose.yml`, baseado na imagem `otel/opentelemetry-collector-contrib:0.100.0`.

### Quando usar

1. **Validar que as APIs estão emitindo métricas/traces** — mesmo sem Grafana/Prometheus locais, o coletor mostra nos logs se recebe algo.
2. **Testar integrações observabilidade** — quando precisamos checar headers OTLP, problemas de autenticação ou configurações SSL.

### Comandos úteis

- **Ver logs em tempo real:**
  ```bash
  cd infraestrutura/dev
  docker compose logs -f otel-collector
  ```

- **Verificar status do container:**
  ```bash
  docker ps | grep otel
  ```

- **Reiniciar o coletor:**
  ```bash
  cd infraestrutura/dev
  docker compose restart otel-collector
  ```

### Como conferir entradas

1. Realize uma requisição na API (ex.: `curl --cacert infraestrutura/dev/certificados/backchannel-ca.crt https://localhost:8081/actuator/health`).
2. Olhe os logs do coletor para ver se recebeu algum evento (`docker compose logs -f otel-collector`).
3. Se houver ajustes a fazer, edite o arquivo `infraestrutura/dev/otel-collector-config.yaml`.

---

## Portas e redes no dev

O Compose direto publica os listeners de desenvolvimento em `127.0.0.1`. O
script `preparar_dev_iphone_local.sh --subir-servicos` substitui esse endereço
pelo IP local do Mac para que o iPhone acesse os serviços. O acesso pelo IP da
rede fica limitado a essas APIs HTTPS e ao Keycloak, que o app precisa usar.

| Serviço | Acesso pelo host | Acesso interno entre containers |
|---|---|---|
| Keycloak | `KEYCLOAK_PORT` (HTTPS; loopback por padrão) | `eickrono-keycloak:8443` |
| Autenticação | `API_AUTENTICACAO_PORT` (HTTPS; loopback por padrão) | `eickrono-autenticacao:8443` para mTLS |
| Identidade/avatar | `API_IDENTIDADE_AVATAR_PUBLICA_PORT` (HTTPS; loopback por padrão) | `identidade-servidor:8443` para mTLS |
| Thimisu Backend | `THIMISU_API_PORT` (HTTPS; loopback por padrão) | `thimisu-backend:8443` para mTLS |
| PostgreSQL compartilhado | `127.0.0.1:5432` | alias `postgres:5432` na rede Docker privada |
| PostgreSQL do Radar | `127.0.0.1:5434` | somente na rede interna do Radar |
| MailHog e depuradores | loopback (`127.0.0.1`) | somente nas redes dos serviços |
| Cofre e Radar HTTP | sem porta publicada no host | somente nas redes Docker internas |

As APIs se conectam ao PostgreSQL e aos backchannels por redes Docker privadas;
as portas mTLS, de depuração e de MailHog não são publicadas para a rede. O
script de iPhone define o IP do Mac apenas para os listeners HTTPS usados pelo
aplicativo. Como o Docker publica em todas as interfaces quando o endereço do
host é omitido, mantenha o binding explícito em `127.0.0.1` ou em um IP local
específico conforme o uso. [Documentação do Docker sobre publicação de portas](https://docs.docker.com/engine/network/port-publishing)

## Passos práticos para um(a) júnior

1. Suba o ambiente: `cd infraestrutura/dev && docker compose up --build -d`.
2. Confirme que os containers necessários estão rodando: `docker compose ps`.
3. Abra o Keycloak em `https://localhost:8443/` e gere tokens para testar as APIs no Swagger.
4. Execute algumas rotas via Swagger ou `curl --cacert infraestrutura/dev/certificados/backchannel-ca.crt https://localhost:8081/actuator/health`.
5. Use `docker compose logs -f` nos containers para acompanhar a atividade:
   - `eickrono-keycloak` → autenticação / emissão de token.
   - `otel-collector` → métricas/traces enviados pelas APIs.

Seguindo esses passos, você ganha confiança no que cada serviço faz e sabe onde olhar quando precisar investigar problemas de autenticação ou observabilidade no ambiente local.
