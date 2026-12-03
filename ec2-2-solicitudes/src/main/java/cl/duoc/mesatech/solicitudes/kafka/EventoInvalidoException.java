package cl.duoc.mesatech.solicitudes.kafka;

/**
 * Evento bien formado pero que infringe una regla del contrato o del dominio.
 * No se reintenta: va directo al topico de rechazos (.dlt).
 */
public class EventoInvalidoException extends RuntimeException {

    private final String campo;

    public EventoInvalidoException(String campo, String motivo) {
        super(motivo);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
