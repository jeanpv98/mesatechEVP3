package cl.duoc.mesatech.bff.controller;

import cl.duoc.mesatech.bff.client.CatalogoClient;
import cl.duoc.mesatech.bff.dto.CategoriaRequest;
import cl.duoc.mesatech.bff.dto.PrioridadRequest;
import cl.duoc.mesatech.bff.security.Acceso;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Operaciones del catalogo; son iguales en v1 y v2. */
@RestController
@RequestMapping({"/v1", "/v2"})
public class CatalogoController {

    private final CatalogoClient catalogo;

    public CatalogoController(CatalogoClient catalogo) {
        this.catalogo = catalogo;
    }

    @GetMapping("/prioridades")
    @PreAuthorize(Acceso.LECTURA)
    public List<Map<String, Object>> prioridades() {
        return catalogo.prioridades();
    }

    /** Crea la categoria en el Catalogo; el Catalogo la publica por RabbitMQ hacia Solicitudes. */
    @PostMapping("/categorias")
    @PreAuthorize(Acceso.CATALOGO_ADMIN)
    public ResponseEntity<Map<String, Object>> crearCategoria(@Valid @RequestBody CategoriaRequest request) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("nombre", request.getNombre());
        cuerpo.put("descripcion", request.getDescripcion());
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogo.crearCategoria(cuerpo));
    }

    /** Vuelve a publicar el evento de una categoria (por ejemplo si RabbitMQ no confirmo la primera vez). */
    @PostMapping("/categorias/{id}/reenviar")
    @PreAuthorize(Acceso.CATALOGO_ADMIN)
    public Map<String, Object> reenviarCategoria(@PathVariable Long id) {
        return catalogo.reenviarCategoria(id);
    }

    /** Cambia el nombre de una prioridad. El Catalogo origina el evento Kafka PRIORIDAD_RENOMBRADA. */
    @PatchMapping("/prioridades/{id}")
    @PreAuthorize(Acceso.CATALOGO_ADMIN)
    public Map<String, Object> renombrarPrioridad(@PathVariable Long id, @Valid @RequestBody PrioridadRequest request) {
        return catalogo.renombrarPrioridad(id, Map.of("nombre", request.getNombre()));
    }

    /** Resultado del consumidor Kafka del Catalogo: cambios que requieren revision o son solo de formato. */
    @GetMapping("/catalogo/revisiones-prioridad")
    @PreAuthorize(Acceso.CATALOGO_ADMIN)
    public List<Map<String, Object>> revisiones(@RequestParam(required = false) Long prioridadId) {
        return catalogo.revisiones(prioridadId);
    }
}
