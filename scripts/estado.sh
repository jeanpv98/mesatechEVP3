#!/usr/bin/env bash
# Verifica que todas las piezas del sistema esten arriba. Ejecutar en la EC2 del BFF (alcanza toda la VPC)
# antes de la presentacion. Las IPs son las del plan de red; se pueden cambiar con variables de entorno:
#
#   RDS_CATALOGO=xxx.rds.amazonaws.com RDS_SOLICITUDES=yyy.rds.amazonaws.com \
#   API_URL=https://abc.execute-api.us-east-1.amazonaws.com FRONT_URL=https://dxxxx.cloudfront.net \
#   bash estado.sh
set -uo pipefail

KAFKA_IP="${KAFKA_IP:-10.0.1.10}"
RABBIT_IP="${RABBIT_IP:-10.0.1.11}"
CATALOGO_IP="${CATALOGO_IP:-10.0.1.20}"
SOLICITUDES_IP="${SOLICITUDES_IP:-10.0.1.21}"
BFF_IP="${BFF_IP:-127.0.0.1}"
FRONT_IP="${FRONT_IP:-10.0.1.40}"
RDS_CATALOGO="${RDS_CATALOGO:-}"
RDS_SOLICITUDES="${RDS_SOLICITUDES:-}"
API_URL="${API_URL:-}"
FRONT_URL="${FRONT_URL:-}"

FALLOS=0
ok()   { printf '  [ OK ]  %s\n' "$1"; }
fallo(){ printf '  [FALLA] %s\n' "$1"; FALLOS=$((FALLOS + 1)); }

tcp() { # nombre host puerto
  if timeout 3 bash -c "exec 3<>/dev/tcp/$2/$3" 2>/dev/null; then ok "$1 ($2:$3)"; else fallo "$1 ($2:$3)"; fi
}
http() { # nombre url codigos-aceptados
  local code
  code="$(curl -s -o /dev/null -m 6 -w '%{http_code}' "$2" || true)"
  case " $3 " in *" $code "*) ok "$1 -> HTTP $code" ;; *) fallo "$1 -> HTTP ${code:-sin respuesta} ($2)" ;; esac
}

echo "== Infraestructura de mensajeria =="
tcp "Kafka"            "$KAFKA_IP" 9092
tcp "RabbitMQ (AMQP)"  "$RABBIT_IP" 5672

echo "== Bases de datos RDS =="
if [ -n "$RDS_CATALOGO" ];    then tcp "RDS Catalogo"    "$RDS_CATALOGO" 3306;    else echo "  (defina RDS_CATALOGO para comprobarlo)"; fi
if [ -n "$RDS_SOLICITUDES" ]; then tcp "RDS Solicitudes" "$RDS_SOLICITUDES" 3306; else echo "  (defina RDS_SOLICITUDES para comprobarlo)"; fi

echo "== Microservicios (actuator/health) =="
http "ms-catalogo"    "http://$CATALOGO_IP:8082/actuator/health"    "200"
http "ms-solicitudes" "http://$SOLICITUDES_IP:8081/actuator/health" "200"
http "bff"            "http://$BFF_IP:8080/actuator/health"         "200"

echo "== Front =="
http "nginx (EC2 front)" "http://$FRONT_IP/healthz" "200"

echo "== Entrada publica =="
if [ -n "$API_URL" ]; then
  # sin token API Gateway debe responder 401: indica que el autorizador JWT esta activo
  http "API Gateway (sin token = 401)" "$API_URL/v1/prioridades" "401"
else
  echo "  (defina API_URL para comprobar API Gateway)"
fi
if [ -n "$FRONT_URL" ]; then http "Front publico (HTTPS)" "$FRONT_URL/" "200"; else echo "  (defina FRONT_URL para comprobar la URL publica)"; fi

echo
if [ "$FALLOS" -eq 0 ]; then echo "TODO EN ORDEN"; else echo "$FALLOS comprobacion(es) con falla"; exit 1; fi
