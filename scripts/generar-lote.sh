#!/usr/bin/env bash
# Genera y publica un lote de eventos VALIDOS con keys repartidas (para usar las 3 particiones y para el lag).
#
#   ./generar-lote.sh <creada|estado|prioridad> <cantidad> [keys-distintas=30] [prefijo]
#
# La misma cantidad y la misma distribucion de keys se pueden repetir con otro prefijo
# (para comparar concurrencia 1 y 3 con lotes equivalentes).
#
#   ./generar-lote.sh estado 600 30 c1     # lote con concurrencia 1
#   ./generar-lote.sh estado 600 30 c3     # lote equivalente con concurrencia 3
set -euo pipefail

TIPO="${1:?Falta el tipo: creada | estado | prioridad}"
N="${2:?Falta la cantidad}"
KEYS="${3:-30}"
PREFIJO="${4:-lote$(date -u +%H%M%S)}"
CONTENEDOR="${KAFKA_CONTAINER:-kafka}"
BOOTSTRAP="${KAFKA_BOOTSTRAP_INTERNAL:-kafka:29092}"

case "$TIPO" in
  creada)    TOPICO="mesatech.solicitud.creada" ;;
  estado)    TOPICO="mesatech.solicitud.estado-cambiado" ;;
  prioridad) TOPICO="mesatech.prioridad.renombrada" ;;
  *) echo "Tipo invalido: $TIPO"; exit 1 ;;
esac

AHORA="$(date -u +%Y-%m-%dT%H:%M:%SZ)"

generar() {
  awk -v tipo="$TIPO" -v n="$N" -v keys="$KEYS" -v pref="$PREFIJO" -v ahora="$AHORA" '
  BEGIN {
    split("Baja Media Alta Critica", nom, " ");
    split("CREADA ASIGNADA EN_PROCESO RESUELTA", ant, " ");
    split("ASIGNADA EN_PROCESO RESUELTA CERRADA", nue, " ");
    for (i = 1; i <= n; i++) {
      k = (i - 1) % keys + 1;           # key = id de la entidad (1..keys)
      id = pref "-" i;                   # eventId unico por evento
      c = (i - 1) % 4 + 1;
      if (tipo == "creada") {
        printf "%d#{\"eventId\":\"%s\",\"tipoEvento\":\"SOLICITUD_CREADA\",\"fechaOperacion\":\"%s\",\"solicitudId\":%d,\"categoriaId\":%d,\"prioridadId\":%d,\"prioridadNombre\":\"%s\",\"prioridadNivel\":%d}\n", k, id, ahora, k, c, c, nom[c], c;
      } else if (tipo == "estado") {
        printf "%d#{\"eventId\":\"%s\",\"tipoEvento\":\"ESTADO_CAMBIADO\",\"fechaOperacion\":\"%s\",\"solicitudId\":%d,\"estadoAnterior\":\"%s\",\"estadoNuevo\":\"%s\"}\n", k, id, ahora, k, ant[c], nue[c];
      } else {
        printf "%d#{\"eventId\":\"%s\",\"tipoEvento\":\"PRIORIDAD_RENOMBRADA\",\"fechaOperacion\":\"%s\",\"prioridadId\":%d,\"nombreAnterior\":\"Prioridad %d\",\"nombreNuevo\":\"Prioridad %d v%d\"}\n", k, id, ahora, k, k, k, i;
      }
    }
  }'
}

echo "Publicando $N eventos '$TIPO' en $TOPICO ($KEYS keys distintas, prefijo $PREFIJO)..."
INICIO="$(date +%s.%N)"
generar | docker exec -i -e KAFKA_OPTS="-Dfile.encoding=UTF-8" "$CONTENEDOR" \
  kafka-console-producer --bootstrap-server "$BOOTSTRAP" --topic "$TOPICO" \
  --property parse.key=true --property key.separator='#' --producer-property acks=all
FIN="$(date +%s.%N)"
echo "Listo: $N eventos publicados en $(awk -v a="$INICIO" -v b="$FIN" 'BEGIN{printf "%.1f", b-a}') s."
echo "Prefijo de eventId: $PREFIJO-<n>   (ej. ${PREFIJO}-1)"
