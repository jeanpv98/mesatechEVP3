package cl.duoc.mesatech.solicitudes.kafka;

/** Retardo opcional por registro, solo para reproducir el incidente de consumer lag. */
public final class Demora {

    private Demora() {
    }

    public static void aplicar(long milisegundos) {
        if (milisegundos <= 0) {
            return;
        }
        try {
            Thread.sleep(milisegundos);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
