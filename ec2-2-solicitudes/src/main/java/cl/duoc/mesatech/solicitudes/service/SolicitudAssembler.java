package cl.duoc.mesatech.solicitudes.service;

import cl.duoc.mesatech.solicitudes.dto.SolicitudResponse;
import cl.duoc.mesatech.solicitudes.model.AtencionSolicitud;
import cl.duoc.mesatech.solicitudes.model.HistorialEstado;
import cl.duoc.mesatech.solicitudes.model.Solicitud;
import cl.duoc.mesatech.solicitudes.repository.AtencionSolicitudRepository;
import cl.duoc.mesatech.solicitudes.repository.HistorialEstadoRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Arma la respuesta de solicitudes con la decision de atencion y de seguimiento mas reciente. */
@Component
public class SolicitudAssembler {

    private final AtencionSolicitudRepository atenciones;
    private final HistorialEstadoRepository historial;

    public SolicitudAssembler(AtencionSolicitudRepository atenciones, HistorialEstadoRepository historial) {
        this.atenciones = atenciones;
        this.historial = historial;
    }

    @Transactional(readOnly = true)
    public List<SolicitudResponse> armar(List<Solicitud> solicitudes) {
        if (solicitudes.isEmpty()) {
            return List.of();
        }
        List<Long> ids = solicitudes.stream().map(Solicitud::getId).toList();

        // ordenados por id ascendente: el ultimo valor de cada solicitud es el mas reciente
        Map<Long, String> atencion = new HashMap<>();
        for (AtencionSolicitud a : atenciones.findBySolicitudIdInOrderByIdAsc(ids)) {
            atencion.put(a.getSolicitudId(), a.getDecision());
        }
        Map<Long, String> seguimiento = new HashMap<>();
        for (HistorialEstado h : historial.findBySolicitudIdInOrderByIdAsc(ids)) {
            seguimiento.put(h.getSolicitudId(), h.getDecision());
        }

        return solicitudes.stream()
                .map(s -> SolicitudResponse.builder()
                        .id(s.getId())
                        .titulo(s.getTitulo())
                        .descripcion(s.getDescripcion())
                        .categoriaId(s.getCategoriaId())
                        .prioridadId(s.getPrioridadId())
                        .prioridadNombre(s.getPrioridadNombre())
                        .prioridadNivel(s.getPrioridadNivel())
                        .estado(s.getEstado().name())
                        .usuarioId(s.getUsuarioId())
                        .fechaCreacion(s.getFechaCreacion())
                        .fechaActualizacion(s.getFechaActualizacion())
                        .atencion(atencion.get(s.getId()))
                        .seguimiento(seguimiento.get(s.getId()))
                        .build())
                .toList();
    }

    public SolicitudResponse armar(Solicitud solicitud) {
        return armar(List.of(solicitud)).get(0);
    }
}
