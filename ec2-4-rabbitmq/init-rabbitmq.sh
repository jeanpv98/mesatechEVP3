#!/bin/sh
# Crea los recursos de RabbitMQ usando la API HTTP del panel de administracion. Es idempotente.
#
#   vhost        mesatech
#   exchange     catalogo.exchange            (direct, durable)
#   cola         solicitudes.catalogo.queue   (classic, durable)
#   binding      routing key  categoria.creada
#   publicador   mesatech_publicador  -> solo ESCRIBE en catalogo.exchange (no configura nada, no lee)
#   consumidor   mesatech_consumidor  -> solo LEE de solicitudes.catalogo.queue (no configura nada, no escribe)
set -eu

: "${RABBITMQ_HOST:?}" "${RABBITMQ_ADMIN_USER:?}" "${RABBITMQ_ADMIN_PASSWORD:?}"
: "${RABBITMQ_PUBLICADOR_PASSWORD:?}" "${RABBITMQ_CONSUMIDOR_PASSWORD:?}"

API="http://${RABBITMQ_HOST}:15672/api"
AUTH="${RABBITMQ_ADMIN_USER}:${RABBITMQ_ADMIN_PASSWORD}"
VHOST="mesatech"
EXCHANGE="catalogo.exchange"
COLA="solicitudes.catalogo.queue"
RKEY="categoria.creada"

echo "Esperando la API de administracion..."
i=0
until curl -fsS -u "$AUTH" "$API/overview" >/dev/null 2>&1; do
  i=$((i + 1))
  [ "$i" -ge 40 ] && { echo "La API no responde"; exit 1; }
  sleep 3
done

put() { # put <ruta> <json>
  code=$(curl -sS -o /tmp/resp -w '%{http_code}' -u "$AUTH" -H 'content-type: application/json' -X PUT "$API/$1" -d "$2")
  case "$code" in 200|201|204) echo "  OK  PUT $1" ;; *) echo "  ERROR $code en PUT $1"; cat /tmp/resp; echo; exit 1 ;; esac
}
post() { # post <ruta> <json>
  code=$(curl -sS -o /tmp/resp -w '%{http_code}' -u "$AUTH" -H 'content-type: application/json' -X POST "$API/$1" -d "$2")
  case "$code" in 200|201|204) echo "  OK  POST $1" ;; *) echo "  ERROR $code en POST $1"; cat /tmp/resp; echo; exit 1 ;; esac
}

echo "Virtual host"
put "vhosts/$VHOST" '{}'
put "permissions/$VHOST/$RABBITMQ_ADMIN_USER" '{"configure":".*","write":".*","read":".*"}'

echo "Exchange, cola y binding"
put "exchanges/$VHOST/$EXCHANGE" '{"type":"direct","durable":true,"auto_delete":false,"internal":false,"arguments":{}}'
put "queues/$VHOST/$COLA" '{"durable":true,"auto_delete":false,"arguments":{}}'
post "bindings/$VHOST/e/$EXCHANGE/q/$COLA" "{\"routing_key\":\"$RKEY\",\"arguments\":{}}"

echo "Usuarios y permisos minimos"
put "users/mesatech_publicador" "{\"password\":\"$RABBITMQ_PUBLICADOR_PASSWORD\",\"tags\":\"\"}"
put "permissions/$VHOST/mesatech_publicador" '{"configure":"","write":"^catalogo\\.exchange$","read":""}'
put "users/mesatech_consumidor" "{\"password\":\"$RABBITMQ_CONSUMIDOR_PASSWORD\",\"tags\":\"\"}"
put "permissions/$VHOST/mesatech_consumidor" '{"configure":"","write":"","read":"^solicitudes\\.catalogo\\.queue$"}'

echo
echo "Listo. Revise en el panel (puerto 15672): vhost $VHOST, exchange $EXCHANGE, cola $COLA."
