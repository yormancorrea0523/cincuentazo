package com.cincuentazo.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Jugador de la partida. Guarda su nombre, su mano de cartas y si sigue en juego.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class Player {

    /** Nombre que se muestra en pantalla. */
    private final String name;

    /** Indica si el jugador lo controla la persona. */
    private final boolean human;

    /** Cartas que el jugador tiene en la mano. */
    private final List<Card> hand = new ArrayList<>();

    /** Indica si el jugador ya fue eliminado de la partida. */
    private boolean eliminated;

    /**
     * Crea un jugador sin cartas y que sigue en juego.
     *
     * @param name  nombre que se muestra en pantalla
     * @param human {@code true} si lo controla la persona
     */
    public Player(String name, boolean human) {
        this.name = name;
        this.human = human;
    }

    /**
     * Devuelve el nombre del jugador.
     *
     * @return nombre del jugador
     */
    public String getName() {
        return name;
    }

    /**
     * Indica si el jugador es la persona (y no una maquina).
     *
     * @return {@code true} si es el jugador humano
     */
    public boolean isHuman() {
        return human;
    }

    /**
     * Indica si el jugador ya salio de la partida.
     *
     * @return {@code true} si ya fue eliminado
     */
    public boolean isEliminated() {
        return eliminated;
    }

    /**
     * Marca al jugador como eliminado. Solo la clase {@link Game} lo usa.
     */
    void eliminate() {
        eliminated = true;
    }

    /**
     * Devuelve la mano del jugador. La lista no se puede modificar desde
     * fuera; para cambiarla se usan los metodos del modelo.
     *
     * @return vista de solo lectura de la mano
     */
    public List<Card> getHand() {
        return Collections.unmodifiableList(hand);
    }

    /**
     * Agrega una carta a la mano.
     *
     * @param card carta que entra a la mano
     */
    void addCard(Card card) {
        hand.add(card);
    }

    /**
     * Quita una carta de la mano.
     *
     * @param card carta que sale de la mano
     * @return {@code true} si la carta estaba en la mano
     */
    boolean removeCard(Card card) {
        return hand.remove(card);
    }

    /**
     * Vacia la mano y devuelve las cartas que tenia.
     *
     * @return cartas retiradas
     */
    List<Card> clearHand() {
        List<Card> removed = new ArrayList<>(hand);
        hand.clear();
        return removed;
    }

    /**
     * Cartas de la mano que se pueden jugar con la suma actual.
     *
     * @param currentSum suma de la mesa
     * @param limit      maximo permitido
     * @return lista de cartas jugables, posiblemente vacia
     */
    public List<Card> playableCards(int currentSum, int limit) {
        List<Card> playable = new ArrayList<>();
        for (Card card : hand) {
            if (card.isPlayable(currentSum, limit)) {
                playable.add(card);
            }
        }
        return playable;
    }

    /**
     * Indica si el jugador tiene al menos una carta que pueda jugar.
     *
     * @param currentSum suma de la mesa
     * @param limit      maximo permitido
     * @return {@code true} si al menos una carta de la mano se puede jugar
     */
    public boolean hasPlayableCard(int currentSum, int limit) {
        return !playableCards(currentSum, limit).isEmpty();
    }

    /**
     * Devuelve el nombre del jugador como texto.
     *
     * @return nombre del jugador
     */
    @Override
    public String toString() {
        return name;
    }
}
