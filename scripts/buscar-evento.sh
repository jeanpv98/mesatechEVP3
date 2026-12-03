#!/usr/bin/env bash
# Reconstruye el recorrido de un evento a partir de su eventId en los logs operativos.
# Ejecutar en la EC2 de Catalogo o Solicitudes (o apuntar a los archivos exportados).
#
#   ./buscar-evento.sh <eventId> [archivo.jsonl ...]       (por defecto: logs/operacion*.jsonl)
#
# Muestra: productor (envio confirmado/fallido) y consumidor (procesado, reintento, rechazado,
# duplicado) con topico, particion, offset y key. Despues compruebe el efecto en el RDS con
# sql/consultas-evidencia.sql usando el mismo eventId.
set -euo pipefail

ID="${1:?Falta el eventId}"
shift || true
ARCHIVOS=("$@")
if [ ${#ARCHIVOS[@]} -eq 0 ]; then
  shopt -s nullglob
  ARCHIVOS=(logs/operacion*.jsonl)
fi
[ ${#ARCHIVOS[@]} -gt 0 ] || { echo "No hay archivos operacion*.jsonl en ./logs"; exit 1; }

COINCIDENCIAS="$(grep -h -F "\"eventId\":\"$ID\"" "${ARCHIVOS[@]}" | sort || true)"
[ -n "$COINCIDENCIAS" ] || { echo "No hay registros para el eventId $ID"; exit 2; }

if command -v jq >/dev/null 2>&1; then
  printf '%s\n' "$COINCIDENCIAS" | jq -r '[.fecha, .servicio, .rol, .topico, (.particion|tostring), (.offset|tostring), (.key // "-"), .resultado, (.decision // ""), (.campo // ""), (.motivo // "")] | @tsv' \
    | awk 'BEGIN{print "fecha\tservicio\trol\ttopico\tpart\toffset\tkey\tresultado\tdecision\tcampo\tmotivo"} {print}' | column -t -s $'\t'
else
  printf '%s\n' "$COINCIDENCIAS"
fi
