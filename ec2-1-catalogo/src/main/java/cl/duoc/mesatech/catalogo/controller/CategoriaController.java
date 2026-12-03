package cl.duoc.mesatech.catalogo.controller;

import cl.duoc.mesatech.catalogo.dto.CategoriaCreadaMensaje;
import cl.duoc.mesatech.catalogo.dto.CategoriaRequest;
import cl.duoc.mesatech.catalogo.kafka.PublicacionEventoException;
import cl.duoc.mesatech.catalogo.model.Categoria;
import cl.duoc.mesatech.catalogo.publisher.CategoriaPublisher;
import cl.duoc.mesatech.catalogo.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.amqp.AmqpException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService service;
    private final CategoriaPublisher publisher;

    public CategoriaController(CategoriaService service, CategoriaPublisher publisher) {
        this.service = service;
        this.publisher = publisher;
    }

    @GetMapping
    public List<Categoria> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Categoria obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    /** 1) guarda en el RDS del Catalogo  2) publica CATEGORIA_CREADA en RabbitMQ  3) 201 o 502. */
    @PostMapping
    public ResponseEntity<Categoria> crear(@Valid @RequestBody CategoriaRequest request) {
        Categoria categoria = service.crear(request);
        publicar(categoria);
        return ResponseEntity.status(HttpStatus.CREATED).body(categoria);
    }

    /** Reenvia el evento de una categoria ya guardada (por ejemplo tras un 502). El consumidor es idempotente. */
    @PostMapping("/{id}/reenviar")
    public Map<String, Object> reenviar(@PathVariable Long id) {
        Categoria categoria = service.obtener(id);
        CategoriaCreadaMensaje mensaje = publicar(categoria);

        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("categoriaId", categoria.getId());
        cuerpo.put("eventId", mensaje.getEventId());
        cuerpo.put("estadoPublicacion", "CONFIRMADO");
        return cuerpo;
    }

    private CategoriaCreadaMensaje publicar(Categoria categoria) {
        CategoriaCreadaMensaje mensaje = publisher.construirMensaje(categoria);
        try {
            publisher.publicarCategoriaCreada(mensaje);
        } catch (AmqpException e) {
            throw new PublicacionEventoException(
                    "La categoria se guardo en el RDS, pero RabbitMQ no confirmo su publicacion", e)
                    .con("categoriaId", categoria.getId())
                    .con("eventId", mensaje.getEventId())
                    .con("estadoPublicacion", "NO_CONFIRMADO");
        }
        return mensaje;
    }
}
