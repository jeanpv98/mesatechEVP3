package cl.duoc.mesatech.solicitudes.kafka;

import org.springframework.kafka.support.converter.ConversionException;
import org.springframework.messaging.converter.MessageConversionException;
import org.springframework.messaging.handler.annotation.support.MethodArgumentNotValidException;
import org.springframework.validation.FieldError;

import java.util.List;
import java.util.stream.Collectors;

/** Traduce la excepcion del listener en resultado, campo y motivo legibles para el log. */
public final class MotivoRechazo {

    public record Detalle(String resultado, String campo, String motivo) {
    }

    private MotivoRechazo() {
    }

    public static Detalle analizar(Throwable error) {
        for (Throwable t = error; t != null; t = t.getCause()) {

            if (t instanceof MethodArgumentNotValidException e) {
                List<FieldError> errores = e.getBindingResult().getFieldErrors();
                String campos = errores.stream().map(FieldError::getField)
                        .collect(Collectors.joining(","));
                String motivos = errores.stream()
                        .map(f -> f.getField() + ": " + f.getDefaultMessage())
                        .collect(Collectors.joining("; "));
                if (campos.isEmpty()) {
                    campos = "payload";
                    motivos = recortar(e.getMessage());
                }
                return new Detalle("RECHAZADO_VALIDACION", campos, motivos);
            }

            if (t instanceof EventoInvalidoException e) {
                return new Detalle("RECHAZADO_VALIDACION", e.getCampo(), recortar(e.getMessage()));
            }

            if (t instanceof ConversionException || t instanceof MessageConversionException) {
                return new Detalle("RECHAZADO_CONVERSION", "payload",
                        "El JSON no se pudo convertir al contrato: " + recortar(t.getMessage()));
            }
        }

        Throwable raiz = error;
        while (raiz != null && raiz.getCause() != null) {
            raiz = raiz.getCause();
        }
        String motivo = raiz == null ? "desconocido"
                : raiz.getClass().getSimpleName() + ": " + recortar(raiz.getMessage());
        return new Detalle("FALLO_TRANSITORIO_AGOTADO", null, motivo);
    }

    private static String recortar(String texto) {
        if (texto == null) {
            return "";
        }
        String limpio = texto.replace('\n', ' ').replace('\r', ' ');
        return limpio.length() > 300 ? limpio.substring(0, 300) : limpio;
    }
}
