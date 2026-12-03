package cl.duoc.mesatech.solicitudes.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "solicitudes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Solicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 2000)
    private String descripcion;

    @Column(name = "categoria_id", nullable = false)
    private Long categoriaId;

    @Column(name = "prioridad_id", nullable = false)
    private Long prioridadId;

    /** Copia del nombre y nivel de la prioridad al crear (el BFF los lee del Catalogo). */
    @Column(name = "prioridad_nombre", nullable = false, length = 80)
    private String prioridadNombre;

    @Column(name = "prioridad_nivel", nullable = false)
    private Integer prioridadNivel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoSolicitud estado;

    /** Identificador del usuario (claim oid del token). No se guardan nombres ni correos. */
    @Column(name = "usuario_id", nullable = false, length = 64)
    private String usuarioId;

    @Column(name = "fecha_creacion", nullable = false)
    private Instant fechaCreacion;

    @Column(name = "fecha_actualizacion", nullable = false)
    private Instant fechaActualizacion;
}
