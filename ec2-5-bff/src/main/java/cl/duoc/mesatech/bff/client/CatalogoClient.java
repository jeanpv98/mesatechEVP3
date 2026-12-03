package cl.duoc.mesatech.bff.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/** Llamadas a ms-catalogo. Los errores del microservicio (4xx/5xx) se propagan tal cual al front. */
@Component
public class CatalogoClient {

    private static final ParameterizedTypeReference<List<Map<String, Object>>> LISTA = new ParameterizedTypeReference<>() {
    };
    private static final ParameterizedTypeReference<Map<String, Object>> MAPA = new ParameterizedTypeReference<>() {
    };

    private final RestClient client;

    public CatalogoClient(@Qualifier("catalogoRestClient") RestClient client) {
        this.client = client;
    }

    public List<Map<String, Object>> categorias() {
        return client.get().uri("/categorias").retrieve().body(LISTA);
    }

    public Map<String, Object> crearCategoria(Map<String, Object> cuerpo) {
        return client.post().uri("/categorias").body(cuerpo).retrieve().body(MAPA);
    }

    public Map<String, Object> reenviarCategoria(Long id) {
        return client.post().uri("/categorias/{id}/reenviar", id).retrieve().body(MAPA);
    }

    public List<Map<String, Object>> prioridades() {
        return client.get().uri("/prioridades").retrieve().body(LISTA);
    }

    public Map<String, Object> prioridad(Long id) {
        return client.get().uri("/prioridades/{id}", id).retrieve().body(MAPA);
    }

    public Map<String, Object> renombrarPrioridad(Long id, Map<String, Object> cuerpo) {
        return client.patch().uri("/prioridades/{id}", id).body(cuerpo).retrieve().body(MAPA);
    }

    public List<Map<String, Object>> revisiones(Long prioridadId) {
        return client.get()
                .uri(b -> b.path("/revisiones-prioridad").queryParamIfPresent("prioridadId",
                        java.util.Optional.ofNullable(prioridadId)).build())
                .retrieve().body(LISTA);
    }
}
