package cl.duoc.mesatech.catalogo.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RevisionPrioridadServiceTest {

    @Test
    void diferenciaSoloDeMayusculasEsCorreccionDeFormato() {
        assertEquals(RevisionPrioridadService.CORRECCION_FORMATO,
                RevisionPrioridadService.decidir("Alta", "ALTA"));
    }

    @Test
    void diferenciaSoloDeEspaciosEsCorreccionDeFormato() {
        assertEquals(RevisionPrioridadService.CORRECCION_FORMATO,
                RevisionPrioridadService.decidir("Muy Alta", "  muy   alta "));
    }

    @Test
    void otroNombreRequiereRevision() {
        assertEquals(RevisionPrioridadService.REQUIERE_REVISION,
                RevisionPrioridadService.decidir("Alta", "Urgente"));
    }

    @Test
    void cambiarLaTildeRequiereRevision() {
        assertEquals(RevisionPrioridadService.REQUIERE_REVISION,
                RevisionPrioridadService.decidir("Crítica", "Critica"));
    }
}
