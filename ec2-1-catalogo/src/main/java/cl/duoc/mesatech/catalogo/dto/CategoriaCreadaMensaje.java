package cl.duoc.mesatech.catalogo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Mensaje RabbitMQ (EP2). Mismo contrato que consume ms-solicitudes. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoriaCreadaMensaje {

    private String eventId;
    private String tipoEvento;
    /** ISO-8601 UTC */
    private String fechaEvento;
    private Long categoriaId;
    private String nombre;
}
