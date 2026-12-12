#!/usr/bin/env bash
set -euo pipefail

DIR_CERTIFICADOS=$(cd "$(dirname "$0")" && pwd)
exec "$DIR_CERTIFICADOS/gerar_certificados.sh" --servico provisionador "$@"
