package cl.duoc.mesatech.catalogo.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Topicos de este servicio con exactamente 3 particiones (el broker tiene auto-create desactivado;
 * el script init-topics.sh del EC2 Kafka los crea igual. Si ya existen no pasa nada).
 */
@Configuration
public class KafkaTopicsConfig {

    @Bean
    public NewTopic prioridadRenombrada(@Value("${app.kafka.topics.prioridad-renombrada}") String topic,
                                        @Value("${app.kafka.partitions}") int particiones) {
        return TopicBuilder.name(topic).partitions(particiones).replicas(1).build();
    }

    @Bean
    public NewTopic prioridadRenombradaDlt(@Value("${app.kafka.topics.prioridad-renombrada}") String topic,
                                           @Value("${app.kafka.dlt-suffix}") String sufijo,
                                           @Value("${app.kafka.partitions}") int particiones) {
        return TopicBuilder.name(topic + sufijo).partitions(particiones).replicas(1).build();
    }
}
