package cl.duoc.mesatech.solicitudes.repository;

import cl.duoc.mesatech.solicitudes.model.AtencionSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface AtencionSolicitudRepository extends JpaRepository<AtencionSolicitud, Long> {

    boolean existsByEventId(String eventId);

    List<AtencionSolicitud> findBySolicitudIdInOrderByIdAsc(Collection<Long> solicitudIds);

    List<AtencionSolicitud> findTop100ByOrderByIdDesc();

    List<AtencionSolicitud> findTop100BySolicitudIdOrderByIdDesc(Long solicitudId);
}
