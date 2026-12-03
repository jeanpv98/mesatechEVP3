package cl.duoc.mesatech.solicitudes.dto;

import cl.duoc.mesatech.solicitudes.model.EstadoSolicitud;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EstadoRequest {

    @NotNull(message = "El estado es obligatorio")
    private EstadoSolicitud estado;
}
