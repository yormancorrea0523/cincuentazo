package com.cincuentazo.thread;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Primer hilo del proyecto. Simula el tiempo de "pensar" de una maquina:
 * espera entre 2 y 4 segundos, ejecuta la accion de jugar la carta, vuelve a
 * esperar entre 2 y 4 segundos y ejecuta la accion de tomar del mazo.
 * <p>
 * Las acciones se reciben como {@link Runnable} y el controlador se encarga de
 * ejecutarlas en el hilo de JavaFX, asi este hilo nunca toca la interfaz.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class MachineTurnThread extends Thread {

    /** Espera minima antes de cada accion, en milisegundos (2 s). */
    private static final int MIN_DELAY_MS = 2000;

    /** Espera maxima antes de cada accion, en milisegundos (4 s). */
    private static final int MAX_DELAY_MS = 4000;

    /** Accion que juega la carta de la maquina. */
    private final Runnable playAction;

    /** Accion que toma la carta del mazo y termina el turno. */
    private final Runnable drawAction;

    /**
     * Crea el hilo del turno de una maquina como hilo demonio.
     *
     * @param playAction accion que juega la carta (se invoca tras la primera espera)
     * @param drawAction accion que toma la carta del mazo (se invoca tras la segunda espera)
     */
    public MachineTurnThread(Runnable playAction, Runnable drawAction) {
        super("machine-turn");
        setDaemon(true);
        this.playAction = playAction;
        this.drawAction = drawAction;
    }

    /**
     * Ejecuta el turno: espera, juega, espera y toma carta. Si el hilo se
     * interrumpe (por ejemplo al salir de la partida) el turno se cancela.
     */
    @Override
    public void run() {
        try {
            pause();
            playAction.run();
            pause();
            drawAction.run();
        } catch (InterruptedException e) {
            // Se cancelo el turno (por ejemplo al cerrar la partida).
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Duerme el hilo un tiempo aleatorio entre 2 y 4 segundos.
     *
     * @throws InterruptedException si el hilo se interrumpe mientras espera
     */
    private void pause() throws InterruptedException {
        long delay = ThreadLocalRandom.current().nextLong(MIN_DELAY_MS, MAX_DELAY_MS + 1);
        Thread.sleep(delay);
    }
}
