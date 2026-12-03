package cl.duoc.mesatech.solicitudes.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Topicos de este servicio, cada uno con exactamente 3 particiones, y su topico de rechazos (.dlt)
 * tambien con 3. El broker tiene auto-create desactivado; init-topics.sh los crea igual y aqui se
 * declaran como respaldo (si ya existen no pasa nada).
 */
@Configuration
public class KafkaTopicsConfig {

    @Bean
    public NewTopic solicitudCreada(@Value("${app.kafka.topics.solicitud-creada}") String topic,
                                    @Value("${app.kafka.partitions}") int particiones) {
        return TopicBuilder.name(topic).partitions(particiones).replicas(1).build();
    }

    @Bean
    public NewTopic solicitudCreadaDlt(@Value("${app.kafka.topics.solicitud-creada}") String topic,
                                       @Value("${app.kafka.dlt-suffix}") String sufijo,
                                       @Value("${app.kafka.partitions}") int particiones) {
        return TopicBuilder.name(topic + sufijo).partitions(particiones).replicas(1).build();
    }

    @Bean
    public NewTopic solicitudEstadoCambiado(@Value("${app.kafka.topics.solicitud-estado-cambiado}") String topic,
                                            @Value("${app.kafka.partitions}") int particiones) {
        return TopicBuilder.name(topic).partitions(particiones).replicas(1).build();
    }

    @Bean
    public NewTopic solicitudEstadoCambiadoDlt(@Value("${app.kafka.topics.solicitud-estado-cambiado}") String topic,
                                               @Value("${app.kafka.dlt-suffix}") String sufijo,
                                               @Value("${app.kafka.partitions}") int particiones) {
        return TopicBuilder.name(topic + sufijo).partitions(particiones).replicas(1).build();
    }
}
