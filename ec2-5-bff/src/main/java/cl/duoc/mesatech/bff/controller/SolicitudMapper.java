package cl.duoc.mesatech.bff.controller;

import cl.duoc.mesatech.bff.client.CatalogoClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Diferencia entre versiones de la API:
 *  v1 -> solicitud basica, solo con identificadores.
 *  v2 -> solicitud enriquecida: objetos categoria y prioridad (datos vigentes del Catalogo)
 *        mas el resultado del seguimiento Kafka (atencion y seguimiento).
 */
@Component
public class SolicitudMapper {

    private static final Logger log = LoggerFactory.getLogger(SolicitudMapper.class);

    private final CatalogoClient catalogo;

    public SolicitudMapper(CatalogoClient catalogo) {
        this.catalogo = catalogo;
    }

    public Map<String, Object> v1(Map<String, Object> s) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("id", s.get("id"));
        r.put("titulo", s.get("titulo"));
        r.put("descripcion", s.get("descripcion"));
        r.put("categoriaId", s.get("categoriaId"));
        r.put("prioridadId", s.get("prioridadId"));
        r.put("estado", s.get("estado"));
        r.put("fechaCreacion", s.get("fechaCreacion"));
        r.put("fechaActualizacion", s.get("fechaActualizacion"));
        return r;
    }

    public List<Map<String, Object>> v1(List<Map<String, Object>> lista) {
        return lista.stream().map(this::v1).toList();
    }

    public List<Map<String, Object>> v2(List<Map<String, Object>> lista) {
        Map<Long, Map<String, Object>> categorias = indexar(() -> catalogo.categorias());
        Map<Long, Map<String, Object>> prioridades = indexar(() -> catalogo.prioridades());
        return lista.stream().map(s -> v2(s, categorias, prioridades)).toList();
    }

    public Map<String, Object> v2(Map<String, Object> s) {
        return v2(List.of(s)).get(0);
    }

    private Map<String, Object> v2(Map<String, Object> s,
                                   Map<Long, Map<String, Object>> categorias,
                                   Map<Long, Map<String, Object>> prioridades) {
        Long categoriaId = numero(s.get("categoriaId"));
        Long prioridadId = numero(s.get("prioridadId"));

        Map<String, Object> categoria = new LinkedHashMap<>();
        categoria.put("id", categoriaId);
        Map<String, Object> cat = categorias.get(categoriaId);
        categoria.put("nombre", cat != null ? cat.get("nombre") : null);

        // nombre y nivel vigentes del Catalogo; si no responde, los guardados al crear la solicitud
        Map<String, Object> prioridad = new LinkedHashMap<>();
        prioridad.put("id", prioridadId);
        Map<String, Object> pri = prioridades.get(prioridadId);
        prioridad.put("nombre", pri != null ? pri.get("nombre") : s.get("prioridadNombre"));
        prioridad.put("nivel", pri != null ? pri.get("nivel") : s.get("prioridadNivel"));

        Map<String, Object> r = new LinkedHashMap<>();
        r.put("id", s.get("id"));
        r.put("titulo", s.get("titulo"));
        r.put("descripcion", s.get("descripcion"));
        r.put("estado", s.get("estado"));
        r.put("categoria", categoria);
        r.put("prioridad", prioridad);
        r.put("atencion", s.get("atencion"));
        r.put("seguimiento", s.get("seguimiento"));
        r.put("usuarioId", s.get("usuarioId"));
        r.put("fechaCreacion", s.get("fechaCreacion"));
        r.put("fechaActualizacion", s.get("fechaActualizacion"));
        return r;
    }

    private Map<Long, Map<String, Object>> indexar(java.util.function.Supplier<List<Map<String, Object>>> fuente) {
        Map<Long, Map<String, Object>> indice = new HashMap<>();
        try {
            for (Map<String, Object> fila : fuente.get()) {
                indice.put(numero(fila.get("id")), fila);
            }
        } catch (RestClientException e) {
            log.warn("No se pudo consultar el Catalogo para enriquecer (v2): {}", e.getClass().getSimpleName());
        }
        return indice;
    }

    static Long numero(Object valor) {
        return valor instanceof Number n ? n.longValue() : null;
    }
}
