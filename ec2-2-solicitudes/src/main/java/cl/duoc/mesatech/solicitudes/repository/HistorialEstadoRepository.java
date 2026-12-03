package cl.duoc.mesatech.solicitudes.repository;

import cl.duoc.mesatech.solicitudes.model.HistorialEstado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface HistorialEstadoRepository extends JpaRepository<HistorialEstado, Long> {

    boolean existsByEventId(String eventId);

    List<HistorialEstado> findBySolicitudIdInOrderByIdAsc(Collection<Long> solicitudIds);

    List<HistorialEstado> findTop100ByOrderByIdDesc();

    List<HistorialEstado> findTop100BySolicitudIdOrderByIdDesc(Long solicitudId);
}
