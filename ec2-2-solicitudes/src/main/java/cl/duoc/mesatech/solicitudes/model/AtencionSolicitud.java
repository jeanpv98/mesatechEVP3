package cl.duoc.mesatech.solicitudes.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/** Resultado del consumidor del topico solicitud.creada (decision PREFERENTE o NORMAL). */
@Entity
@Table(name = "atencion_solicitud",
        uniqueConstraints = @UniqueConstraint(name = "uk_atencion_event_id", columnNames = "event_id"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AtencionSolicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, length = 64)
    private String eventId;

    @Column(name = "solicitud_id", nullable = false)
    private Long solicitudId;

    @Column(name = "categoria_id", nullable = false)
    private Long categoriaId;

    @Column(name = "prioridad_id", nullable = false)
    private Long prioridadId;

    @Column(name = "prioridad_nombre", nullable = false, length = 80)
    private String prioridadNombre;

    @Column(name = "prioridad_nivel", nullable = false)
    private Integer prioridadNivel;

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
