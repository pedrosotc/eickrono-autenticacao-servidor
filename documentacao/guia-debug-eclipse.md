# Guia de depuração com Eclipse

Este guia mostra como preparar o ambiente Docker de desenvolvimento e configurar o Eclipse para depurar os projetos Java do ecossistema **Eickrono Autenticação**. HML e STG não são ambientes de depuração.

## Nota de nomenclatura operacional

Neste guia, nomes como `eickrono-autenticacao` e `api-contas-eickrono`
aparecem porque ainda são os **nomes operacionais atuais** de serviços,
containers e artefatos do `docker compose`.

Esses nomes:

- descrevem o runtime atual;
- não substituem os nomes físicos dos módulos Maven/IDE, que agora são
  `modulo-eickrono-autenticacao` e `modulo-eickrono-keycloak`;
- não definem a arquitetura final aprovada;
- não mudam a decisão de que `autenticacao` deve convergir para projeto simples
  e borda pública final do app.

## 1. Pré-requisitos locais

1. JDK Temurin 21 e Maven 3.9+ (`mvn -version` deve funcionar).
2. Docker Desktop ou Docker Engine + Docker Compose Plugin (`docker compose version`).
3. Eclipse IDE for Enterprise Java Developers 2023‑12 ou superior (com suporte a Maven e Remote Java Application).

> Dica: importe `eickrono-autenticacao-servidor` como projeto Maven principal.
> Dentro dele, o Eclipse deve enxergar os módulos
> `modulo-eickrono-autenticacao` e `modulo-eickrono-keycloak`. Importe
> `eickrono-identidade-servidor` e `eickrono-contas-servidor` apenas se você
> também precisar depurar esses serviços externos.

## 2. Build dos módulos antes de subir os containers

Os Dockerfiles das APIs esperam que os artefatos `.jar` já tenham sido construídos. Rode uma vez (após cada mudança de código) o comando abaixo na raiz do repositório:

```bash
cd /Users/thiago/Desenvolvedor/flutter/eickrono-autenticacao-servidor
mvn -pl modulos/modulo-eickrono-autenticacao -am clean package -DskipTests
```

Os artefatos serão gerados em `target/`, prontos para serem copiados ou montados pelas imagens Docker.

> Se houver atualização de dependências Java (por exemplo, mudança de versão do JDK ou adição de bibliotecas nativas), repita o `clean package` para garantir que os JARs reflitam a nova configuração e atualize os Dockerfiles conforme descrito na seção 8.

## 3. Ambiente Docker de desenvolvimento

1. Vá para a pasta `infraestrutura/dev`.
2. Revise o arquivo `.env` e ajuste portas ou segredos, se necessario.
3. Suba os serviços de desenvolvimento:
   ```bash
   docker compose up --build -d
   ```
4. Aguarde até que `eickrono-keycloak` (Keycloak) e as APIs indiquem `healthy` em `docker compose ps`. Logs podem ser acompanhados via `docker compose logs -f eickrono-autenticacao`.
5. Parar o ambiente sem apagar os dados locais: `docker compose down`. Use `docker compose down -v` somente se quiser apagar explicitamente os volumes.

### Portas do ambiente de desenvolvimento

O Compose direto publica serviços em `127.0.0.1`. Para testar no iPhone físico,
use o script `../eickrono-thimisu/eickrono-thimisu-app/scripts/preparar_dev_iphone_local.sh`
com `--subir-servicos`; ele vincula somente os listeners HTTPS necessários ao
IP local escolhido.

- Keycloak: HTTPS em `8443`.
- API pública de Autenticação: HTTPS em `8081`.
- Identidade/avatar público: HTTPS em `8084`.
- Thimisu Backend: HTTPS em `8083`.
- PostgreSQL compartilhado: `127.0.0.1:5432`.
- API Contas opcional: `127.0.0.1:18082`.
- Depuração remota somente em dev: Auth `127.0.0.1:15005`, Contas
  `127.0.0.1:5006` e Thimisu `127.0.0.1:5007`.
- Os listeners mTLS ficam na porta interna `8443` dos containers e não são
  publicados no host. MailHog também fica restrito a `127.0.0.1`.

O script de iPhone define temporariamente o IP de binding HTTPS para permitir o
acesso do aparelho. Não altere os bindings dos depuradores, banco ou backchannel
para `0.0.0.0`.

## 4. HML e STG

### HML e STG

Os Compose de HML e STG ainda usam HTTP em partes do fluxo e publicam portas de
serviço no host. Swagger, OpenAPI, JDWP e MailHog estão desabilitados/removidos,
mas isso não torna seguro publicar os listeners de aplicação em redes não
confiáveis. Antes de executar esses Compose ou expor esses ambientes, conclua
HTTPS, binding/ingress restrito e revisão das portas de aplicação.

## 5. Configurando a depuração remota no Eclipse

### Checklist antes de anexar o depurador

1. Construa os artefatos atualizados nos repositórios standalone. O Dockerfile/compose usa os JARs em `target`, então eles precisam estar frescos.
2. Use o depurador remoto somente no ambiente `dev`, que mantém o JDWP ligado em loopback:
   ```bash
   cd infraestrutura/dev
   docker compose up --build -d eickrono-autenticacao
   ```
   Sempre que mudar variáveis ou precisar reiniciar o JDWP, use `docker compose restart <serviço>`. HML e STG não iniciam o agente.
3. Confirme que a porta está ouvindo apenas no host local:
   ```bash
   nc -vz 127.0.0.1 15005 # API pública de autenticação
   nc -vz 127.0.0.1 5006  # Contas, se o serviço estiver incluído
   nc -vz 127.0.0.1 5007  # Thimisu Backend
   ```
   Se quiser ver o parâmetro na JVM, rode `docker exec eickrono-api-autenticacao-dev ps -o pid,args | grep jdwp`.

### Criando a configuração no Eclipse

1. Certifique-se de que o Docker Compose de `dev` está rodando. HML e STG não habilitam depuração remota.
2. No Eclipse, abra `Run > Debug Configurations...`.
3. Em `Remote Java Application`, clique em `New`.
4. Preencha:
   - **Name:** escolha algo como `API Autenticação (Docker)` ou `API Contas (Docker)`.
   - **Project:** selecione `modulo-eickrono-autenticacao` ou `eickrono-contas-servidor`.
   - **Connection Type:** `Standard (Socket Attach)`.
   - **Host:** `localhost`.
   - **Port:** `15005` para Autenticação em dev, `5006` para Contas ou `5007` para Thimisu.
5. Salve e clique em `Debug`. O status “Connected to VM” aparecerá na aba **Debug**.
6. Adicione breakpoints nos arquivos Java desejados. A próxima chamada HTTP que atingir o código pausará a execução.

### Depurando múltiplos módulos

- Crie duas configurações diferentes (Autenticação e Contas, se Contas estiver ativo) e mantenha ambas salvas.
- Você pode conectar a mais de um módulo simultaneamente; o Eclipse abrirá cada sessão na árvore de debug.
- Para atualizar o código durante a sessão, recompile o módulo (`mvn package`) e reinicie apenas o serviço afetado (`docker compose restart eickrono-autenticacao`).

### Dicas de diagnóstico

- **Failed to attach / handshake timeout:** significa que a JVM não respondeu ao protocolo JDWP. Reinicie o serviço (`docker compose restart eickrono-autenticacao`), confirme que o `JAVA_OPTS` do Compose de dev contém `-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005` e teste `nc -vz 127.0.0.1 15005`. JDWP não é habilitado em HML/STG.
- **Sessão travada por anexos anteriores:** verifique se já existe conexão ativa usando `docker exec eickrono-api-autenticacao-dev lsof -i :5005`. Se houver, reinicie o container.
- **Conexão recusada:** confirme se o container está up (`docker compose ps`) e se a porta publicada está livre no host antes de subir o serviço.
- **Breakpoint ignorado:** verifique se o código foi compilado após sua alteração e se o módulo selecionado na configuração de debug corresponde ao serviço (Ex.: não usar o projeto de contas para depurar a API pública de autenticação).
- **Depuração no início da aplicação:** somente em dev, altere `suspend=n` para `suspend=y` em `infraestrutura/dev/docker-compose.yml`, na linha `JAVA_OPTS`, antes de subir o container.

### Verificações rápidas quando o attach insiste em falhar

1. **Confirme se o agente está ouvindo:** `docker logs eickrono-api-autenticacao-dev | grep -m1 'Listening for transport'`. A saída deve conter `Listening for transport dt_socket at address: 5005`. Se não aparecer, o container foi iniciado sem `JAVA_OPTS` — refaça o `docker compose up --build -d`.
2. **Inspecione o comando efetivo:** `docker exec eickrono-api-autenticacao-dev cat /proc/1/cmdline | tr '\0' ' '`. Busque por `-agentlib:jdwp=...`. Ausência desse trecho significa que as variáveis não chegaram ao processo (verifique `.env` e compose).
3. **Teste o handshake JDWP diretamente (rode o comando abaixo em um terminal local):**  
   ```shell
   printf 'JDWP-Handshake' | nc -w 5 localhost 15005
   ```
   Resultado esperado: o texto `JDWP-Handshake` deve reaparecer no terminal.  
   - Se o comando retornar `Connection refused`, o agente ainda não está ouvindo (espere o container terminar de subir ou reinicie o serviço).  
   - Se não houver saída alguma e o terminal encerrar imediatamente, houve reset de conexão; reinicie o serviço para limpar sessões anteriores e tente novamente.  
4. **Cheque conexões pendentes:** `lsof -nP -iTCP:15005` ou `docker exec eickrono-autenticacao-dev lsof -i :5005`. Se aparecer `ESTABLISHED`, encerre o processo listado ou reinicie o container para liberar a porta.

## 6. Swagger de desenvolvimento

| Ambiente | Serviço | URL Swagger UI | Usuário | Senha |
|----------|---------|----------------|---------|-------|
| Dev      | API Autenticação | `https://localhost:8081/swagger-ui/index.html` | — | — |
| Dev      | API Contas       | `http://localhost:18082/swagger-ui/index.html` | — | — |
| HML/STG  | API Autenticação | desabilitado | — | — |
| HML/STG  | APIs de Identidade, Contas e Thimisu | desabilitado | — | — |

Observações:

- Os endpoints OpenAPI JSON estão disponíveis em `/v3/api-docs` somente em dev. Swagger e OpenAPI ficam desabilitados em HML/STG e produção.
- HML/STG ainda mantêm listeners HTTP no Compose. Não os exponha diretamente à Internet; antes de voltar a usar esses ambientes, conclua HTTPS e o ingresso restrito.
- Abrir a interface Swagger em dev não libera as operações protegidas: elas continuam exigindo um JWT válido. Para login humano, use o fluxo de login já integrado ao app. Para chamadas de serviço, use um cliente de backend e o fluxo `client_credentials` descritos em [guia-gerar-jwt.md](guia-gerar-jwt.md). Não coloque senha de usuário em comandos, histórico do shell ou scripts.
- Para facilitar testes locais, adicione tokens recentes na aba `Authorize`. Se mudar o token durante a sessão, clique em “Logout” no modal antes de colar o novo valor.

### Sequência rápida após mudanças no código

Para evitar erros de “módulo não encontrado” ou diretório incorreto, execute os comandos sempre a partir da raiz do repositório:

```bash
cd /Users/thiago/Desenvolvedor/flutter/eickrono-autenticacao-servidor/modulos/modulo-eickrono-autenticacao && mvn clean package
cd /Users/thiago/Desenvolvedor/flutter/eickrono-autenticacao-servidor/infraestrutura/dev
docker compose build eickrono-autenticacao
docker compose up -d eickrono-autenticacao
```

> Ajuste o caminho se o repositório estiver clonado em outra pasta.

### Como obter um JWT para testes

Leia [guia-gerar-jwt.md](guia-gerar-jwt.md) para entender clientes, escopos e
tokens de serviço. O login humano atual ainda depende de um fluxo legado com
senha; a migração para Authorization Code com PKCE está registrada como
pendência crítica em [TODO.md](TODO.md). Não copie esse fluxo para scripts ou
clientes novos.

1. Para login humano, autentique-se pelo app e use o access token devolvido
   pelo fluxo existente.
2. Para chamadas servidor-servidor, use um cliente confidencial exclusivo do
   serviço, com `client_credentials`, audiência e escopos mínimos. Nunca use
   um cliente público do Flutter como cliente de serviço.
3. No Swagger de dev, abra “Authorize” e informe `Bearer <token>`. Não use
   Swagger, ROPC ou depuração remota em HML/STG ou produção.

## 7. Fluxo resumido para o dia a dia

1. Empacote `modulo-eickrono-autenticacao` com `mvn -pl modulos/modulo-eickrono-autenticacao -am package -DskipTests`
2. `cd /Users/thiago/Desenvolvedor/flutter/eickrono-autenticacao-servidor/infraestrutura/dev` e `docker compose up --build -d`
3. Criar/abrir a configuração de depuração remota no Eclipse e conectar.
4. Usar o Swagger de dev para exercitar as rotas e validar os breakpoints.
5. Finalizado o debug, feche a sessão no Eclipse. Para parar o ambiente sem apagar dados, use `docker compose down`; `down -v` apaga volumes locais.

Seguindo estes passos, você terá o ambiente completo pronto para depurar, validar integrações e testar endpoints, sem depender de configurações externas.

## 8. Atualizando Java ou configurações Docker

### Alteração de versão do Java

1. Ajuste a versão no `pom.xml` raíz (propriedade `java.version`) e nos módulos se houver override.
2. Atualize os Dockerfiles que usam uma imagem base Temurin:
   - Em `./modulos/modulo-eickrono-autenticacao/Dockerfile` e `../eickrono-contas-servidor/Dockerfile` (se contas estiver em uso), substitua `eclipse-temurin:21-jre-alpine` pela tag correspondente (ex.: `22-jre-alpine`).
   - Se o Keycloak exigir uma versão específica, valide nas notas oficiais antes de alterar o Docker Compose.
3. Refaça o build local:
   ```bash
   cd /Users/thiago/Desenvolvedor/flutter/eickrono-autenticacao-servidor/modulos/modulo-eickrono-autenticacao && mvn clean package
   ```
4. Recrie as imagens Docker com cache limpo (dentro da pasta `infraestrutura/<ambiente>`):
   ```bash
   docker compose build --no-cache eickrono-autenticacao
   docker compose up -d eickrono-autenticacao
   ```
   > Execute cada linha separadamente (ou encadeie com `&&`); combinar tudo em uma única linha com texto intermediário causa erros nos parâmetros.

### Alteração em configurações do Docker

- **Variáveis `.env`**: após editar valores, execute `docker compose down` e depois `docker compose up -d` para aplicar.
- **Dockerfile**: qualquer modificação exige novo build (`docker compose build`) antes do `up`.
- **Compose override**: se criar arquivos `docker-compose.override.yml`, mantenha as portas de depuração consistentes e documente as alterações para não confundir o time.

## 9. Recarregando containers pelo terminal

Use estes comandos para renovar o ambiente sem depender da GUI do Docker Desktop:

```bash
# (executar dentro de infraestrutura/dev ou infraestrutura/stg)

# Atualiza os JARs
cd /Users/thiago/Desenvolvedor/flutter/eickrono-autenticacao-servidor/modulos/modulo-eickrono-autenticacao && mvn package -DskipTests

# Reconstrói as imagens (após mudanças no Dockerfile ou em dependências)
docker compose build eickrono-autenticacao

# Reinicia a API pública de autenticação, mantendo banco e Keycloak
docker compose up -d eickrono-autenticacao

# Força reinício rápido de um container específico
docker compose restart eickrono-autenticacao
```
> Importante: rode os comandos um por vez; não inclua a palavra “e” no terminal (ex.: `docker compose build ... && docker compose up -d ...`).

Em casos de comportamento estranho, reinicie sem apagar os dados: `docker compose down` seguido de `docker compose up --build -d`. Use `docker compose down -v` somente quando quiser apagar explicitamente os volumes e os dados locais do banco.

## 10. Testes recomendados

Após qualquer alteração relevante:

1. **Testes automatizados Maven**  
   - `mvn verify` para garantir que unitários, integrações, Checkstyle e SpotBugs continuam passando.
2. **Health checks**  
  - `curl --cacert infraestrutura/dev/certificados/backchannel-ca.crt https://127.0.0.1:8081/actuator/health` (dev). HML/STG não devem ser avaliados por HTTP fora de rede privada.
  - Se `api-contas-eickrono` estiver ativo, repita para `8082` / `18082`.
3. **Fluxos via Swagger**  
   - Acesse as URLs de dev da seção 6, informe um JWT em “Authorize” e execute endpoints permitidos para validar a integração.
4. **Logs**  
  - Use `docker compose logs -f eickrono-autenticacao` para confirmar que o aplicativo carregou sem erros e que o agente JDWP iniciou (procure “Listening for transport dt_socket”).
5. **Depuração**  
   - Anexe o Eclipse e valide que um breakpoint simples (ex.: método `controller`) é atingido ao chamar o endpoint correspondente.

Esses passos asseguram que as mudanças foram propagadas corretamente para os containers e que o ambiente continua consistente para outros membros da equipe.
