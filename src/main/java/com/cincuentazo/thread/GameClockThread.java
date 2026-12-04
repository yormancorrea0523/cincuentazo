package com.cincuentazo.thread;

import java.util.function.IntConsumer;

/**
 * Segundo hilo del proyecto. Cuenta los segundos transcurridos desde que
 * empieza la partida y avisa cada segundo mediante un {@link IntConsumer}.
 * Quien lo use debe pasar a JavaFX (Platform.runLater) antes de tocar la vista.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class GameClockThread extends Thread {

    /** Accion que recibe los segundos transcurridos en cada tic. */
    private final IntConsumer onTick;

    /**
     * Indica si el reloj debe seguir contando. Es {@code volatile} para que
     * el cambio hecho desde otro hilo se vea de inmediato.
     */
    private volatile boolean running = true;

    /**
     * Crea el reloj como hilo demonio (no impide que la aplicacion se cierre).
     *
     * @param onTick recibe el total de segundos transcurridos
     */
    public GameClockThread(IntConsumer onTick) {
        super("game-clock");
        setDaemon(true);
        this.onTick = onTick;
    }

    /**
     * Detiene el reloj y despierta el hilo si estaba dormido.
     */
    public void stopClock() {
        running = false;
        interrupt();
    }

    /**
     * Cuenta un segundo, avisa el total y repite hasta que se detenga el reloj.
     */
    @Override
    public void run() {
        int seconds = 0;
        while (running) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                return;
            }
            seconds++;
            onTick.accept(seconds);
        }
    }
}
