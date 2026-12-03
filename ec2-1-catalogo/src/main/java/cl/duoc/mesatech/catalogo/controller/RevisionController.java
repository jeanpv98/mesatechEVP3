package cl.duoc.mesatech.catalogo.controller;

import cl.duoc.mesatech.catalogo.model.RevisionPrioridad;
import cl.duoc.mesatech.catalogo.service.RevisionPrioridadService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Resultado del consumidor Kafka: revisiones de nombres de prioridad (ultimas 100). */
@RestController
@RequestMapping("/revisiones-prioridad")
public class RevisionController {

    private final RevisionPrioridadService service;

    public RevisionController(RevisionPrioridadService service) {
        this.service = service;
    }

    @GetMapping
    public List<RevisionPrioridad> listar(@RequestParam(required = false) Long prioridadId) {
        return service.ultimas(prioridadId);
    }
}
