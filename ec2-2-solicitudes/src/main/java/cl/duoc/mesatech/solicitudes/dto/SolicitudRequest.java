package cl.duoc.mesatech.solicitudes.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

/** Peticion del BFF. El BFF completa prioridadNombre/Nivel (desde el Catalogo) y usuarioId (claim oid). */
@Data
public class SolicitudRequest {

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

    @NotBlank(message = "prioridadNombre es obligatorio")
    @Size(max = 80, message = "prioridadNombre admite hasta 80 caracteres")
    private String prioridadNombre;

    @NotNull(message = "prioridadNivel es obligatorio")
    @Min(value = 1, message = "prioridadNivel debe ser al menos 1")
    @Max(value = 10, message = "prioridadNivel admite como maximo 10")
    private Integer prioridadNivel;

    @NotBlank(message = "usuarioId es obligatorio")
    @Size(max = 64, message = "usuarioId admite hasta 64 caracteres")
    private String usuarioId;
}
