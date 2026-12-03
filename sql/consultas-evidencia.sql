-- Consultas para verificar el efecto de un evento en el RDS propietario.
-- Reemplace 'EVENT_ID' por el eventId que busca (ver scripts/buscar-evento.sh).

-- ===== RDS de SOLICITUDES (solicitudes_db) =====
SELECT id, event_id, solicitud_id, prioridad_nombre, prioridad_nivel, decision,
       kafka_topic, kafka_partition, kafka_offset, kafka_key, fecha_operacion, fecha_procesamiento
  FROM atencion_solicitud WHERE event_id = 'EVENT_ID';

SELECT id, event_id, solicitud_id, estado_anterior, estado_nuevo, decision,
       kafka_topic, kafka_partition, kafka_offset, kafka_key, fecha_operacion, fecha_procesamiento
  FROM historial_estado WHERE event_id = 'EVENT_ID';

-- Distribucion por particion (demuestra uso de las 3 particiones)
SELECT kafka_topic, kafka_partition, COUNT(*) AS filas, MIN(kafka_offset) AS offset_min, MAX(kafka_offset) AS offset_max
  FROM atencion_solicitud GROUP BY kafka_topic, kafka_partition ORDER BY kafka_partition;

SELECT kafka_topic, kafka_partition, COUNT(*) AS filas, MIN(kafka_offset) AS offset_min, MAX(kafka_offset) AS offset_max
  FROM historial_estado GROUP BY kafka_topic, kafka_partition ORDER BY kafka_partition;

-- Dos cambios sucesivos de la misma solicitud: misma particion, offsets crecientes
SELECT solicitud_id, estado_anterior, estado_nuevo, decision, kafka_partition, kafka_offset
  FROM historial_estado WHERE solicitud_id = 1 ORDER BY kafka_offset;

-- ===== RDS del CATALOGO (catalogo_db) =====
SELECT id, event_id, prioridad_id, nombre_anterior, nombre_nuevo, decision,
       kafka_topic, kafka_partition, kafka_offset, kafka_key, fecha_operacion, fecha_procesamiento
  FROM revision_prioridad WHERE event_id = 'EVENT_ID';
