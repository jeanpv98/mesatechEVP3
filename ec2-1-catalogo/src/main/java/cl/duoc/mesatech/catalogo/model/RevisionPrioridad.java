package cl.duoc.mesatech.catalogo.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/** Resultado del consumidor Kafka del topico prioridad.renombrada (RDS del Catalogo). */
@Entity
@Table(name = "revision_prioridad",
        uniqueConstraints = @UniqueConstraint(name = "uk_revision_event_id", columnNames = "event_id"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RevisionPrioridad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, length = 64)
    private String eventId;

    @Column(name = "prioridad_id", nullable = false)
    private Long prioridadId;

    @Column(name = "nombre_anterior", nullable = false, length = 80)
    private String nombreAnterior;

    @Column(name = "nombre_nuevo", nullable = false, length = 80)
    private String nombreNuevo;

    /** REQUIERE_REVISION o CORRECCION_FORMATO */
    @Column(nullable = false, length = 30)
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
