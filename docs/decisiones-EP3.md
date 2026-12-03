# Decisiones de diseño EP3 (borrador para el informe)

## Tópicos, claves y grupos
| Tópico (3 particiones + `.dlt`) | Key | Grupo consumidor | Productor |
|---|---|---|---|
| mesatech.solicitud.creada | solicitudId | mesatech-seguimiento-atencion | Solicitudes |
| mesatech.solicitud.estado-cambiado | solicitudId | mesatech-seguimiento-estados | Solicitudes |
| mesatech.prioridad.renombrada | prioridadId | mesatech-revision-prioridades | Catálogo |

La key garantiza orden por entidad dentro de una partición. Auto-creación de tópicos desactivada; se crean con `init-topics.sh` (RF 1: un solo broker).

## Reglas de negocio
- Atención: nivel >= `ATENCION_NIVEL_PREFERENTE` (3) → PREFERENTE; si no, NORMAL.
- Seguimiento: estadoNuevo RESUELTA/CERRADA → SALIO_DE_ATENCION; otro (incluye CANCELADA, lectura literal) → EN_SEGUIMIENTO.
- Prioridad renombrada: igual ignorando mayúsculas y espacios → CORRECCION_FORMATO; si no (incluye cambio de tilde) → REQUIERE_REVISION.

## Validaciones (Bean Validation en el consumidor)
Campos obligatorios, nivel >= 1, estados dentro del enum, estadoAnterior distinto de estadoNuevo, nombres no vacíos. No se valida fecha futura para evitar falsos rechazos por desfase de reloj entre EC2.

## Errores y reintentos
- Transitorios (BD, red): 3 reintentos cada 2 s; al agotarse → `.dlt`.
- Validación/conversión: no reintentable → `.dlt` directo, log con `campo` y `motivo`.
- Idempotencia: `event_id` único; un evento repetido se registra y se ignora.
- Publicación sin confirmar: el dato ya está guardado; el API responde 502 con `eventId` y `estadoPublicacion=NO_CONFIRMADO`.

## Observabilidad
`logs/operacion.jsonl`: fecha, nivel, servicio, hilo, rol, grupo, topico, particion, offset, key, eventId, resultado, decision, campo, motivo, destino, intento.

## Pendiente de completar por el equipo
Dueños de cada EC2/RDS, capturas, tabla de lag antes/después, justificación de concurrencia elegida.
