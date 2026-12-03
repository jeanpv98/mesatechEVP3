package cl.duoc.mesatech.catalogo.service;

import cl.duoc.mesatech.catalogo.dto.CategoriaRequest;
import cl.duoc.mesatech.catalogo.exception.ConflictoException;
import cl.duoc.mesatech.catalogo.exception.RecursoNoEncontradoException;
import cl.duoc.mesatech.catalogo.model.Categoria;
import cl.duoc.mesatech.catalogo.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/** Solo persistencia. La publicacion del evento la hace el controller despues del commit. */
@Service
public class CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Categoria crear(CategoriaRequest request) {
        String nombre = request.getNombre().trim();
        if (repository.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictoException("Ya existe una categoria llamada '" + nombre + "'");
        }
        return repository.save(Categoria.builder()
                .nombre(nombre)
                .descripcion(request.getDescripcion())
                .fechaCreacion(Instant.now())
                .build());
    }

    @Transactional(readOnly = true)
    public List<Categoria> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Categoria obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoria " + id + " no existe"));
    }
}
