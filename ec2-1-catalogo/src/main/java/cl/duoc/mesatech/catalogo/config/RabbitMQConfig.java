package cl.duoc.mesatech.catalogo.config;

import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Convierte los mensajes a JSON. El exchange y la cola NO se declaran aqui:
 * se crean en el panel de RabbitMQ (script init-rabbitmq.sh) y el usuario del
 * publicador solo tiene permiso de escritura sobre el exchange.
 */
@Configuration
public class RabbitMQConfig {

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
