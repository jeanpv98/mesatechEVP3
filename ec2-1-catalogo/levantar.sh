#!/usr/bin/env bash
# Valida el archivo .env y levanta (o reconstruye) los contenedores de esta EC2.
# Uso:  bash levantar.sh
set -euo pipefail
cd "$(dirname "$0")"

if [ ! -f .env ]; then
  echo "No existe .env. Ejecute:  cp .env.example .env   y edite los valores."
  exit 1
fi
if grep -n "CAMBIAR" .env; then
  echo
  echo "Hay valores sin completar en .env (las lineas de arriba contienen CAMBIAR)."
  exit 1
fi

docker compose up -d --build
echo
docker compose ps
