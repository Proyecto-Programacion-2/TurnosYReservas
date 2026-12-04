#!/usr/bin/env bash
# Verificacion manual del adaptador real de ocupaciones contra la catedra.
# Uso:
#   chmod +x docs/manual-occupancies.sh
#   cd TurnosYReservas/turnosyreservas
#   ./docs/manual-occupancies.sh 15 2026-09-14 2026-09-14
#
# El script lee .env (gitignored) para tomar CATEDRA_API_BASE_URL y CATEDRA_JWT.
# No muestra el JWT.

set -euo pipefail

if [ "$#" -ne 3 ]; then
  echo "Uso: $0 <professionalId> <from:YYYY-MM-DD> <to:YYYY-MM-DD>" >&2
  exit 2
fi

PROFESSIONAL_ID="$1"
FROM="$2"
TO="$3"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ENV_FILE="$SCRIPT_DIR/../.env"

if [ ! -f "$ENV_FILE" ]; then
  echo "No se encontro $ENV_FILE" >&2
  exit 1
fi

# No hacemos `source .env`: es un archivo de propiedades de Spring, no un script
# bash. Algunos valores pendientes pueden contener `<placeholder>` y bash los
# interpretaria como redirecciones. Leemos solo las dos claves que necesita este
# script, sin exponer el JWT.
env_value() {
  local key="$1"
  awk -v key="$key" '
    BEGIN { found = 0; sq = sprintf("%c", 39) }
    {
      line = $0
      sub(/\r$/, "", line)
      if (line ~ /^[[:space:]]*#/ || line ~ /^[[:space:]]*$/) next
      if (line ~ "^[[:space:]]*(export[[:space:]]+)?" key "[[:space:]]*=") {
        value = substr(line, index(line, "=") + 1)
        gsub(/^[[:space:]]+|[[:space:]]+$/, "", value)
        if ((substr(value, 1, 1) == "\"" && substr(value, length(value), 1) == "\"") ||
            (substr(value, 1, 1) == sq    && substr(value, length(value), 1) == sq)) {
          value = substr(value, 2, length(value) - 2)
        }
        print value
        found = 1
        exit
      }
    }
    END { if (!found) exit 1 }
  ' "$ENV_FILE"
}

CATEDRA_API_BASE_URL="$(env_value CATEDRA_API_BASE_URL || true)"
CATEDRA_JWT="$(env_value CATEDRA_JWT || true)"

if [[ -z "$CATEDRA_API_BASE_URL" || "$CATEDRA_API_BASE_URL" == '<'*'>' ]]; then
  echo "CATEDRA_API_BASE_URL falta o sigue siendo placeholder en $ENV_FILE" >&2
  exit 1
fi
if [[ -z "$CATEDRA_JWT" || "$CATEDRA_JWT" == '<'*'>' ]]; then
  echo "CATEDRA_JWT falta o sigue siendo placeholder en $ENV_FILE" >&2
  exit 1
fi
case "$CATEDRA_API_BASE_URL" in
  http://*|https://*) ;;
  *)
    echo "CATEDRA_API_BASE_URL debe empezar con http:// o https://" >&2
    exit 1
    ;;
esac

BASE_URL="${CATEDRA_API_BASE_URL%/}"

echo "JWT cargado: si (no se muestra)"
echo "GET ${BASE_URL}/api/appointment-occupancies?professionalId=${PROFESSIONAL_ID}&from=${FROM}&to=${TO}"

curl --fail-with-body --silent --show-error \
  -H "Authorization: Bearer ${CATEDRA_JWT}" \
  -H "Accept: application/json" \
  "${BASE_URL}/api/appointment-occupancies?professionalId=${PROFESSIONAL_ID}&from=${FROM}&to=${TO}"
