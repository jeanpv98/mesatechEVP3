package cl.duoc.mesatech.solicitudes.model;

public enum EstadoSolicitud {
    CREADA, ASIGNADA, EN_PROCESO, RESUELTA, CERRADA, CANCELADA;

    /** Transiciones permitidas del ciclo de vida de una solicitud. */
    public boolean puedePasarA(EstadoSolicitud destino) {
        return switch (this) {
            case CREADA -> destino == ASIGNADA || destino == CANCELADA;
            case ASIGNADA -> destino == EN_PROCESO || destino == CANCELADA;
            case EN_PROCESO -> destino == RESUELTA || destino == CANCELADA;
            case RESUELTA -> destino == CERRADA || destino == EN_PROCESO;
            case CERRADA, CANCELADA -> false;
        };
    }
}
