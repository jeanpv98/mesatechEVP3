package cl.duoc.mesatech.solicitudes.kafka;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * La operacion de negocio se guardo, pero el broker (Kafka o RabbitMQ) no confirmo el evento.
 * El GlobalExceptionHandler la convierte en HTTP 502.
 */
public class PublicacionEventoException extends RuntimeException {

    private final Map<String, Object> detalle = new LinkedHashMap<>();

    public PublicacionEventoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public PublicacionEventoException con(String clave, Object valor) {
        detalle.put(clave, valor);
        return this;
    }

    public Map<String, Object> getDetalle() {
        return detalle;
    }
}
