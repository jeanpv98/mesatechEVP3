package cl.duoc.mesatech.solicitudes.controller;

import cl.duoc.mesatech.solicitudes.dto.EstadoRequest;
import cl.duoc.mesatech.solicitudes.dto.SolicitudRequest;
import cl.duoc.mesatech.solicitudes.dto.SolicitudResponse;
import cl.duoc.mesatech.solicitudes.kafka.PublicacionEventoException;
import cl.duoc.mesatech.solicitudes.model.Solicitud;
import cl.duoc.mesatech.solicitudes.publisher.SolicitudPublisher;
import cl.duoc.mesatech.solicitudes.service.SolicitudAssembler;
import cl.duoc.mesatech.solicitudes.service.SolicitudService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/solicitudes")
public class SolicitudController {

    private final SolicitudService service;
    private final SolicitudPublisher publisher;
    private final SolicitudAssembler assembler;

    public SolicitudController(SolicitudService service, SolicitudPublisher publisher, SolicitudAssembler assembler) {
        this.service = service;
        this.publisher = publisher;
        this.assembler = assembler;
    }

    @GetMapping
    public List<SolicitudResponse> listar(@RequestParam(required = false) String usuarioId) {
        return assembler.armar(service.listar(usuarioId));
    }

    @GetMapping("/{id}")
    public SolicitudResponse obtener(@PathVariable Long id) {
        return assembler.armar(service.obtener(id));
    }

    /** 1) guarda en el RDS  2) publica SOLICITUD_CREADA en Kafka y espera la confirmacion  3) 201 o 502. */
    @PostMapping
    public ResponseEntity<SolicitudResponse> crear(@Valid @RequestBody SolicitudRequest request) {
        Solicitud solicitud = service.crear(request);
        try {
            publisher.publicarCreada(solicitud);
        } catch (PublicacionEventoException e) {
            throw e.con("solicitudId", solicitud.getId());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(assembler.armar(solicitud));
    }

    /** 1) valida y guarda el cambio  2) publica ESTADO_CAMBIADO (anterior y nuevo)  3) 200 o 502. */
    @PatchMapping("/{id}/estado")
    public SolicitudResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest request) {
        var cambio = service.cambiarEstado(id, request.getEstado());
        try {
            publisher.publicarEstado(cambio.solicitud(), cambio.estadoAnterior());
        } catch (PublicacionEventoException e) {
            throw e.con("solicitudId", id)
                    .con("estadoAnterior", cambio.estadoAnterior().name())
                    .con("estadoNuevo", cambio.solicitud().getEstado().name());
        }
        return assembler.armar(cambio.solicitud());
    }
}
