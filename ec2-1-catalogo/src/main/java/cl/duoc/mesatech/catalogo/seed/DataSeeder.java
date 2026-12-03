package cl.duoc.mesatech.catalogo.seed;

import cl.duoc.mesatech.catalogo.dto.CategoriaCreadaMensaje;
import cl.duoc.mesatech.catalogo.model.Categoria;
import cl.duoc.mesatech.catalogo.model.Prioridad;
import cl.duoc.mesatech.catalogo.publisher.CategoriaPublisher;
import cl.duoc.mesatech.catalogo.repository.CategoriaRepository;
import cl.duoc.mesatech.catalogo.repository.PrioridadRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

/** Datos iniciales: 4 prioridades y 4 categorias (estas ultimas se publican por RabbitMQ). */
@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final PrioridadRepository prioridades;
    private final CategoriaRepository categorias;
    private final CategoriaPublisher publisher;

    public DataSeeder(PrioridadRepository prioridades, CategoriaRepository categorias,
                      CategoriaPublisher publisher) {
        this.prioridades = prioridades;
        this.categorias = categorias;
        this.publisher = publisher;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (prioridades.count() == 0) {
            prioridades.saveAll(List.of(
                    Prioridad.builder().nombre("Baja").nivel(1).build(),
                    Prioridad.builder().nombre("Media").nivel(2).build(),
                    Prioridad.builder().nombre("Alta").nivel(3).build(),
                    Prioridad.builder().nombre("Crítica").nivel(4).build()));
            log.info("Prioridades iniciales creadas");
        }

        if (categorias.count() == 0) {
            List<Categoria> creadas = categorias.saveAll(List.of(
                    nueva("Hardware", "Equipos, perifericos y componentes"),
                    nueva("Software", "Aplicaciones y sistemas operativos"),
                    nueva("Redes", "Conectividad, VPN y WiFi"),
                    nueva("Accesos", "Cuentas, permisos y contrasenas")));

            for (Categoria categoria : creadas) {
                try {
                    CategoriaCreadaMensaje mensaje = publisher.construirMensaje(categoria);
                    publisher.publicarCategoriaCreada(mensaje);
                } catch (RuntimeException e) {
                    log.warn("Categoria {} guardada pero sin confirmar en RabbitMQ ({}). "
                            + "Use POST /categorias/{}/reenviar cuando RabbitMQ este disponible.",
                            categoria.getId(), e.getClass().getSimpleName(), categoria.getId());
                }
            }
        }
    }

    private Categoria nueva(String nombre, String descripcion) {
        return Categoria.builder().nombre(nombre).descripcion(descripcion).fechaCreacion(Instant.now()).build();
    }
}
