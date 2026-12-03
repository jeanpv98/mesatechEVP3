package cl.duoc.mesatech.catalogo.service;

import cl.duoc.mesatech.catalogo.dto.PrioridadRenombradaEvento;
import cl.duoc.mesatech.catalogo.model.RevisionPrioridad;
import cl.duoc.mesatech.catalogo.repository.RevisionPrioridadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

/**
 * Regla de negocio del topico prioridad.renombrada:
 *  - si el nombre nuevo es igual al anterior ignorando mayusculas y espacios -> CORRECCION_FORMATO
 *  - en cualquier otro caso (incluye tildes y letras distintas)               -> REQUIERE_REVISION
 */
@Service
public class RevisionPrioridadService {

    public static final String REQUIERE_REVISION = "REQUIERE_REVISION";
    public static final String CORRECCION_FORMATO = "CORRECCION_FORMATO";

    public record Resultado(String decision, boolean duplicado) {
    }

    private final RevisionPrioridadRepository repository;

    public RevisionPrioridadService(RevisionPrioridadRepository repository) {
        this.repository = repository;
    }

    /** Regla pura (sin acceso a datos) para poder probarla de forma aislada. */
    public static String decidir(String nombreAnterior, String nombreNuevo) {
        return normalizar(nombreAnterior).equals(normalizar(nombreNuevo))
                ? CORRECCION_FORMATO
                : REQUIERE_REVISION;
    }

    static String normalizar(String texto) {
        return texto.replaceAll("\\s+", "").toLowerCase(Locale.ROOT);
    }

    @Transactional
    public Resultado registrar(PrioridadRenombradaEvento evento, String topic, int particion,
                               long offset, String key) {
        if (repository.existsByEventId(evento.getEventId())) {
            return new Resultado("DUPLICADO", true);
        }

        String decision = decidir(evento.getNombreAnterior(), evento.getNombreNuevo());

        repository.saveAndFlush(RevisionPrioridad.builder()
                .eventId(evento.getEventId())
                .prioridadId(evento.getPrioridadId())
                .nombreAnterior(evento.getNombreAnterior())
                .nombreNuevo(evento.getNombreNuevo())
                .decision(decision)
                .kafkaTopic(topic)
                .kafkaPartition(particion)
                .kafkaOffset(offset)
                .kafkaKey(key)
                .fechaOperacion(evento.getFechaOperacion())
                .fechaProcesamiento(Instant.now())
                .build());

        return new Resultado(decision, false);
    }

    @Transactional(readOnly = true)
    public List<RevisionPrioridad> ultimas(Long prioridadId) {
        return prioridadId == null
                ? repository.findTop100ByOrderByIdDesc()
                : repository.findTop100ByPrioridadIdOrderByIdDesc(prioridadId);
    }
}
