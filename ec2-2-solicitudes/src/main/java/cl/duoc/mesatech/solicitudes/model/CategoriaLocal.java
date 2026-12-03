package cl.duoc.mesatech.solicitudes.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/** Copia local de una categoria del Catalogo, recibida por RabbitMQ (EP2). */
@Entity
@Table(name = "categorias_locales")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoriaLocal {

    /** Mismo id que en el Catalogo (no se autogenera). */
    @Id
    @Column(name = "categoria_id")
    private Long categoriaId;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(name = "event_id", nullable = false, length = 64)
    private String eventId;

    @Column(name = "fecha_evento", nullable = false)
    private Instant fechaEvento;

    @Column(name = "fecha_recepcion", nullable = false)
    private Instant fechaRecepcion;
}
