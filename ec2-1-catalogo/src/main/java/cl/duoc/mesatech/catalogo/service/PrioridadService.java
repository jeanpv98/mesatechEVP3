package cl.duoc.mesatech.catalogo.service;

import cl.duoc.mesatech.catalogo.exception.ConflictoException;
import cl.duoc.mesatech.catalogo.exception.RecursoNoEncontradoException;
import cl.duoc.mesatech.catalogo.model.Prioridad;
import cl.duoc.mesatech.catalogo.repository.PrioridadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PrioridadService {

    /** Resultado del cambio: la prioridad ya guardada y el nombre que tenia antes. */
    public record CambioNombre(Prioridad prioridad, String nombreAnterior) {
    }

    private final PrioridadRepository repository;

    public PrioridadService(PrioridadRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Prioridad> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Prioridad obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Prioridad " + id + " no existe"));
    }

    /**
     * Cambia el nombre tal como llega (no se recorta): una diferencia solo de mayusculas o
     * espacios debe poder registrarse despues como correccion de formato.
     */
    @Transactional
    public CambioNombre renombrar(Long id, String nombreNuevo) {
        Prioridad prioridad = obtener(id);
        String anterior = prioridad.getNombre();

        if (anterior.equals(nombreNuevo)) {
            throw new ConflictoException("El nombre nuevo es identico al actual");
        }
        if (repository.existsByNombreIgnoreCaseAndIdNot(nombreNuevo.trim(), id)) {
            throw new ConflictoException("Ya existe otra prioridad con ese nombre");
        }

        prioridad.setNombre(nombreNuevo);
        repository.save(prioridad);
        return new CambioNombre(prioridad, anterior);
    }
}
