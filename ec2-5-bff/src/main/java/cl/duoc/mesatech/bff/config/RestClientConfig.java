package cl.duoc.mesatech.bff.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

/** Clientes HTTP hacia los microservicios. Reenvian el mismo Bearer token recibido del front. */
@Configuration
public class RestClientConfig {

    private static ClientHttpRequestInterceptor reenviarToken() {
        return (request, body, execution) -> {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth instanceof JwtAuthenticationToken jwt) {
                request.getHeaders().set(HttpHeaders.AUTHORIZATION, "Bearer " + jwt.getToken().getTokenValue());
            }
            return execution.execute(request, body);
        };
    }

    private static RestClient construir(String baseUrl) {
        HttpClient http = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(15));

        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .requestInterceptor(reenviarToken())
                .build();
    }

    @Bean
    @Qualifier("catalogoRestClient")
    public RestClient catalogoRestClient(@Value("${app.services.catalogo-url}") String url) {
        return construir(url);
    }

    @Bean
    @Qualifier("solicitudesRestClient")
    public RestClient solicitudesRestClient(@Value("${app.services.solicitudes-url}") String url) {
        return construir(url);
    }
}
