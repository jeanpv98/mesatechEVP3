package cl.duoc.mesatech.solicitudes.controller;

import cl.duoc.mesatech.solicitudes.model.AtencionSolicitud;
import cl.duoc.mesatech.solicitudes.model.HistorialEstado;
import cl.duoc.mesatech.solicitudes.service.SeguimientoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Resultados de los consumidores Kafka (ultimas 100 filas), para el panel del operador. */
@RestController
@RequestMapping("/seguimiento")
public class SeguimientoController {

    private final SeguimientoService service;

    public SeguimientoController(SeguimientoService service) {
        this.service = service;
    }

    @GetMapping("/atenciones")
    public List<AtencionSolicitud> atenciones(@RequestParam(required = false) Long solicitudId) {
        return service.ultimasAtenciones(solicitudId);
    }

    @GetMapping("/historial")
    public List<HistorialEstado> historial(@RequestParam(required = false) Long solicitudId) {
        return service.ultimoHistorial(solicitudId);
    }
}
