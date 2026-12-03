package cl.duoc.mesatech.solicitudes.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Solicitud mas el resultado del seguimiento Kafka:
 *  - atencion: PREFERENTE | NORMAL (null mientras el consumidor no procesa el evento)
 *  - seguimiento: EN_SEGUIMIENTO | SALIO_DE_ATENCION (null si aun no hay cambios de estado procesados)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SolicitudResponse {

    private Long id;
    private String titulo;
    private String descripcion;
    private Long categoriaId;
    private Long prioridadId;
    private String prioridadNombre;
    private Integer prioridadNivel;
    private String estado;
    private String usuarioId;
    private Instant fechaCreacion;
    private Instant fechaActualizacion;
    private String atencion;
    private String seguimiento;
}
