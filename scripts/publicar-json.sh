#!/usr/bin/env bash
# Publica UN archivo JSON en un topico con la key indicada (usa kafka-console-producer dentro del contenedor "kafka").
# Ejecutar en la EC2 de Kafka (o en local con docker compose).
#
#   ./publicar-json.sh <topico> <key> <archivo.json> [--nuevo-id]
#
#   --nuevo-id  reemplaza eventId y fechaOperacion para poder repetir el mismo caso sin que se
#               ignore como duplicado.
#
# Ejemplos (key = solicitudId o prioridadId segun el topico):
#   ./publicar-json.sh mesatech.solicitud.creada          9001 ../contratos-json/solicitud.creada.invalido.json
#   ./publicar-json.sh mesatech.solicitud.creada          9001 ../contratos-json/solicitud.creada.valido.json
set -euo pipefail

TOPICO="${1:?Falta el topico}"
KEY="${2:?Falta la key}"
ARCHIVO="${3:?Falta el archivo .json}"
NUEVO="${4:-}"
CONTENEDOR="${KAFKA_CONTAINER:-kafka}"
BOOTSTRAP="${KAFKA_BOOTSTRAP_INTERNAL:-kafka:29092}"

[ -f "$ARCHIVO" ] || { echo "No existe $ARCHIVO"; exit 1; }

# el mensaje debe ir en UNA sola linea
json="$(tr -d '\r\n' < "$ARCHIVO" | sed -E 's/[[:space:]]+/ /g')"

if [ "$NUEVO" = "--nuevo-id" ]; then
  id="manual-$(date -u +%Y%m%d%H%M%S)-$RANDOM"
  ahora="$(date -u +%Y-%m-%dT%H:%M:%SZ)"
  json="$(printf '%s' "$json" | sed -E "s/(\"eventId\" *: *\")[^\"]*(\")/\1$id\2/; s/(\"fechaOperacion\" *: *\")[^\"]*(\")/\1$ahora\2/")"
  echo "eventId usado: $id"
fi

printf '%s#%s\n' "$KEY" "$json" | docker exec -i -e KAFKA_OPTS="-Dfile.encoding=UTF-8" "$CONTENEDOR" \
  kafka-console-producer --bootstrap-server "$BOOTSTRAP" --topic "$TOPICO" \
  --property parse.key=true --property key.separator='#'

echo "Publicado en $TOPICO con key=$KEY"
