package cl.duoc.mesatech.bff.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CrearSolicitudRequest {

    @NotBlank(message = "El titulo es obligatorio")
    @Size(max = 150, message = "El titulo admite hasta 150 caracteres")
    private String titulo;

    @NotBlank(message = "La descripcion es obligatoria")
    @Size(max = 2000, message = "La descripcion admite hasta 2000 caracteres")
    private String descripcion;

    @NotNull(message = "categoriaId es obligatorio")
    @Positive(message = "categoriaId debe ser mayor que 0")
    private Long categoriaId;

    @NotNull(message = "prioridadId es obligatorio")
    @Positive(message = "prioridadId debe ser mayor que 0")
    private Long prioridadId;
}
