package cl.duoc.mesatech.solicitudes.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Registro operativo en formato JSON Lines (una linea = un registro).
 * Se escribe en logs/operacion.jsonl (logger "operacion", ver logback-spring.xml).
 * Nunca recibe tokens, contrasenas ni datos personales: solo datos tecnicos del evento.
 */
@Component
public class OperacionLog {

    private static final Logger OPERACION = LoggerFactory.getLogger("operacion");

    private final JsonMapper jsonMapper;
    private final String servicio;

    public OperacionLog(JsonMapper jsonMapper,
                        @Value("${spring.application.name}") String servicio) {
        this.jsonMapper = jsonMapper;
        this.servicio = servicio;
    }

    /**
     * @param nivel INFO, WARN o ERROR
     * @param pares pares clave, valor, clave, valor... (se omiten los valores nulos)
     */
    public void registrar(String nivel, Object... pares) {
        Map<String, Object> registro = new LinkedHashMap<>();
        registro.put("fecha", Instant.now().toString());
        registro.put("nivel", nivel);
        registro.put("servicio", servicio);
        registro.put("hilo", Thread.currentThread().getName());
        for (int i = 0; i + 1 < pares.length; i += 2) {
            if (pares[i + 1] != null) {
                registro.put(String.valueOf(pares[i]), pares[i + 1]);
            }
        }

        String linea;
        try {
            linea = jsonMapper.writeValueAsString(registro);
        } catch (RuntimeException e) {
            linea = "{\"fecha\":\"" + Instant.now() + "\",\"nivel\":\"ERROR\",\"servicio\":\""
                    + servicio + "\",\"resultado\":\"ERROR_AL_REGISTRAR\"}";
        }

        switch (nivel) {
            case "ERROR" -> OPERACION.error(linea);
            case "WARN" -> OPERACION.warn(linea);
            default -> OPERACION.info(linea);
        }
    }
}
