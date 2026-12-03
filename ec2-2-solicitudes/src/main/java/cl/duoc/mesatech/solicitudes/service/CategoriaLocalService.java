package cl.duoc.mesatech.solicitudes.service;

import cl.duoc.mesatech.solicitudes.dto.CategoriaCreadaMensaje;
import cl.duoc.mesatech.solicitudes.model.CategoriaLocal;
import cl.duoc.mesatech.solicitudes.repository.CategoriaLocalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Copia local de categorias (EP2). Idempotente: reprocesar el mismo evento no duplica nada. */
@Service
public class CategoriaLocalService {

    private final CategoriaLocalRepository repository;

    public CategoriaLocalService(CategoriaLocalRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void guardarCategoria(CategoriaCreadaMensaje mensaje) {
        Instant fechaEvento;
        try {
            fechaEvento = Instant.parse(mensaje.getFechaEvento());
        } catch (RuntimeException e) {
            fechaEvento = Instant.now();
        }

        CategoriaLocal local = repository.findById(mensaje.getCategoriaId()).orElse(null);
        if (local != null && mensaje.getEventId().equals(local.getEventId())) {
            return;
        }

        repository.save(CategoriaLocal.builder()
                .categoriaId(mensaje.getCategoriaId())
                .nombre(mensaje.getNombre())
                .eventId(mensaje.getEventId())
                .fechaEvento(fechaEvento)
                .fechaRecepcion(Instant.now())
                .build());
    }

    @Transactional(readOnly = true)
    public List<CategoriaLocal> listar() {
        return repository.findAll();
    }
}
