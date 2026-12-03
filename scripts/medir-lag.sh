#!/usr/bin/env bash
# Mide el consumer lag de un grupo cada N segundos y lo guarda en un CSV.
# Lag = LOG-END-OFFSET - CURRENT-OFFSET, por particion y total del grupo en cada topico.
#
#   ./medir-lag.sh <grupo> [intervalo-segundos=5] [salida.csv]
#
# Grupos: mesatech-seguimiento-atencion (solicitud.creada)
#         mesatech-seguimiento-estados   (solicitud.estado-cambiado)
#         mesatech-revision-prioridades  (prioridad.renombrada)
# Detener con Ctrl+C. Ejecutar en la EC2 de Kafka.
set -euo pipefail

GRUPO="${1:?Falta el grupo}"
INTERVALO="${2:-5}"
SALIDA="${3:-lag-${GRUPO}-$(date -u +%Y%m%dT%H%M%SZ).csv}"
CONTENEDOR="${KAFKA_CONTAINER:-kafka}"
BOOTSTRAP="${KAFKA_BOOTSTRAP_INTERNAL:-kafka:29092}"

echo "fecha_utc,grupo,topico,particion,current_offset,log_end_offset,lag,consumer_id,client_id" > "$SALIDA"
echo "Midiendo el grupo $GRUPO cada ${INTERVALO}s -> $SALIDA  (Ctrl+C para terminar)"

procesar() {
  awk -v ts="$1" '
  NF >= 6 && $1 != "GROUP" && $3 ~ /^[0-9]+$/ {
    c = ($4 == "-") ? 0 : $4; e = ($5 == "-") ? 0 : $5; l = ($6 == "-") ? e - c : $6;
    cons = ($7 == "") ? "-" : $7; cli = ($9 == "") ? "-" : $9;
    printf "%s,%s,%s,%s,%s,%s,%s,%s,%s\n", ts, $1, $2, $3, c, e, l, cons, cli;
    sc[$2] += c; se[$2] += e; sl[$2] += l; g = $1;
  }
  END { for (t in sl) printf "%s,%s,%s,TOTAL,%s,%s,%s,-,-\n", ts, g, t, sc[t], se[t], sl[t]; }'
}

while true; do
  TS="$(date -u +%Y-%m-%dT%H:%M:%SZ)"
  SALIDA_KAFKA="$(docker exec "$CONTENEDOR" kafka-consumer-groups --bootstrap-server "$BOOTSTRAP" \
                   --describe --group "$GRUPO" 2>/dev/null || true)"
  FILAS="$(printf '%s\n' "$SALIDA_KAFKA" | procesar "$TS")"
  if [ -n "$FILAS" ]; then
    printf '%s\n' "$FILAS" >> "$SALIDA"
    printf '%s\n' "$FILAS" | awk -F, '$4 == "TOTAL" {printf "%s  %s  lag total=%s\n", $1, $3, $7}'
  else
    echo "$TS  (sin datos del grupo todavia)"
  fi
  sleep "$INTERVALO"
done
