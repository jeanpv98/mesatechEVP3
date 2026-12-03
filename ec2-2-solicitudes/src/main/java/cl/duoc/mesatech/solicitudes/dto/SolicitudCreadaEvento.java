package cl.duoc.mesatech.solicitudes.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Contrato del topico mesatech.solicitud.creada (key = solicitudId).
 *  - eventId, tipoEvento, fechaOperacion: obligatorios (identifican y fechan el evento).
 *  - solicitudId, categoriaId, prioridadId: obligatorios y positivos.
 *  - prioridadNombre: texto no vacio, hasta 80 caracteres.
 *  - prioridadNivel: entero entre 1 y 10; es el dato con que se decide la atencion preferente.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SolicitudCreadaEvento {

    @NotBlank(message = "eventId es obligatorio")
    @Size(max = 64, message = "eventId admite hasta 64 caracteres")
    private String eventId;

    @NotBlank(message = "tipoEvento es obligatorio")
    @Pattern(regexp = "SOLICITUD_CREADA", message = "tipoEvento debe ser SOLICITUD_CREADA")
    private String tipoEvento;

    @NotNull(message = "fechaOperacion es obligatoria")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant fechaOperacion;

    @NotNull(message = "solicitudId es obligatorio")
    @Positive(message = "solicitudId debe ser mayor que 0")
    private Long solicitudId;

    @NotNull(message = "categoriaId es obligatorio")
    @Positive(message = "categoriaId debe ser mayor que 0")
    private Long categoriaId;

    @NotNull(message = "prioridadId es obligatorio")
    @Positive(message = "prioridadId debe ser mayor que 0")
    private Long prioridadId;

    @NotBlank(message = "prioridadNombre no puede estar vacio")
    @Size(max = 80, message = "prioridadNombre admite hasta 80 caracteres")
    private String prioridadNombre;

    @NotNull(message = "prioridadNivel es obligatorio")
    @Min(value = 1, message = "prioridadNivel debe ser al menos 1")
    @Max(value = 10, message = "prioridadNivel admite como maximo 10")
    private Integer prioridadNivel;
}
