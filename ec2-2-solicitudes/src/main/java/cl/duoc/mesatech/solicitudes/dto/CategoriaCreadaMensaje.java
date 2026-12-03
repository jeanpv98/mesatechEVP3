package cl.duoc.mesatech.solicitudes.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Mensaje RabbitMQ (EP2). Mismo contrato que publica ms-catalogo; el paquete puede ser distinto. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoriaCreadaMensaje {

    private String eventId;
    private String tipoEvento;
    private String fechaEvento;
    private Long categoriaId;
    private String nombre;
}
