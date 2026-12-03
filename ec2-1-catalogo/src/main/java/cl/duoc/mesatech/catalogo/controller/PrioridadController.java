package cl.duoc.mesatech.catalogo.controller;

import cl.duoc.mesatech.catalogo.dto.PrioridadRequest;
import cl.duoc.mesatech.catalogo.kafka.PublicacionEventoException;
import cl.duoc.mesatech.catalogo.model.Prioridad;
import cl.duoc.mesatech.catalogo.publisher.PrioridadPublisher;
import cl.duoc.mesatech.catalogo.service.PrioridadService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/prioridades")
public class PrioridadController {

    private final PrioridadService service;
    private final PrioridadPublisher publisher;

    public PrioridadController(PrioridadService service, PrioridadPublisher publisher) {
        this.service = service;
        this.publisher = publisher;
    }

    @GetMapping
    public List<Prioridad> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Prioridad obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    /** Cambia el nombre y origina el evento Kafka PRIORIDAD_RENOMBRADA (key = id de la prioridad). */
    @PatchMapping("/{id}")
    public Map<String, Object> renombrar(@PathVariable Long id, @Valid @RequestBody PrioridadRequest request) {
        PrioridadService.CambioNombre cambio = service.renombrar(id, request.getNombre());

        String eventId;
        try {
            eventId = publisher.publicarRenombrada(cambio.prioridad(), cambio.nombreAnterior());
        } catch (PublicacionEventoException e) {
            throw e.con("prioridadId", id);
        }

        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("prioridad", cambio.prioridad());
        cuerpo.put("nombreAnterior", cambio.nombreAnterior());
        cuerpo.put("eventId", eventId);
        cuerpo.put("estadoPublicacion", "CONFIRMADO");
        return cuerpo;
    }
}
