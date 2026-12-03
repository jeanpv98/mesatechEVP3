package cl.duoc.mesatech.bff.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Importante: no hay un handler generico de Exception. Los errores de acceso (401/403) los
 * resuelve Spring Security y no deben transformarse en 500.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Un microservicio respondio con error: se devuelve el mismo estado y cuerpo (incluye el 502 de Kafka/RabbitMQ). */
    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<String> errorDeMicroservicio(RestClientResponseException e) {
        String cuerpo = e.getResponseBodyAsString();
        if (cuerpo == null || cuerpo.isBlank()) {
            cuerpo = "{\"error\":\"El servicio respondio con error " + e.getStatusCode().value() + "\"}";
        }
        return ResponseEntity.status(e.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(cuerpo);
    }

    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<Map<String, Object>> servicioNoDisponible(ResourceAccessException e) {
        log.error("Microservicio no alcanzable: {}", e.getMessage());
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("error", "Un servicio interno no esta disponible. Intente nuevamente en unos segundos.");
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(cuerpo);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validacion(MethodArgumentNotValidException e) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("error", "Datos invalidos");
        Map<String, String> campos = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> campos.put(f.getField(), f.getDefaultMessage()));
        cuerpo.put("campos", campos);
        return ResponseEntity.badRequest().body(cuerpo);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> jsonInvalido(HttpMessageNotReadableException e) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("error", "El cuerpo de la peticion no es un JSON valido");
        return ResponseEntity.badRequest().body(cuerpo);
    }
}
