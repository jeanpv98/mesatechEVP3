package cl.duoc.mesatech.solicitudes.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/** Resultado del consumidor del topico solicitud.estado-cambiado (EN_SEGUIMIENTO o SALIO_DE_ATENCION). */
@Entity
@Table(name = "historial_estado",
        uniqueConstraints = @UniqueConstraint(name = "uk_historial_event_id", columnNames = "event_id"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistorialEstado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, length = 64)
    private String eventId;

    @Column(name = "solicitud_id", nullable = false)
    private Long solicitudId;

    @Column(name = "estado_anterior", nullable = false, length = 20)
    private String estadoAnterior;

    @Column(name = "estado_nuevo", nullable = false, length = 20)
    private String estadoNuevo;

    @Column(nullable = false, length = 20)
    private String decision;

    @Column(name = "kafka_topic", nullable = false, length = 120)
    private String kafkaTopic;

    @Column(name = "kafka_partition", nullable = false)
    private Integer kafkaPartition;

    @Column(name = "kafka_offset", nullable = false)
    private Long kafkaOffset;

    @Column(name = "kafka_key", length = 80)
    private String kafkaKey;

    @Column(name = "fecha_operacion", nullable = false)
    private Instant fechaOperacion;

    @Column(name = "fecha_procesamiento", nullable = false)
    private Instant fechaProcesamiento;
}
