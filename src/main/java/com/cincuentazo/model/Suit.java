package com.cincuentazo.model;

/**
 * Palos de la baraja francesa. Cada palo guarda el simbolo con el que se
 * dibuja en pantalla y si se pinta de color rojo o negro.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public enum Suit {

    /** Picas, se dibuja en negro. */
    SPADES("\u2660", false),

    /** Corazones, se dibuja en rojo. */
    HEARTS("\u2665", true),

    /** Diamantes, se dibuja en rojo. */
    DIAMONDS("\u2666", true),

    /** Treboles, se dibuja en negro. */
    CLUBS("\u2663", false);

    /** Simbolo Unicode del palo (por ejemplo, el corazon). */
    private final String symbol;

    /** Indica si el palo es de color rojo. */
    private final boolean red;

    /**
     * Crea un palo con su simbolo y su color.
     *
     * @param symbol simbolo Unicode que se muestra en la carta
     * @param red    {@code true} si el palo es rojo, {@code false} si es negro
     */
    Suit(String symbol, boolean red) {
        this.symbol = symbol;
        this.red = red;
    }

    /**
     * Devuelve el simbolo del palo para mostrarlo en pantalla.
     *
     * @return simbolo Unicode del palo
     */
    public String getSymbol() {
        return symbol;
    }

    /**
     * Indica si el palo se dibuja en rojo.
     *
     * @return {@code true} si el palo es rojo
     */
    public boolean isRed() {
        return red;
    }
}
