package cl.duoc.mesatech.solicitudes.service;

import cl.duoc.mesatech.solicitudes.dto.EstadoCambiadoEvento;
import cl.duoc.mesatech.solicitudes.dto.SolicitudCreadaEvento;
import cl.duoc.mesatech.solicitudes.model.AtencionSolicitud;
import cl.duoc.mesatech.solicitudes.model.HistorialEstado;
import cl.duoc.mesatech.solicitudes.repository.AtencionSolicitudRepository;
import cl.duoc.mesatech.solicitudes.repository.HistorialEstadoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Reglas de negocio de los consumidores Kafka de este servicio. Cada metodo guarda en el RDS de
 * Solicitudes y es idempotente por eventId (un evento repetido no genera una segunda fila).
 *
 *  solicitud.creada         -> nivel de prioridad >= umbral  : PREFERENTE, si no NORMAL
 *  solicitud.estado-cambiado -> estado nuevo RESUELTA/CERRADA : SALIO_DE_ATENCION, si no EN_SEGUIMIENTO
 */
@Service
public class SeguimientoService {

    public static final String PREFERENTE = "PREFERENTE";
    public static final String NORMAL = "NORMAL";
    public static final String EN_SEGUIMIENTO = "EN_SEGUIMIENTO";
    public static final String SALIO_DE_ATENCION = "SALIO_DE_ATENCION";

    /** Metadatos del registro Kafka que se guardan junto al resultado (trazabilidad). */
    public record Origen(String topic, int particion, long offset, String key) {
    }

    public record Resultado(String decision, boolean duplicado) {
    }

    private final AtencionSolicitudRepository atenciones;
    private final HistorialEstadoRepository historial;
    private final int nivelPreferente;

    public SeguimientoService(AtencionSolicitudRepository atenciones,
                              HistorialEstadoRepository historial,
                              @Value("${app.atencion.nivel-preferente}") int nivelPreferente) {
        this.atenciones = atenciones;
        this.historial = historial;
        this.nivelPreferente = nivelPreferente;
    }

    // ---------- reglas puras (se prueban sin base de datos) ----------

    public static String decidirAtencion(int prioridadNivel, int nivelPreferente) {
        return prioridadNivel >= nivelPreferente ? PREFERENTE : NORMAL;
    }

    public static String decidirSeguimiento(String estadoNuevo) {
        return ("RESUELTA".equals(estadoNuevo) || "CERRADA".equals(estadoNuevo))
                ? SALIO_DE_ATENCION
                : EN_SEGUIMIENTO;
    }

    // ---------- casos de uso ----------

    @Transactional
    public Resultado registrarCreada(SolicitudCreadaEvento evento, Origen origen) {
        if (atenciones.existsByEventId(evento.getEventId())) {
            return new Resultado("DUPLICADO", true);
        }
        String decision = decidirAtencion(evento.getPrioridadNivel(), nivelPreferente);

        atenciones.saveAndFlush(AtencionSolicitud.builder()
                .eventId(evento.getEventId())
                .solicitudId(evento.getSolicitudId())
                .categoriaId(evento.getCategoriaId())
                .prioridadId(evento.getPrioridadId())
                .prioridadNombre(evento.getPrioridadNombre())
                .prioridadNivel(evento.getPrioridadNivel())
                .decision(decision)
                .kafkaTopic(origen.topic())
                .kafkaPartition(origen.particion())
                .kafkaOffset(origen.offset())
                .kafkaKey(origen.key())
                .fechaOperacion(evento.getFechaOperacion())
                .fechaProcesamiento(Instant.now())
                .build());
        return new Resultado(decision, false);
    }

    @Transactional
    public Resultado registrarEstado(EstadoCambiadoEvento evento, Origen origen) {
        if (historial.existsByEventId(evento.getEventId())) {
            return new Resultado("DUPLICADO", true);
        }
        String decision = decidirSeguimiento(evento.getEstadoNuevo());

        historial.saveAndFlush(HistorialEstado.builder()
                .eventId(evento.getEventId())
                .solicitudId(evento.getSolicitudId())
                .estadoAnterior(evento.getEstadoAnterior())
                .estadoNuevo(evento.getEstadoNuevo())
                .decision(decision)
                .kafkaTopic(origen.topic())
                .kafkaPartition(origen.particion())
                .kafkaOffset(origen.offset())
                .kafkaKey(origen.key())
                .fechaOperacion(evento.getFechaOperacion())
                .fechaProcesamiento(Instant.now())
                .build());
        return new Resultado(decision, false);
    }

    // ---------- consultas para el panel de operacion ----------

    @Transactional(readOnly = true)
    public List<AtencionSolicitud> ultimasAtenciones(Long solicitudId) {
        return solicitudId == null
                ? atenciones.findTop100ByOrderByIdDesc()
                : atenciones.findTop100BySolicitudIdOrderByIdDesc(solicitudId);
    }

    @Transactional(readOnly = true)
    public List<HistorialEstado> ultimoHistorial(Long solicitudId) {
        return solicitudId == null
                ? historial.findTop100ByOrderByIdDesc()
                : historial.findTop100BySolicitudIdOrderByIdDesc(solicitudId);
    }
}
