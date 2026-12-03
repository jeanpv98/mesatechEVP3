package cl.duoc.mesatech.solicitudes.kafka;

import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Productor Kafka comun. Serializa el evento a JSON, lo envia con la key indicada y
 * espera la confirmacion del broker (acks=all). Registra el envio confirmado o el fallo.
 */
@Component
public class KafkaEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;
    private final OperacionLog operacionLog;
    private final long timeoutSegundos;

    public KafkaEventPublisher(KafkaTemplate<String, String> kafkaTemplate,
                               JsonMapper jsonMapper,
                               OperacionLog operacionLog,
                               @Value("${app.kafka.send-timeout-seconds:10}") long timeoutSegundos) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
        this.operacionLog = operacionLog;
        this.timeoutSegundos = timeoutSegundos;
    }

    public void publicar(String topic, String key, String eventId, Object evento) {
        String json;
        try {
            json = jsonMapper.writeValueAsString(evento);
        } catch (RuntimeException e) {
            registrarFallo(topic, key, eventId, "No se pudo serializar el evento");
            throw new PublicacionEventoException("No se pudo serializar el evento", e)
                    .con("eventId", eventId).con("estadoPublicacion", "NO_CONFIRMADO");
        }

        try {
            SendResult<String, String> resultado =
                    kafkaTemplate.send(topic, key, json).get(timeoutSegundos, TimeUnit.SECONDS);
            RecordMetadata meta = resultado.getRecordMetadata();

            operacionLog.registrar("INFO",
                    "rol", "PRODUCTOR",
                    "topico", topic,
                    "particion", meta.partition(),
                    "offset", meta.offset(),
                    "key", key,
                    "eventId", eventId,
                    "resultado", "ENVIO_CONFIRMADO");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            registrarFallo(topic, key, eventId, "Envio interrumpido");
            throw new PublicacionEventoException("Envio a Kafka interrumpido", e)
                    .con("eventId", eventId).con("estadoPublicacion", "NO_CONFIRMADO");
        } catch (ExecutionException | TimeoutException | RuntimeException e) {
            Throwable causa = (e instanceof ExecutionException && e.getCause() != null) ? e.getCause() : e;
            registrarFallo(topic, key, eventId, causa.getClass().getSimpleName());
            throw new PublicacionEventoException(
                    "El dato se guardo, pero Kafka no confirmo la publicacion del evento", causa)
                    .con("eventId", eventId).con("estadoPublicacion", "NO_CONFIRMADO");
        }
    }

    private void registrarFallo(String topic, String key, String eventId, String motivo) {
        operacionLog.registrar("ERROR",
                "rol", "PRODUCTOR",
                "topico", topic,
                "key", key,
                "eventId", eventId,
                "resultado", "ENVIO_FALLIDO",
                "motivo", motivo);
    }
}
