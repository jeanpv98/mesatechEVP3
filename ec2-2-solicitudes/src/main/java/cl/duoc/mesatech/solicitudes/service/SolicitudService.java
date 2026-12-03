package cl.duoc.mesatech.solicitudes.service;

import cl.duoc.mesatech.solicitudes.dto.SolicitudRequest;
import cl.duoc.mesatech.solicitudes.exception.RecursoNoEncontradoException;
import cl.duoc.mesatech.solicitudes.exception.ReglaNegocioException;
import cl.duoc.mesatech.solicitudes.model.EstadoSolicitud;
import cl.duoc.mesatech.solicitudes.model.Solicitud;
import cl.duoc.mesatech.solicitudes.repository.CategoriaLocalRepository;
import cl.duoc.mesatech.solicitudes.repository.SolicitudRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/** Solo persistencia y reglas de dominio. La publicacion del evento la hace el controller. */
@Service
public class SolicitudService {

    /** Resultado de un cambio de estado: la solicitud ya guardada y el estado que tenia antes. */
    public record CambioEstado(Solicitud solicitud, EstadoSolicitud estadoAnterior) {
    }

    private final SolicitudRepository solicitudes;
    private final CategoriaLocalRepository categoriasLocales;

    public SolicitudService(SolicitudRepository solicitudes, CategoriaLocalRepository categoriasLocales) {
        this.solicitudes = solicitudes;
        this.categoriasLocales = categoriasLocales;
    }

    @Transactional
    public Solicitud crear(SolicitudRequest request) {
        if (!categoriasLocales.existsById(request.getCategoriaId())) {
            throw new ReglaNegocioException("La categoria " + request.getCategoriaId()
                    + " aun no esta disponible en Solicitudes (no llego por RabbitMQ)");
        }
        Instant ahora = Instant.now();
        return solicitudes.save(Solicitud.builder()
                .titulo(request.getTitulo().trim())
                .descripcion(request.getDescripcion().trim())
                .categoriaId(request.getCategoriaId())
                .prioridadId(request.getPrioridadId())
                .prioridadNombre(request.getPrioridadNombre())
                .prioridadNivel(request.getPrioridadNivel())
                .estado(EstadoSolicitud.CREADA)
                .usuarioId(request.getUsuarioId())
                .fechaCreacion(ahora)
                .fechaActualizacion(ahora)
                .build());
    }

    @Transactional
    public CambioEstado cambiarEstado(Long id, EstadoSolicitud nuevo) {
        Solicitud solicitud = obtener(id);
        EstadoSolicitud actual = solicitud.getEstado();

        if (nuevo == EstadoSolicitud.RESUELTA && actual != EstadoSolicitud.EN_PROCESO) {
            throw new ReglaNegocioException("Una solicitud solo puede pasar a RESUELTA si se encuentra EN_PROCESO");
        }
        if (!actual.puedePasarA(nuevo)) {
            throw new ReglaNegocioException("Transición de estado no permitida: " + actual + " -> " + nuevo);
        }

        solicitud.setEstado(nuevo);
        solicitud.setFechaActualizacion(Instant.now());
        solicitudes.save(solicitud);
        return new CambioEstado(solicitud, actual);
    }

    @Transactional(readOnly = true)
    public Solicitud obtener(Long id) {
        return solicitudes.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Solicitud " + id + " no existe"));
    }

    @Transactional(readOnly = true)
    public List<Solicitud> listar(String usuarioId) {
        return (usuarioId == null || usuarioId.isBlank())
                ? solicitudes.findAllByOrderByIdDesc()
                : solicitudes.findByUsuarioIdOrderByIdDesc(usuarioId);
    }
}
