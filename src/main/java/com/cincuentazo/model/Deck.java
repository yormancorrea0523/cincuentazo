package com.cincuentazo.model;

import com.cincuentazo.exception.EmptyDeckException;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * Mazo de cartas boca abajo. Se toma por el frente y las cartas devueltas
 * (por ejemplo las de un jugador eliminado) se agregan al final.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class Deck {

    /** Cartas del mazo; el primer elemento es la carta de arriba. */
    private final Deque<Card> cards = new ArrayDeque<>();

    /**
     * Crea un mazo vacio.
     */
    public Deck() {
    }

    /**
     * Crea un mazo con las 52 cartas de la baraja francesa ya barajadas.
     *
     * @return mazo completo
     */
    public static Deck createShuffled() {
        List<Card> all = new ArrayList<>();
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                all.add(new Card(rank, suit));
            }
        }
        Collections.shuffle(all);
        Deck deck = new Deck();
        deck.cards.addAll(all);
        return deck;
    }

    /**
     * Toma la carta de arriba del mazo.
     *
     * @return la carta tomada
     * @throws EmptyDeckException si no quedan cartas
     */
    public Card draw() throws EmptyDeckException {
        Card card = cards.pollFirst();
        if (card == null) {
            throw new EmptyDeckException("El mazo no tiene cartas disponibles");
        }
        return card;
    }

    /**
     * Agrega cartas al final del mazo, en el orden recibido.
     *
     * @param returned cartas que vuelven al mazo
     */
    public void addToBottom(List<Card> returned) {
        cards.addAll(returned);
    }

    /**
     * Baraja las cartas recibidas y las deja disponibles en el mazo.
     *
     * @param recycled cartas a reciclar
     */
    public void shuffleIn(List<Card> recycled) {
        List<Card> copy = new ArrayList<>(recycled);
        Collections.shuffle(copy);
        cards.addAll(copy);
    }

    /**
     * Devuelve cuantas cartas quedan en el mazo.
     *
     * @return cantidad de cartas restantes
     */
    public int size() {
        return cards.size();
    }

    /**
     * Indica si el mazo se quedo sin cartas.
     *
     * @return {@code true} si el mazo no tiene cartas
     */
    public boolean isEmpty() {
        return cards.isEmpty();
    }
}
