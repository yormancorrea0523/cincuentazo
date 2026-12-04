package com.cincuentazo.model;

/**
 * Carta de la baraja, formada por un valor ({@link Rank}) y un palo
 * ({@link Suit}). Es inmutable: una vez creada no cambia.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public final class Card {

    /** Valor de la carta (A, 2, ..., K). */
    private final Rank rank;

    /** Palo de la carta. */
    private final Suit suit;

    /**
     * Crea una carta con el valor y el palo indicados.
     *
     * @param rank valor de la carta
     * @param suit palo de la carta
     */
    public Card(Rank rank, Suit suit) {
        this.rank = rank;
        this.suit = suit;
    }

    /**
     * Devuelve el valor de la carta.
     *
     * @return valor de la carta
     */
    public Rank getRank() {
        return rank;
    }

    /**
     * Devuelve el palo de la carta.
     *
     * @return palo de la carta
     */
    public Suit getSuit() {
        return suit;
    }

    /**
     * Indica si la carta es un As, la unica que permite elegir su valor.
     *
     * @return {@code true} si es un As
     */
    public boolean isAce() {
        return rank == Rank.ACE;
    }

    /**
     * Valores posibles de la carta sobre la mesa.
     *
     * @return opciones de valor segun las reglas
     */
    public int[] possibleValues() {
        return rank.possibleValues();
    }

    /**
     * Valor con el que la carta inicia la suma cuando es la primera de la mesa.
     * Un As inicia en 1, tal como lo indica el enunciado.
     *
     * @return valor inicial
     */
    public int initialValue() {
        return possibleValues()[0];
    }

    /**
     * Revisa si la carta se puede jugar sin que la suma pase del limite.
     *
     * @param currentSum suma actual de la mesa
     * @param limit      maximo permitido
     * @return {@code true} si alguna de sus opciones de valor es valida
     */
    public boolean isPlayable(int currentSum, int limit) {
        for (int value : possibleValues()) {
            if (currentSum + value <= limit) {
                return true;
            }
        }
        return false;
    }

    /**
     * Dos cartas son iguales si tienen el mismo valor y el mismo palo.
     *
     * @param o objeto con el que se compara
     * @return {@code true} si representan la misma carta
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Card)) {
            return false;
        }
        Card other = (Card) o;
        return rank == other.rank && suit == other.suit;
    }

    /**
     * Calcula el codigo hash a partir del valor y el palo, coherente con
     * {@link #equals(Object)}.
     *
     * @return codigo hash de la carta
     */
    @Override
    public int hashCode() {
        return 31 * rank.hashCode() + suit.hashCode();
    }

    /**
     * Representacion corta de la carta, por ejemplo "10" seguido del simbolo del palo.
     *
     * @return texto de la carta
     */
    @Override
    public String toString() {
        return rank.getLabel() + suit.getSymbol();
    }
}
