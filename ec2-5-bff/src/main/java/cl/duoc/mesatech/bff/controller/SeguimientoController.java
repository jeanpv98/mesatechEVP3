package cl.duoc.mesatech.bff.controller;

import cl.duoc.mesatech.bff.client.SolicitudesClient;
import cl.duoc.mesatech.bff.security.Acceso;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** Resultado de los consumidores Kafka de Solicitudes, para el operador. Igual en v1 y v2. */
@RestController
@RequestMapping({"/v1", "/v2"})
public class SeguimientoController {

    private final SolicitudesClient solicitudes;

    public SeguimientoController(SolicitudesClient solicitudes) {
        this.solicitudes = solicitudes;
    }

    @GetMapping("/seguimiento/atenciones")
    @PreAuthorize(Acceso.OPERACION)
    public List<Map<String, Object>> atenciones(@RequestParam(required = false) Long solicitudId) {
        return solicitudes.atenciones(solicitudId);
    }

    @GetMapping("/seguimiento/historial")
    @PreAuthorize(Acceso.OPERACION)
    public List<Map<String, Object>> historial(@RequestParam(required = false) Long solicitudId) {
        return solicitudes.historial(solicitudId);
    }
}
