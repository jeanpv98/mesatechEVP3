package cl.duoc.mesatech.bff.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CambiarEstadoRequest {

    @NotBlank(message = "El estado es obligatorio")
    @Pattern(regexp = "CREADA|ASIGNADA|EN_PROCESO|RESUELTA|CERRADA|CANCELADA",
            message = "Estado invalido")
    private String estado;
}
