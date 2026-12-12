#!/usr/bin/env bash
set -euo pipefail

DIAS_VALIDOS=${DIAS_VALIDOS:-825}
SENHA_KEYSTORE=${MTLS_KEYSTORE_SENHA:-senhaBackchannelDev}
SENHA_TRUSTSTORE=${MTLS_TRUSTSTORE_SENHA:-senhaBackchannelDev}
export EICKRONO_TLS_KEYSTORE_PASSWORD="$SENHA_KEYSTORE"
export EICKRONO_TLS_TRUSTSTORE_PASSWORD="$SENHA_TRUSTSTORE"
IP_HTTPS_DEV=${HTTPS_DEV_IP:-}
ARQUIVO_CACERTS=${JAVA_CACERTS_FILE:-${JAVA_HOME:-}/lib/security/cacerts}
SENHA_CACERTS=${JAVA_CACERTS_PASSWORD:-changeit}
SERVICO=todos
SUBSTITUIR=false
NOVA_CA=false
CONFIRMAR_INVALIDACAO=false

DIR_CERTIFICADOS=$(cd "$(dirname "$0")" && pwd)
cd "$DIR_CERTIFICADOS"

uso() {
  cat <<'EOF'
Uso: ./gerar_certificados.sh [opções]

Opções:
  --servico NOME       todos, autenticacao, identidade, thimisu, keycloak,
                       cofre, radar, cofre-radar, provisionador, pagamento,
                       suporte-pagamentos ou pagamento-swagger-dev
  --substituir         substitui somente os certificados do serviço escolhido
  --nova-ca            cria outra CA e regenera todos os certificados
  --confirmar-invalidacao
                       confirmação obrigatória com --nova-ca
  --ajuda              mostra esta ajuda

Para incluir o endereço IPv4 usado por um aparelho na rede local, defina
HTTPS_DEV_IP antes de executar. O valor entra no SAN dos certificados de
servidor.
EOF
}

while (($# > 0)); do
  case "$1" in
    --servico)
      (($# >= 2)) || { uso >&2; exit 2; }
      SERVICO=$2
      shift 2
      ;;
    --substituir)
      SUBSTITUIR=true
      shift
      ;;
    --nova-ca)
      NOVA_CA=true
      shift
      ;;
    --confirmar-invalidacao)
      CONFIRMAR_INVALIDACAO=true
      shift
      ;;
    --ajuda|-h|--help)
      uso
      exit 0
      ;;
    *)
      printf 'Opção desconhecida: %s\n' "$1" >&2
      uso >&2
      exit 2
      ;;
  esac
done

case "$SERVICO" in
  todos|autenticacao|identidade|thimisu|keycloak|cofre|radar|cofre-radar|provisionador|pagamento|suporte-pagamentos|pagamento-swagger-dev) ;;
  *) printf 'Serviço desconhecido: %s\n' "$SERVICO" >&2; uso >&2; exit 2 ;;
esac

if [[ -n "$IP_HTTPS_DEV" ]]; then
  python3 - "$IP_HTTPS_DEV" <<'PY'
import ipaddress
import sys

try:
    ip = ipaddress.ip_address(sys.argv[1])
except ValueError:
    raise SystemExit("HTTPS_DEV_IP precisa ser um endereço IP válido.")
if ip.version != 4:
    raise SystemExit("HTTPS_DEV_IP precisa ser IPv4.")
PY
fi

if [[ "$NOVA_CA" == true && "$CONFIRMAR_INVALIDACAO" != true ]]; then
  printf 'A troca da CA invalida os certificados de dev existentes. Use --confirmar-invalidacao junto com --nova-ca.\n' >&2
  exit 2
fi

if [[ "$NOVA_CA" == true && "$SERVICO" != todos ]]; then
  printf '%s\n' '--nova-ca só pode ser usado com --servico todos.' >&2
  exit 2
fi

umask 077

ARQUIVOS_CERTIFICADOS=(
  eickrono-autenticacao.{key,csr,crt,p12}
  api-identidade-eickrono.{key,csr,crt,p12}
  thimisu-backend.{key,csr,crt,p12}
  pagamento-servidor.{key,csr,crt,p12}
  eickrono-keycloak.{key,csr,crt,p12}
  keycloak-servidor.{key,csr,crt}
  cofre-servidor.{key,csr,crt,p12}
  radar-servidor.{key,csr,crt,p12}
  cofre-radar-cliente.{key,csr,crt,p12}
  cofre-provisionador-cliente.{key,csr,crt}
  suporte-pagamentos.{key,csr,crt,p12}
  pagamento-swagger-dev.{key,csr,crt,p12}
  backchannel-ca.srl
)

if [[ "$NOVA_CA" == true ]]; then
  rm -f "${ARQUIVOS_CERTIFICADOS[@]}" backchannel-ca.key backchannel-ca.crt \
    backchannel-truststore.p12 cofre-clientes.p12 radar-clientes.p12 runtime-truststore.jks
fi

if [[ -e backchannel-ca.crt && ! -e backchannel-ca.key ]] || \
   [[ ! -e backchannel-ca.crt && -e backchannel-ca.key ]]; then
  printf 'A CA de dev está incompleta; restaure o par ou use --nova-ca --confirmar-invalidacao.\n' >&2
  exit 1
fi

if [[ ! -e backchannel-ca.crt ]]; then
  openssl req -x509 -newkey rsa:4096 \
    -keyout backchannel-ca.key -out backchannel-ca.crt \
    -days "$DIAS_VALIDOS" -nodes -sha256 \
    -subj "/CN=eickrono-backchannel-dev-ca/O=Eickrono/OU=Desenvolvimento"
  chmod 0600 backchannel-ca.key
  chmod 0644 backchannel-ca.crt
fi

sans_servidor() {
  local nomes="$1"
  if [[ -n "$IP_HTTPS_DEV" ]]; then
    printf '%s,IP:%s' "$nomes" "$IP_HTTPS_DEV"
  else
    printf '%s' "$nomes"
  fi
}

gerar_certificado() {
  local nome="$1" cn="$2" san="$3" uso="$4" formato="$5"
  local config arquivo_saida
  local arquivos_esperados=("${nome}.key" "${nome}.csr" "${nome}.crt")
  [[ "$formato" == p12 ]] && arquivos_esperados+=("${nome}.p12")

  arquivo_saida="${nome}.crt"
  local existente=false incompleto=false
  for arquivo_saida in "${arquivos_esperados[@]}"; do
    if [[ -e "$arquivo_saida" ]]; then
      existente=true
    else
      incompleto=true
    fi
  done
  if [[ "$existente" == true && "$SUBSTITUIR" != true && "$NOVA_CA" != true ]]; then
    if [[ "$incompleto" == true ]]; then
      printf 'Conjunto incompleto para %s; use --servico %s --substituir para regenerá-lo.\n' \
        "$nome" "$SERVICO" >&2
      return 1
    fi
    printf 'Preservado (já existe): %s\n' "$nome"
    return
  fi
  if [[ "$existente" == true ]]; then
    rm -f "${arquivos_esperados[@]}"
  fi

  config=$(mktemp)
  trap 'rm -f "$config"' RETURN
  cat > "$config" <<EOF
[req]
distinguished_name = dn
req_extensions = v3_req
prompt = no
[dn]
CN = ${cn}
O = Eickrono
OU = Desenvolvimento
[v3_req]
subjectAltName = ${san}
extendedKeyUsage = ${uso}
keyUsage = critical,digitalSignature,keyEncipherment
basicConstraints = critical,CA:FALSE
EOF

  openssl req -new -newkey rsa:3072 -nodes -sha256 \
    -keyout "${nome}.key" -out "${nome}.csr" -config "$config" >/dev/null 2>&1
  openssl x509 -req -in "${nome}.csr" -CA backchannel-ca.crt -CAkey backchannel-ca.key \
    -CAcreateserial -out "${nome}.crt" -days "$DIAS_VALIDOS" -sha256 \
    -extfile "$config" -extensions v3_req >/dev/null 2>&1
  if [[ "$formato" == p12 ]]; then
    openssl pkcs12 -export -inkey "${nome}.key" -in "${nome}.crt" \
      -certfile backchannel-ca.crt -out "${nome}.p12" \
      -passout env:EICKRONO_TLS_KEYSTORE_PASSWORD
    chmod 0600 "${nome}.p12"
  fi
  chmod 0600 "${nome}.key"
  chmod 0644 "${nome}.crt"
  rm -f "$config"
  trap - RETURN
  printf 'Gerado: %s\n' "$nome"
}

gerar_truststore() {
  local nome="$1" alias="$2" temporario
  if [[ -e "$nome" && "$SUBSTITUIR" != true && "$NOVA_CA" != true ]]; then
    printf 'Preservado (já existe): %s\n' "$nome"
    return
  fi
  temporario="${nome}.novo"
  rm -f "$temporario"
  keytool -importcert -noprompt -alias "$alias" -file backchannel-ca.crt \
    -keystore "$temporario" -storetype PKCS12 \
    -storepass:env EICKRONO_TLS_TRUSTSTORE_PASSWORD >/dev/null
  mv -f "$temporario" "$nome"
  chmod 0600 "$nome"
  printf 'Gerado: %s\n' "$nome"
}

gerar_runtime_truststore() {
  local temporario tipo_cacerts
  if [[ -e runtime-truststore.jks && "$NOVA_CA" != true ]]; then
    printf 'Preservado (já existe): runtime-truststore.jks\n'
    return
  fi
  if [[ ! -r "$ARQUIVO_CACERTS" ]]; then
    printf 'cacerts Java não encontrado; configure JAVA_HOME ou JAVA_CACERTS_FILE.\n' >&2
    return 1
  fi
  tipo_cacerts=$(LC_ALL=C keytool -list -keystore "$ARQUIVO_CACERTS" \
    -storepass "$SENHA_CACERTS" 2>/dev/null | sed -n 's/^Keystore type: //p' | head -n 1)
  if [[ "$tipo_cacerts" != JKS && "$tipo_cacerts" != PKCS12 ]]; then
    printf 'Não foi possível identificar o tipo do cacerts Java.\n' >&2
    return 1
  fi
  temporario=runtime-truststore.novo
  rm -f "$temporario"
  keytool -importkeystore -noprompt \
    -srckeystore "$ARQUIVO_CACERTS" -srcstoretype "$tipo_cacerts" \
    -srcstorepass "$SENHA_CACERTS" -destkeystore "$temporario" \
    -deststoretype JKS -deststorepass changeit >/dev/null 2>&1
  keytool -importcert -noprompt -alias eickrono-backchannel-dev-ca \
    -file backchannel-ca.crt -keystore "$temporario" -storetype JKS \
    -storepass changeit >/dev/null 2>&1
  mv -f "$temporario" runtime-truststore.jks
  chmod 0644 runtime-truststore.jks
  printf 'Gerado: runtime-truststore.jks (cacerts do JDK + CA de dev)\n'
}

gerar_autenticacao() {
  gerar_certificado eickrono-autenticacao eickrono-autenticacao \
    "$(sans_servidor 'DNS:eickrono-autenticacao,DNS:host.docker.internal,DNS:localhost,IP:127.0.0.1')" \
    serverAuth,clientAuth p12
}

gerar_identidade() {
  gerar_certificado api-identidade-eickrono api-identidade-eickrono \
    "$(sans_servidor 'DNS:api-identidade-eickrono,DNS:identidade-servidor,DNS:host.docker.internal,DNS:localhost,IP:127.0.0.1')" \
    serverAuth,clientAuth p12
}

gerar_thimisu() {
  gerar_certificado thimisu-backend thimisu-backend \
    "$(sans_servidor 'DNS:thimisu-backend,DNS:host.docker.internal,DNS:localhost,IP:127.0.0.1')" \
    serverAuth,clientAuth p12
}

gerar_pagamento() {
  gerar_certificado pagamento-servidor eickrono-pagamento \
    "$(sans_servidor 'DNS:eickrono-pagamento,DNS:pagamento-servidor,DNS:host.docker.internal,DNS:localhost,IP:127.0.0.1')" \
    serverAuth,clientAuth p12
}

gerar_suporte_pagamentos() {
  gerar_certificado suporte-pagamentos suporte-pagamentos \
    'DNS:suporte-pagamentos' clientAuth p12
}

gerar_pagamento_swagger_dev() {
  gerar_certificado pagamento-swagger-dev pagamento-swagger-dev \
    'DNS:pagamento-swagger-dev' clientAuth p12
}

gerar_keycloak_cliente() {
  gerar_certificado eickrono-keycloak eickrono-keycloak \
    'DNS:eickrono-keycloak,DNS:host.docker.internal,DNS:localhost,IP:127.0.0.1' \
    clientAuth p12
}

gerar_keycloak_servidor() {
  gerar_certificado keycloak-servidor eickrono-keycloak \
    "$(sans_servidor 'DNS:eickrono-keycloak,DNS:localhost,DNS:host.docker.internal,IP:127.0.0.1')" \
    serverAuth pem
}

gerar_cofre() {
  gerar_certificado cofre-servidor cofre \
    "$(sans_servidor 'DNS:cofre,DNS:eickrono-cofre,DNS:host.docker.internal,DNS:localhost,IP:127.0.0.1')" \
    serverAuth p12
  gerar_truststore cofre-clientes.p12 eickrono-backchannel-dev-ca
}

gerar_radar() {
  gerar_certificado radar-servidor radar \
    "$(sans_servidor 'DNS:radar,DNS:eickrono-radar,DNS:localhost,DNS:host.docker.internal,IP:127.0.0.1')" \
    serverAuth p12
  gerar_truststore radar-clientes.p12 eickrono-backchannel-dev-ca
}

gerar_cofre_radar_cliente() {
  gerar_certificado cofre-radar-cliente eickrono-cofre-servidor \
    'DNS:eickrono-cofre-servidor' clientAuth p12
}

gerar_provisionador() {
  gerar_certificado cofre-provisionador-cliente eickrono-cofre-provisionador \
    'DNS:eickrono-cofre-provisionador' clientAuth pem
}

gerar_servico() {
  case "$1" in
    todos)
      gerar_autenticacao
      gerar_identidade
      gerar_thimisu
      gerar_pagamento
      gerar_suporte_pagamentos
      gerar_pagamento_swagger_dev
      gerar_keycloak_cliente
      gerar_keycloak_servidor
      gerar_cofre
      gerar_radar
      gerar_cofre_radar_cliente
      gerar_provisionador
      gerar_truststore backchannel-truststore.p12 eickrono-backchannel-ca
      ;;
    autenticacao) gerar_autenticacao ;;
    identidade) gerar_identidade ;;
    thimisu) gerar_thimisu ;;
    pagamento) gerar_pagamento ;;
    suporte-pagamentos) gerar_suporte_pagamentos ;;
    pagamento-swagger-dev) gerar_pagamento_swagger_dev ;;
    keycloak) gerar_keycloak_cliente; gerar_keycloak_servidor ;;
    cofre) gerar_cofre ;;
    radar) gerar_radar ;;
    cofre-radar) gerar_keycloak_servidor; gerar_radar; gerar_cofre_radar_cliente ;;
    provisionador) gerar_provisionador ;;
  esac
}

if [[ "$SERVICO" == todos ]]; then
  gerar_servico todos
else
  gerar_servico "$SERVICO"
fi

gerar_runtime_truststore

printf 'Geração concluída para: %s (CA de desenvolvimento preservada).\n' "$SERVICO"
