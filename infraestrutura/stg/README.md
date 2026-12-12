# STG local

Este Compose executa os serviços com o perfil `stg` no host de desenvolvimento.
Ele é separado da implantação STG na AWS.

## Acesso local

Os listeners HTTPS são vinculados somente a `127.0.0.1`:

- Keycloak: `https://localhost:18080`
- API da Autenticação: `https://localhost:18081`
- API Contas, quando incluída: `https://localhost:18082`

Não há publicação no host das portas internas `mTLS` em `8443`. MailHog,
OpenTelemetry e serviços internos também não publicam portas neste Compose.

## Rede de serviços

Suba esta stack primeiro com `make up-stg`. O Compose cria a rede Docker privada
`eickrono-interno-stg`, usada pelo Thimisu para chamar Autenticação, Identidade
e Keycloak por DNS de serviço. O backchannel `mTLS` não passa pelo endereço do
host nem por uma porta publicada. A rede de saída da stack continua separada
para acesso ao PostgreSQL local e a serviços externos necessários.

## Certificados

O gerador existente em `certificados/gerar_certificados.sh` emite os certificados
da CA STG local, incluindo o certificado HTTPS do Keycloak e o truststore de
runtime. Ele mantém os valores de senha já configurados para STG. Os arquivos
privados ficam na pasta ignorada pelo Git e são montados como somente leitura.

O listener HTTP principal dos serviços Spring usa TLS sem exigir certificado de
cliente. O listener interno `mTLS` continua exigindo o certificado previsto pelo
backchannel. O truststore de runtime mantém as autoridades públicas do Java e
adiciona a CA local; o truststore do backchannel continua limitado à CA STG.

Para conferir o certificado HTTPS pelo navegador ou cliente local, instale e
confie em `certificados/backchannel-ca.crt`. A CA gerada localmente não é uma CA
pública e não é usada pela implantação AWS.
