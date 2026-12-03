#!/bin/bash
# Crea los topicos de MesaTech (3 de negocio + 3 de rechazos), cada uno con exactamente 3 particiones.
# Es idempotente: si el topico ya existe no hace nada.
set -euo pipefail

BOOTSTRAP="${BOOTSTRAP:-kafka:29092}"
PARTICIONES=3

TOPICOS=(
  "mesatech.solicitud.creada"
  "mesatech.solicitud.estado-cambiado"
  "mesatech.prioridad.renombrada"
  "mesatech.solicitud.creada.dlt"
  "mesatech.solicitud.estado-cambiado.dlt"
  "mesatech.prioridad.renombrada.dlt"
)

for t in "${TOPICOS[@]}"; do
  kafka-topics --bootstrap-server "$BOOTSTRAP" --create --if-not-exists \
    --topic "$t" --partitions "$PARTICIONES" --replication-factor 1
done

echo
echo "Topicos existentes:"
kafka-topics --bootstrap-server "$BOOTSTRAP" --list | grep '^mesatech\.' || true
