# Certificados TLS/HTTPS de desenvolvimento

Este guia explica a geração e o uso dos certificados de desenvolvimento do
ecossistema Eickrono. Eles são certificados **TLS**, usados para HTTPS e
`mTLS`; não são chaves de SSH. SSH é o protocolo usado, por exemplo, para abrir
uma sessão remota no servidor.

## O que o gerador faz

O gerador canônico é
[`infraestrutura/dev/certificados/gerar_certificados.sh`](../infraestrutura/dev/certificados/gerar_certificados.sh).
Ele cria uma autoridade certificadora (CA) local e emite certificados de
servidor e cliente assinados por ela. A CA permite que os serviços verifiquem
que os certificados vieram do mesmo ambiente de desenvolvimento.

O script prepara certificados e truststores. **Isso, por si só, não ativa
HTTPS no serviço**: a aplicação ainda precisa habilitar TLS, apontar para o
keystore e expor a porta HTTPS. Os endereços usados pelos clientes também
precisam começar com `https://` e corresponder aos nomes/IPs no certificado.

## Arquivos gerados

Os arquivos ficam em `infraestrutura/dev/certificados/`. O `.gitignore` da
pasta ignora chaves, certificados e arquivos PKCS12.

| Arquivo | Para que serve |
|---|---|
| `backchannel-ca.key` | Chave privada da CA. Assina certificados. É o arquivo mais sensível; não deve ser enviado aos serviços consumidores nem commitado. |
| `backchannel-ca.crt` | Certificado público da CA. É distribuído aos truststores para validar certificados emitidos por ela. |
| `backchannel-ca.srl` | Contador local de números de série usados pelo OpenSSL ao assinar certificados. |
| `*.csr` | Solicitação de assinatura criada durante a emissão. Após a assinatura, não é usada pelo runtime. |
| `*.key` | Chave privada individual do serviço. Deve permanecer protegida e fora do Git. |
| `*.crt` | Certificado público individual, com nome, finalidade e SANs. O certificado sozinho não contém a chave privada. |
| `*.p12` | Keystore PKCS12 com certificado e chave privada; normalmente inclui a CA para formar a cadeia TLS. A senha vem de `MTLS_KEYSTORE_SENHA`. |
| `backchannel-truststore.p12` | Truststore Java com a CA usada pelos clientes Java para validar serviços internos. |
| `runtime-truststore.jks` | Truststore Java de runtime com as CAs públicas do JDK e a CA privada de dev. |
| `cofre-clientes.p12` | Truststore apresentado pelo Cofre para validar certificados de clientes mTLS emitidos pela CA de dev. |
| `radar-clientes.p12` | Truststore apresentado pelo Radar para validar certificados de clientes mTLS emitidos pela CA de dev. |

### Certificados por serviço

- `eickrono-autenticacao.p12`: certificado de servidor e cliente da API de
  autenticação.
- `api-identidade-eickrono.p12`: certificado de servidor e cliente da API de
  identidade.
- `thimisu-backend.p12`: certificado de servidor e cliente do backend Thimisu.
- `pagamento-servidor.p12`: certificado de servidor usado pelo listener HTTPS
  do projeto Pagamentos em dev; `application-dev.yml` aponta para este arquivo.
- `eickrono-keycloak.p12`: certificado cliente usado pela integração do
  Keycloak com a autenticação.
- `keycloak-servidor.crt` e `keycloak-servidor.key`: certificado e chave PEM
  usados pelo listener HTTPS do Keycloak.
- `cofre-servidor.p12`: certificado apresentado pelo servidor Cofre.
- `radar-servidor.p12`: certificado apresentado pelo servidor Radar.
- `cofre-radar-cliente.p12`: certificado cliente apresentado pelo Cofre ao
  Radar. A impressão digital desse certificado também precisa estar em
  `RADAR_COFRE_CERT_SHA256` no `.env` do Radar.
- `cofre-provisionador-cliente.crt` e
  `cofre-provisionador-cliente.key`: identidade mTLS do cliente provisionador
  usado no bootstrap local.
- `suporte-pagamentos.crt`, `suporte-pagamentos.key` e
  `suporte-pagamentos.p12`: certificado de cliente `clientAuth` para o futuro
  consumidor operacional que consultará falhas terminais Stripe. A chave
  privada é exclusiva de dev e deve permanecer fora do Git; não há serviço de
  suporte consumidor neste workspace.

Os certificados de servidor incluem `serverAuth`; os certificados que também
participam de chamadas mTLS incluem `clientAuth`. O certificado cliente do
Keycloak, do provisionador e de `suporte-pagamentos` têm finalidade `clientAuth`.

## Como a emissão acontece

O gerador executa estas etapas:

1. Aplica permissões restritas aos arquivos novos (`umask 077`) e valida o IP
   opcional informado em `HTTPS_DEV_IP`.
2. Se a CA ainda não existe, cria `backchannel-ca.key` e
   `backchannel-ca.crt`. Se a CA já existe, reutiliza os arquivos atuais.
3. Para cada serviço selecionado, cria uma chave privada RSA de 3072 bits e um
   CSR. O CSR contém o nome do serviço e as finalidades TLS (`serverAuth` e/ou
   `clientAuth`). Para certificados de servidor, inclui nomes DNS locais e,
   quando informado, o IP do aparelho no SAN.
4. Assina o CSR com a CA local. Assim, serviços que confiam em
   `backchannel-ca.crt` podem validar o certificado emitido.
5. Para os serviços Java, empacota chave, certificado e CA em `.p12`. A senha
   é lida de `MTLS_KEYSTORE_SENHA`.
6. Cria truststores PKCS12 com `keytool`, importando a CA pública. A senha é
   lida de `MTLS_TRUSTSTORE_SENHA`.
7. Gera `runtime-truststore.jks` com as CAs do `cacerts` Java instalado e a CA
   de desenvolvimento. Ele é usado para a validação TLS HTTPS padrão dos
   processos Java nos contêineres. O script procura `JAVA_HOME/lib/security/cacerts`
   e aceita `JAVA_CACERTS_FILE` e `JAVA_CACERTS_PASSWORD` quando o JDK usa outro
   caminho ou senha.
8. Aplica permissões de leitura restritas às chaves privadas e aos keystores;
   os certificados públicos ficam legíveis pelos containers.

Um truststore com a CA confirma a origem do certificado, mas não concede acesso
à API por si só. A autorização do serviço continua sendo aplicada por JWT,
escopos, identidade do certificado ou impressão digital, conforme o endpoint.

## Primeira geração

Pré-requisitos: Bash, OpenSSL, Java e `keytool`. Execute a geração na pasta do
Autenticação:

```bash
cd infraestrutura/dev/certificados
set -a
source <(sed -n '/^MTLS_KEYSTORE_SENHA=/p; /^MTLS_TRUSTSTORE_SENHA=/p' ../.env)
set +a
./gerar_certificados.sh
```

O comando sem opções cria a CA se ela ainda não existir e gera os certificados
ausentes. Ele preserva os arquivos já existentes. As senhas são lidas do `.env`
local e não precisam ser copiadas para a linha de comando.

## Incluir o IP usado pelo celular

Se o app acessa o ambiente local pelo IP `192.168.0.49`, esse IP precisa estar
no SAN (Subject Alternative Name) do certificado. Para substituir os
certificados de desenvolvimento e incluir esse IP sem trocar a CA:

```bash
HTTPS_DEV_IP=192.168.0.49 ./gerar_certificados.sh --servico todos --substituir
```

O gerador verifica que o valor é um IPv4. A CA atual permanece a mesma, então
os truststores que já confiam nela continuam válidos. Um aparelho físico também
precisa confiar nessa CA de desenvolvimento para aceitar o HTTPS; não desative
a validação TLS do app para contornar esse requisito.

## Gerar ou renovar apenas um serviço

Use `--servico` para limitar a emissão. Sem `--substituir`, arquivos existentes
são preservados e apenas os que faltam são criados. Com `--substituir`, são
renovados os certificados do serviço sob a CA atual.

```bash
./gerar_certificados.sh --servico autenticacao --substituir
./gerar_certificados.sh --servico identidade --substituir
./gerar_certificados.sh --servico thimisu --substituir
./gerar_certificados.sh --servico pagamento --substituir
./gerar_certificados.sh --servico keycloak --substituir
./gerar_certificados.sh --servico cofre --substituir
./gerar_certificados.sh --servico radar --substituir
./gerar_certificados.sh --servico cofre-radar --substituir
./gerar_certificados.sh --servico provisionador --substituir
./gerar_certificados.sh --servico suporte-pagamentos --substituir
```

O grupo `cofre-radar` renova o certificado HTTPS do Keycloak, o certificado de
servidor do Radar, o truststore do Radar e o certificado cliente usado pelo
Cofre para chamar o Radar. Depois de renovar esse grupo, atualize a impressão
digital no `.env` do Radar com o resultado deste comando:

```bash
openssl x509 -in cofre-radar-cliente.crt -noout -fingerprint -sha256 \
  | sed 's/.*=//' | tr -d ':' | tr '[:upper:]' '[:lower:]'
```

Copie o resultado para `RADAR_COFRE_CERT_SHA256` em
`eickrono-radar/infraestrutura/dev/.env`. A impressão deve corresponder ao
certificado cliente recém-emitido.

Os atalhos `gerar_certificado_cofre.sh`,
`gerar_certificados_cofre_radar_dev.sh` e
`gerar_certificado_cofre_provisionador_dev.sh` continuam disponíveis por
compatibilidade. Eles encaminham ao gerador canônico e não mantêm uma segunda
implementação de OpenSSL.

## Trocar a CA

Troque a CA somente quando for necessário substituir a autoridade local. O
comando exige uma confirmação explícita:

```bash
./gerar_certificados.sh --nova-ca --confirmar-invalidacao
```

Isso remove e reemite todos os certificados sob uma nova CA. Os truststores e
todos os consumidores precisam ser atualizados; a troca pode interromper as
conexões mTLS até os serviços serem recriados. **Não use esse comando para uma
renovação comum de certificado.**

## Conferir os arquivos

Confira se os certificados foram assinados pela CA local:

```bash
openssl verify -CAfile backchannel-ca.crt \
  keycloak-servidor.crt cofre-servidor.crt radar-servidor.crt \
  cofre-radar-cliente.crt
```

Confira o IP e os nomes cobertos pelo certificado:

```bash
openssl x509 -in keycloak-servidor.crt -noout -ext subjectAltName
```

Confira o uso permitido do certificado:

```bash
openssl x509 -in radar-servidor.crt -noout -ext extendedKeyUsage
openssl x509 -in cofre-radar-cliente.crt -noout -ext extendedKeyUsage
```

## Recarregar os serviços

Um processo Java ou Keycloak já iniciado mantém o keystore carregado em
memória. Após substituir certificados, recrie os serviços que usam os arquivos
alterados com o `docker compose` documentado em cada projeto. Não é necessário
remover volumes nem recriar bancos de dados.

## Relação com HTTPS

Os certificados são uma parte do TLS. Para uma API realmente responder por
HTTPS, o serviço deve habilitar seu listener TLS, receber o certificado e a
chave/keystore corretos, e publicar a porta correspondente. Em seguida, os
clientes devem usar o endereço HTTPS e confiar na CA. A mera existência de um
arquivo `.p12` não muda um endpoint HTTP para HTTPS.

Nos contêineres Java de desenvolvimento, monte a pasta de certificados como
somente leitura e configure a JVM com
`-Djavax.net.ssl.trustStore=/certificados/runtime-truststore.jks` e
`-Djavax.net.ssl.trustStoreType=JKS`. O truststore combinado mantém as CAs
públicas necessárias para provedores externos e acrescenta a CA privada de
desenvolvimento. Não configure `backchannel-truststore.p12` como truststore
global da JVM: ele contém apenas a CA privada e faria chamadas HTTPS públicas
falharem.

Em aparelhos físicos, instale `backchannel-ca.crt` no sistema operacional e
marque a CA como confiável. O app não deve ignorar a validação de certificados.
No iOS, a instalação e a opção de confiança total são feitas nos Ajustes do
aparelho; no Android de depuração, o manifesto de debug pode confiar nas CAs do
usuário sem afetar builds de produção.

Em Spring Boot, a configuração do listener principal usa propriedades como
`server.ssl.enabled`, `server.ssl.key-store`, `server.ssl.key-store-type` e
`server.ssl.key-store-password`. No Keycloak, o listener HTTPS recebe os
caminhos de `keycloak-servidor.crt` e `keycloak-servidor.key` pela configuração
`KC_HTTPS_CERTIFICATE_FILE` e `KC_HTTPS_CERTIFICATE_KEY_FILE`. Cada projeto
precisa apontar para seu próprio certificado e publicar o endpoint HTTPS; a
configuração mTLS de backchannel não substitui automaticamente o listener
HTTPS público da API.

### Endereços HTTPS locais

No perfil de desenvolvimento atual, os endereços publicados são:

| Serviço | Endereço de desenvolvimento | Observação |
|---|---|---|
| Keycloak | `https://192.168.0.49:8443` | Emissor OIDC do ambiente dev. |
| Autenticação | `https://192.168.0.49:8081` | Listener principal HTTPS; o backchannel mTLS usa `eickrono-autenticacao:8443` somente na rede Docker privada. |
| Identidade e avatares | `https://192.168.0.49:8084` | Listener principal publicado; o serviço também atende internamente pelo backchannel mTLS na porta `8443` do contêiner. |
| Backend Thimisu | `https://192.168.0.49:8083` | Listener HTTPS do app; o backchannel mTLS usa `thimisu-backend:8443` somente na rede Docker privada. |
| Pagamentos | `https://192.168.0.49:8085` | Perfil local `dev`; o projeto ainda não possui Compose de dev. |
| Radar | `https://radar:8443` | HTTPS e mTLS na rede Docker interna. |
| Cofre | `https://cofre:8092` | HTTPS e mTLS na rede Docker interna. |

O IP `192.168.0.49` precisa continuar pertencendo ao host e constar nos SANs dos
certificados. O script `preparar_dev_iphone_local.sh --subir-servicos` vincula
as portas usadas pelo iPhone ao IP local detectado; o Compose usado diretamente
fica vinculado a `127.0.0.1`. Se o IP mudar, execute o gerador para renovar os
certificados de servidor que atendem clientes pelo host e atualize os endereços
de dev. Não troque a CA para uma mudança de IP. Os backchannels mTLS não têm
portas publicadas no host.
