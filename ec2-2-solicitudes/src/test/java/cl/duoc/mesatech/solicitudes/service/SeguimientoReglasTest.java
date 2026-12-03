package cl.duoc.mesatech.solicitudes.service;

import cl.duoc.mesatech.solicitudes.model.EstadoSolicitud;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SeguimientoReglasTest {

    @Test
    void nivelIgualOSuperiorAlUmbralEsPreferente() {
        assertEquals("PREFERENTE", SeguimientoService.decidirAtencion(3, 3));
        assertEquals("PREFERENTE", SeguimientoService.decidirAtencion(4, 3));
    }

    @Test
    void nivelInferiorAlUmbralEsNormal() {
        assertEquals("NORMAL", SeguimientoService.decidirAtencion(2, 3));
        assertEquals("NORMAL", SeguimientoService.decidirAtencion(1, 3));
    }

    @Test
    void resueltaYCerradaSalenDeAtencion() {
        assertEquals("SALIO_DE_ATENCION", SeguimientoService.decidirSeguimiento("RESUELTA"));
        assertEquals("SALIO_DE_ATENCION", SeguimientoService.decidirSeguimiento("CERRADA"));
    }

    @Test
    void otrosEstadosContinuanEnSeguimiento() {
        assertEquals("EN_SEGUIMIENTO", SeguimientoService.decidirSeguimiento("ASIGNADA"));
        assertEquals("EN_SEGUIMIENTO", SeguimientoService.decidirSeguimiento("EN_PROCESO"));
    }

    @Test
    void resueltaSoloDesdeEnProceso() {
        assertTrue(EstadoSolicitud.EN_PROCESO.puedePasarA(EstadoSolicitud.RESUELTA));
        assertFalse(EstadoSolicitud.CREADA.puedePasarA(EstadoSolicitud.RESUELTA));
        assertFalse(EstadoSolicitud.ASIGNADA.puedePasarA(EstadoSolicitud.RESUELTA));
    }
}
