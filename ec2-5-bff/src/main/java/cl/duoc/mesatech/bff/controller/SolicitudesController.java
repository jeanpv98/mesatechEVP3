package cl.duoc.mesatech.bff.controller;

import cl.duoc.mesatech.bff.client.CatalogoClient;
import cl.duoc.mesatech.bff.client.SolicitudesClient;
import cl.duoc.mesatech.bff.dto.CambiarEstadoRequest;
import cl.duoc.mesatech.bff.dto.CrearSolicitudRequest;
import cl.duoc.mesatech.bff.security.Acceso;
import cl.duoc.mesatech.bff.security.UsuarioActual;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class SolicitudesController {

    private final SolicitudesClient solicitudes;
    private final CatalogoClient catalogo;
    private final SolicitudMapper mapper;

    public SolicitudesController(SolicitudesClient solicitudes, CatalogoClient catalogo, SolicitudMapper mapper) {
        this.solicitudes = solicitudes;
        this.catalogo = catalogo;
        this.mapper = mapper;
    }

    // ------------------------------------------------------------------ listados

    @GetMapping("/v1/solicitudes")
    @PreAuthorize(Acceso.LECTURA)
    public List<Map<String, Object>> listarV1(@AuthenticationPrincipal Jwt jwt) {
        return mapper.v1(listado(jwt));
    }

    @GetMapping("/v2/solicitudes")
    @PreAuthorize(Acceso.LECTURA)
    public List<Map<String, Object>> listarV2(@AuthenticationPrincipal Jwt jwt) {
        return mapper.v2(listado(jwt));
    }

    @GetMapping("/v1/solicitudes/{id}")
    @PreAuthorize(Acceso.LECTURA)
    public Map<String, Object> obtenerV1(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return mapper.v1(propia(id, jwt));
    }

    @GetMapping("/v2/solicitudes/{id}")
    @PreAuthorize(Acceso.LECTURA)
    public Map<String, Object> obtenerV2(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return mapper.v2(propia(id, jwt));
    }

    // ------------------------------------------------------------------ crear

    @PostMapping("/v1/solicitudes")
    @PreAuthorize(Acceso.CREAR_SOLICITUD)
    public ResponseEntity<Map<String, Object>> crearV1(@Valid @RequestBody CrearSolicitudRequest request,
                                                       @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.v1(crear(request, jwt)));
    }

    @PostMapping("/v2/solicitudes")
    @PreAuthorize(Acceso.CREAR_SOLICITUD)
    public ResponseEntity<Map<String, Object>> crearV2(@Valid @RequestBody CrearSolicitudRequest request,
                                                       @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.v2(crear(request, jwt)));
    }

    // ------------------------------------------------------------------ cambio de estado

    @PatchMapping("/v1/solicitudes/{id}/estado")
    @PreAuthorize(Acceso.CAMBIAR_ESTADO)
    public Map<String, Object> estadoV1(@PathVariable Long id, @Valid @RequestBody CambiarEstadoRequest request) {
        return mapper.v1(solicitudes.cambiarEstado(id, Map.of("estado", request.getEstado())));
    }

    @PatchMapping("/v2/solicitudes/{id}/estado")
    @PreAuthorize(Acceso.CAMBIAR_ESTADO)
    public Map<String, Object> estadoV2(@PathVariable Long id, @Valid @RequestBody CambiarEstadoRequest request) {
        return mapper.v2(solicitudes.cambiarEstado(id, Map.of("estado", request.getEstado())));
    }

    // ------------------------------------------------------------------ categorias ya sincronizadas

    /** Categorias que ya llegaron a Solicitudes por RabbitMQ (las unicas que se pueden usar al crear). */
    @GetMapping({"/v1/solicitudes/categorias-disponibles", "/v2/solicitudes/categorias-disponibles"})
    @PreAuthorize(Acceso.LECTURA)
    public List<Map<String, Object>> categoriasDisponibles() {
        return solicitudes.categoriasLocales().stream().map(c -> {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("id", c.get("categoriaId"));
            r.put("nombre", c.get("nombre"));
            return r;
        }).toList();
    }

    // ------------------------------------------------------------------ internos

    private List<Map<String, Object>> listado(Jwt jwt) {
        String usuario = UsuarioActual.veTodas(jwt) ? null : UsuarioActual.id(jwt);
        return solicitudes.listar(usuario);
    }

    /** Un Cliente solo puede ver sus propias solicitudes. */
    private Map<String, Object> propia(Long id, Jwt jwt) {
        Map<String, Object> s = solicitudes.obtener(id);
        if (!UsuarioActual.veTodas(jwt) && !UsuarioActual.id(jwt).equals(s.get("usuarioId"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La solicitud pertenece a otro usuario");
        }
        return s;
    }

    private Map<String, Object> crear(CrearSolicitudRequest request, Jwt jwt) {
        // el nombre y nivel de la prioridad se leen del Catalogo (fuente de verdad), no del cliente
        Map<String, Object> prioridad = catalogo.prioridad(request.getPrioridadId());

        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("titulo", request.getTitulo());
        cuerpo.put("descripcion", request.getDescripcion());
        cuerpo.put("categoriaId", request.getCategoriaId());
        cuerpo.put("prioridadId", request.getPrioridadId());
        cuerpo.put("prioridadNombre", prioridad.get("nombre"));
        cuerpo.put("prioridadNivel", prioridad.get("nivel"));
        cuerpo.put("usuarioId", UsuarioActual.id(jwt));
        return solicitudes.crear(cuerpo);
    }
}
