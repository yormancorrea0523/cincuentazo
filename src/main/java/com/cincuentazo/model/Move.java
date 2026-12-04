package com.cincuentazo.model;

/**
 * Jugada elegida por un jugador: la carta y el valor con el que se usa
 * (solo el As permite elegir entre dos valores).
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public final class Move {

    /** Carta que se va a jugar. */
    private final Card card;

    /** Valor que la carta aporta a la suma de la mesa. */
    private final int value;

    /**
     * Crea una jugada.
     *
     * @param card  carta a jugar
     * @param value valor que aporta a la suma de la mesa
     */
    public Move(Card card, int value) {
        this.card = card;
        this.value = value;
    }

    /**
     * Devuelve la carta de la jugada.
     *
     * @return carta a jugar
     */
    public Card getCard() {
        return card;
    }

    /**
     * Devuelve el valor con el que se juega la carta.
     *
     * @return valor que aporta a la mesa
     */
    public int getValue() {
        return value;
    }
}
