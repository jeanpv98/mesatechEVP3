package cl.duoc.mesatech.catalogo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Contrato del topico mesatech.prioridad.renombrada (key = prioridadId).
 *  - eventId: obligatorio, identifica el evento (idempotencia y busqueda en logs).
 *  - tipoEvento: valor fijo PRIORIDAD_RENOMBRADA.
 *  - fechaOperacion: obligatorio, instante UTC en que ocurrio el cambio.
 *  - prioridadId: obligatorio, identificador positivo.
 *  - nombreAnterior / nombreNuevo: texto no vacio (los espacios solos no sirven), maximo 80.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrioridadRenombradaEvento {

    @NotBlank(message = "eventId es obligatorio")
    @Size(max = 64, message = "eventId admite hasta 64 caracteres")
    private String eventId;

    @NotBlank(message = "tipoEvento es obligatorio")
    @Pattern(regexp = "PRIORIDAD_RENOMBRADA", message = "tipoEvento debe ser PRIORIDAD_RENOMBRADA")
    private String tipoEvento;

    @NotNull(message = "fechaOperacion es obligatoria")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant fechaOperacion;

    @NotNull(message = "prioridadId es obligatorio")
    @Positive(message = "prioridadId debe ser mayor que 0")
    private Long prioridadId;

    @NotBlank(message = "nombreAnterior no puede estar vacio")
    @Size(max = 80, message = "nombreAnterior admite hasta 80 caracteres")
    private String nombreAnterior;

    @NotBlank(message = "nombreNuevo no puede estar vacio")
    @Size(max = 80, message = "nombreNuevo admite hasta 80 caracteres")
    private String nombreNuevo;
}
