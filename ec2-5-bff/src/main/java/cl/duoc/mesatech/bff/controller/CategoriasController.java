package cl.duoc.mesatech.bff.controller;

import cl.duoc.mesatech.bff.client.CatalogoClient;
import cl.duoc.mesatech.bff.client.SolicitudesClient;
import cl.duoc.mesatech.bff.security.Acceso;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class CategoriasController {

    private static final Logger log = LoggerFactory.getLogger(CategoriasController.class);

    private final CatalogoClient catalogo;
    private final SolicitudesClient solicitudes;

    public CategoriasController(CatalogoClient catalogo, SolicitudesClient solicitudes) {
        this.catalogo = catalogo;
        this.solicitudes = solicitudes;
    }

    /** v1: categorias tal como las guarda el Catalogo. */
    @GetMapping("/v1/categorias")
    @PreAuthorize(Acceso.LECTURA)
    public List<Map<String, Object>> listarV1() {
        return catalogo.categorias();
    }

    /**
     * v2: ademas indica si cada categoria ya llego a Solicitudes por RabbitMQ
     * (sincronizada = true) o sigue pendiente.
     */
    @GetMapping("/v2/categorias")
    @PreAuthorize(Acceso.LECTURA)
    public List<Map<String, Object>> listarV2() {
        Map<Long, Object> recibidas = new HashMap<>();
        try {
            for (Map<String, Object> local : solicitudes.categoriasLocales()) {
                recibidas.put(SolicitudMapper.numero(local.get("categoriaId")), local.get("fechaRecepcion"));
            }
        } catch (RestClientException e) {
            log.warn("No se pudo consultar las categorias locales de Solicitudes: {}", e.getClass().getSimpleName());
        }

        return catalogo.categorias().stream().map(c -> {
            Map<String, Object> r = new LinkedHashMap<>(c);
            Long id = SolicitudMapper.numero(c.get("id"));
            r.put("sincronizada", recibidas.containsKey(id));
            r.put("fechaRecepcion", recibidas.get(id));
            return r;
        }).toList();
    }
}
