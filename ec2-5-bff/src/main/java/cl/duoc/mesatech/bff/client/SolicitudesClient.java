package cl.duoc.mesatech.bff.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Llamadas a ms-solicitudes. Los errores del microservicio (4xx/5xx) se propagan tal cual al front. */
@Component
public class SolicitudesClient {

    private static final ParameterizedTypeReference<List<Map<String, Object>>> LISTA = new ParameterizedTypeReference<>() {
    };
    private static final ParameterizedTypeReference<Map<String, Object>> MAPA = new ParameterizedTypeReference<>() {
    };

    private final RestClient client;

    public SolicitudesClient(@Qualifier("solicitudesRestClient") RestClient client) {
        this.client = client;
    }

    public List<Map<String, Object>> listar(String usuarioId) {
        return client.get()
                .uri(b -> b.path("/solicitudes").queryParamIfPresent("usuarioId", Optional.ofNullable(usuarioId)).build())
                .retrieve().body(LISTA);
    }

    public Map<String, Object> obtener(Long id) {
        return client.get().uri("/solicitudes/{id}", id).retrieve().body(MAPA);
    }

    public Map<String, Object> crear(Map<String, Object> cuerpo) {
        return client.post().uri("/solicitudes").body(cuerpo).retrieve().body(MAPA);
    }

    public Map<String, Object> cambiarEstado(Long id, Map<String, Object> cuerpo) {
        return client.patch().uri("/solicitudes/{id}/estado", id).body(cuerpo).retrieve().body(MAPA);
    }

    public List<Map<String, Object>> categoriasLocales() {
        return client.get().uri("/categorias-locales").retrieve().body(LISTA);
    }

    public List<Map<String, Object>> atenciones(Long solicitudId) {
        return client.get()
                .uri(b -> b.path("/seguimiento/atenciones").queryParamIfPresent("solicitudId", Optional.ofNullable(solicitudId)).build())
                .retrieve().body(LISTA);
    }

    public List<Map<String, Object>> historial(Long solicitudId) {
        return client.get()
                .uri(b -> b.path("/seguimiento/historial").queryParamIfPresent("solicitudId", Optional.ofNullable(solicitudId)).build())
                .retrieve().body(LISTA);
    }
}
