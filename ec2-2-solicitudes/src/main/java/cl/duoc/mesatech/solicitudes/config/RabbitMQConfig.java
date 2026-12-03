package cl.duoc.mesatech.solicitudes.config;

import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Convierte los mensajes a JSON. El exchange y la cola NO se declaran aqui (se crean con init-rabbitmq.sh);
 * el usuario consumidor solo tiene permiso de lectura sobre la cola y no puede configurar nada.
 */
@Configuration
public class RabbitMQConfig {

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
