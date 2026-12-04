package com.cincuentazo.model;

import java.util.List;
import java.util.Random;

/**
 * Jugador controlado por el computador. Elige al azar entre las cartas que
 * puede jugar y, si es un As, usa 10 cuando cabe y 1 en caso contrario.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class MachinePlayer extends Player {

    /** Generador de numeros aleatorios para escoger la carta. */
    private final Random random = new Random();

    /**
     * Crea un jugador maquina.
     *
     * @param name nombre que se muestra en pantalla
     */
    public MachinePlayer(String name) {
        super(name, false);
    }

    /**
     * Decide que carta jugar.
     *
     * @param currentSum suma actual de la mesa
     * @param limit      maximo permitido
     * @return la jugada elegida, o {@code null} si no tiene ninguna carta valida
     */
    public Move chooseMove(int currentSum, int limit) {
        List<Card> options = playableCards(currentSum, limit);
        if (options.isEmpty()) {
            return null;
        }
        Card chosen = options.get(random.nextInt(options.size()));
        int[] values = chosen.possibleValues();
        int best = values[0];
        for (int value : values) {
            if (currentSum + value <= limit && value > best) {
                best = value;
            }
        }
        if (currentSum + best > limit) {
            best = values[0];
        }
        return new Move(chosen, best);
    }
}
