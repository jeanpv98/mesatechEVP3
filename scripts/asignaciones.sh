#!/usr/bin/env bash
# Muestra la asignacion REAL de particiones a los miembros de cada grupo (miembro -> particiones),
# el offset actual, el final y el lag por particion.
#
#   ./asignaciones.sh [grupo]      (sin argumento: todos los grupos mesatech-*)
set -euo pipefail

CONTENEDOR="${KAFKA_CONTAINER:-kafka}"
BOOTSTRAP="${KAFKA_BOOTSTRAP_INTERNAL:-kafka:29092}"

if [ $# -ge 1 ]; then
  GRUPOS="$1"
else
  GRUPOS="$(docker exec "$CONTENEDOR" kafka-consumer-groups --bootstrap-server "$BOOTSTRAP" --list | grep '^mesatech-' || true)"
fi

for g in $GRUPOS; do
  echo "=================== $g ==================="
  echo "--- miembros y particiones asignadas ---"
  docker exec "$CONTENEDOR" kafka-consumer-groups --bootstrap-server "$BOOTSTRAP" --describe --group "$g" --members --verbose
  echo
  echo "--- offsets y lag por particion ---"
  docker exec "$CONTENEDOR" kafka-consumer-groups --bootstrap-server "$BOOTSTRAP" --describe --group "$g"
  echo
done
