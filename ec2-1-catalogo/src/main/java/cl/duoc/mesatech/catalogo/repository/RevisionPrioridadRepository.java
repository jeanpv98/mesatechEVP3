package cl.duoc.mesatech.catalogo.repository;

import cl.duoc.mesatech.catalogo.model.RevisionPrioridad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RevisionPrioridadRepository extends JpaRepository<RevisionPrioridad, Long> {

    boolean existsByEventId(String eventId);

    List<RevisionPrioridad> findTop100ByOrderByIdDesc();

    List<RevisionPrioridad> findTop100ByPrioridadIdOrderByIdDesc(Long prioridadId);
}
