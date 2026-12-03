package cl.duoc.mesatech.solicitudes.kafka;

import org.apache.kafka.common.TopicPartition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.ConsumerAwareRecordRecoverer;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.listener.RetryListener;
import org.springframework.kafka.support.converter.StringJacksonJsonMessageConverter;
import org.springframework.messaging.handler.annotation.support.MethodArgumentNotValidException;
import org.springframework.util.backoff.FixedBackOff;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Infraestructura comun de los consumidores:
 *  - conversion JSON -> DTO tipado segun el parametro del listener
 *  - ack despues de procesar cada registro (AckMode.RECORD)
 *  - reintento acotado (fallos transitorios) y envio a <topico>.dlt cuando se agota o el dato es invalido
 */
@Configuration
public class KafkaInfraConfig {

    private static final Pattern EVENT_ID = Pattern.compile("\"eventId\"\\s*:\\s*\"([^\"]+)\"");

    @Bean
    public StringJacksonJsonMessageConverter kafkaRecordConverter() {
        return new StringJacksonJsonMessageConverter();
    }

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(
            KafkaTemplate<String, String> template,
            OperacionLog operacionLog,
            @Value("${app.kafka.retry.max-attempts:3}") long reintentos,
            @Value("${app.kafka.retry.interval-ms:2000}") long intervaloMs,
            @Value("${app.kafka.dlt-suffix:.dlt}") String sufijoDlt) {

        DeadLetterPublishingRecoverer dlt = new DeadLetterPublishingRecoverer(
                template, (registro, error) -> new TopicPartition(registro.topic() + sufijoDlt, registro.partition()));

        ConsumerAwareRecordRecoverer recoverer = (registro, consumer, error) -> {
            MotivoRechazo.Detalle detalle = MotivoRechazo.analizar(error);
            String grupo = null;
            try {
                if (consumer != null) {
                    grupo = consumer.groupMetadata().groupId();
                }
            } catch (RuntimeException ignorado) {
                // el grupo es informativo; no debe impedir el registro del rechazo
            }
            String valor = registro.value() == null ? "" : String.valueOf(registro.value());
            Matcher m = EVENT_ID.matcher(valor);
            String eventId = m.find() ? m.group(1) : null;

            operacionLog.registrar("WARN",
                    "rol", "CONSUMIDOR",
                    "grupo", grupo,
                    "topico", registro.topic(),
                    "particion", registro.partition(),
                    "offset", registro.offset(),
                    "key", registro.key() == null ? null : String.valueOf(registro.key()),
                    "eventId", eventId,
                    "resultado", detalle.resultado(),
                    "campo", detalle.campo(),
                    "motivo", detalle.motivo(),
                    "destino", registro.topic() + sufijoDlt);

            dlt.accept(registro, error);
        };

        DefaultErrorHandler handler = new DefaultErrorHandler(recoverer, new FixedBackOff(intervaloMs, reintentos));
        handler.addNotRetryableExceptions(MethodArgumentNotValidException.class, EventoInvalidoException.class);
        handler.setCommitRecovered(true);
        handler.setRetryListeners(new RetryListener() {
            @Override
            public void failedDelivery(org.apache.kafka.clients.consumer.ConsumerRecord<?, ?> registro,
                                       Exception error, int intento) {
                Throwable raiz = error;
                while (raiz.getCause() != null) {
                    raiz = raiz.getCause();
                }
                operacionLog.registrar("WARN",
                        "rol", "CONSUMIDOR",
                        "topico", registro.topic(),
                        "particion", registro.partition(),
                        "offset", registro.offset(),
                        "key", registro.key() == null ? null : String.valueOf(registro.key()),
                        "resultado", "REINTENTO",
                        "intento", intento,
                        "motivo", raiz.getClass().getSimpleName());
            }
        });
        return handler;
    }

    @Bean(name = "kafkaListenerContainerFactory")
    public ConcurrentKafkaListenerContainerFactory<String, String> kafkaListenerContainerFactory(
            ConsumerFactory<String, String> consumerFactory,
            StringJacksonJsonMessageConverter converter,
            DefaultErrorHandler errorHandler) {

        ConcurrentKafkaListenerContainerFactory<String, String> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        factory.setRecordMessageConverter(converter);
        factory.setCommonErrorHandler(errorHandler);
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.RECORD);
        return factory;
    }
}
