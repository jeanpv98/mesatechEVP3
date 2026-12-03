package cl.duoc.mesatech.solicitudes.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Contrato del topico mesatech.solicitud.estado-cambiado (key = solicitudId).
 *  - estadoAnterior / estadoNuevo: uno de los seis estados del ciclo de vida y distintos entre si.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EstadoCambiadoEvento {

    private static final String ESTADOS = "CREADA|ASIGNADA|EN_PROCESO|RESUELTA|CERRADA|CANCELADA";

    @NotBlank(message = "eventId es obligatorio")
    @Size(max = 64, message = "eventId admite hasta 64 caracteres")
    private String eventId;

    @NotBlank(message = "tipoEvento es obligatorio")
    @Pattern(regexp = "ESTADO_CAMBIADO", message = "tipoEvento debe ser ESTADO_CAMBIADO")
    private String tipoEvento;

    @NotNull(message = "fechaOperacion es obligatoria")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant fechaOperacion;

    @NotNull(message = "solicitudId es obligatorio")
    @Positive(message = "solicitudId debe ser mayor que 0")
    private Long solicitudId;

    @NotBlank(message = "estadoAnterior es obligatorio")
    @Pattern(regexp = ESTADOS, message = "estadoAnterior debe ser CREADA, ASIGNADA, EN_PROCESO, RESUELTA, CERRADA o CANCELADA")
    private String estadoAnterior;

    @NotBlank(message = "estadoNuevo es obligatorio")
    @Pattern(regexp = ESTADOS, message = "estadoNuevo debe ser CREADA, ASIGNADA, EN_PROCESO, RESUELTA, CERRADA o CANCELADA")
    private String estadoNuevo;

    /** Regla cruzada: un cambio de estado tiene que cambiar el estado. */
    @JsonIgnore
    @AssertTrue(message = "estadoAnterior y estadoNuevo deben ser distintos")
    public boolean isEstadosDistintos() {
        return estadoAnterior == null || estadoNuevo == null || !estadoAnterior.equals(estadoNuevo);
    }
}
