package com.cincuentazo.model;

import com.cincuentazo.exception.EmptyDeckException;
import com.cincuentazo.exception.InvalidConfigurationException;
import com.cincuentazo.exception.InvalidMoveException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Logica completa de una partida de Cincuentazo. No conoce nada de la
 * interfaz grafica: el controlador le pide acciones y consulta su estado.
 *
 * @author Santiago Jurado (2537685), Samuel Tutalcha (2536990), Yorman Correa (2538731)
 */
public class Game {

    /** Suma maxima permitida en la mesa. */
    public static final int LIMIT = 50;

    /** Cartas que cada jugador debe tener siempre en la mano. */
    public static final int HAND_SIZE = 4;

    /** Jugadores de la partida; el primero (posicion 0) es el humano. */
    private final List<Player> players = new ArrayList<>();

    /** Cartas jugadas en la mesa; la ultima de la lista es la visible. */
    private final List<Card> table = new ArrayList<>();

    /** Mazo boca abajo del que se toman cartas. */
    private final Deck deck;

    /** Suma actual de la mesa. */
    private int tableSum;

    /** Posicion en {@link #players} del jugador que tiene el turno. */
    private int currentIndex;

    /**
     * Prepara una partida nueva: reparte 4 cartas a cada jugador y deja una
     * carta boca arriba en la mesa, que inicia la suma.
     *
     * @param humanName    nombre del jugador humano
     * @param machineCount cantidad de maquinas (1, 2 o 3)
     * @throws InvalidConfigurationException si la cantidad de maquinas no es valida
     */
    public Game(String humanName, int machineCount) {
        if (machineCount < 1 || machineCount > 3) {
            throw new InvalidConfigurationException(
                    "Se puede jugar contra 1, 2 o 3 maquinas, pero se pidieron " + machineCount);
        }
        this.deck = Deck.createShuffled();
        players.add(new Player(humanName, true));
        for (int i = 1; i <= machineCount; i++) {
            players.add(new MachinePlayer("Maquina " + i));
        }
        deal();
    }

    /**
     * Constructor para pruebas: permite usar un mazo ya armado.
     *
     * @param humanName    nombre del humano
     * @param machineCount cantidad de maquinas
     * @param deck         mazo a utilizar
     * @throws InvalidConfigurationException si la cantidad de maquinas no es valida
     */
    Game(String humanName, int machineCount, Deck deck) {
        if (machineCount < 1 || machineCount > 3) {
            throw new InvalidConfigurationException(
                    "Se puede jugar contra 1, 2 o 3 maquinas, pero se pidieron " + machineCount);
        }
        this.deck = deck;
        players.add(new Player(humanName, true));
        for (int i = 1; i <= machineCount; i++) {
            players.add(new MachinePlayer("Maquina " + i));
        }
        deal();
    }

    /**
     * Reparte 4 cartas a cada jugador, una por ronda, y pone la primera carta
     * de la mesa. El valor de esa carta es el punto de partida de la suma.
     *
     * @throws IllegalStateException si el mazo no alcanza para repartir
     */
    private void deal() {
        try {
            for (int round = 0; round < HAND_SIZE; round++) {
                for (Player p : players) {
                    p.addCard(deck.draw());
                }
            }
            Card first = deck.draw();
            table.add(first);
            tableSum = first.initialValue();
        } catch (EmptyDeckException e) {
            // Con 52 cartas y maximo 4 jugadores esto no puede pasar.
            throw new IllegalStateException("No hay cartas suficientes para repartir", e);
        }
    }

    /**
     * Devuelve todos los jugadores de la partida.
     *
     * @return lista de solo lectura con todos los jugadores, incluidos los eliminados
     */
    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    /**
     * Devuelve el jugador al que le toca jugar.
     *
     * @return jugador que tiene el turno
     */
    public Player getCurrentPlayer() {
        return players.get(currentIndex);
    }

    /**
     * Devuelve la suma acumulada en la mesa.
     *
     * @return suma actual de la mesa
     */
    public int getTableSum() {
        return tableSum;
    }

    /**
     * Devuelve la carta que se ve en la mesa.
     *
     * @return carta visible en la mesa (la ultima jugada)
     */
    public Card getTopCard() {
        return table.get(table.size() - 1);
    }

    /**
     * Devuelve cuantas cartas quedan en el mazo.
     *
     * @return cantidad de cartas en el mazo
     */
    public int getDeckSize() {
        return deck.size();
    }

    /**
     * Devuelve los jugadores que aun no han sido eliminados.
     *
     * @return jugadores que todavia siguen en la partida
     */
    public List<Player> getActivePlayers() {
        List<Player> active = new ArrayList<>();
        for (Player p : players) {
            if (!p.isEliminated()) {
                active.add(p);
            }
        }
        return active;
    }

    /**
     * Indica si la partida termino (HU-6).
     *
     * @return {@code true} cuando solo queda un jugador en juego
     */
    public boolean isOver() {
        return getActivePlayers().size() <= 1;
    }

    /**
     * Devuelve el ganador de la partida, es decir, el unico jugador que sigue en juego (HU-6).
     *
     * @return el ganador, o {@code null} si la partida aun no termina
     */
    public Player getWinner() {
        List<Player> active = getActivePlayers();
        return active.size() == 1 ? active.get(0) : null;
    }

    /**
     * Revisa si el jugador del turno tiene alguna carta que pueda jugar.
     *
     * @return {@code true} si puede jugar
     */
    public boolean currentPlayerCanPlay() {
        return getCurrentPlayer().hasPlayableCard(tableSum, LIMIT);
    }

    /**
     * Juega una carta de la mano del jugador del turno sobre la mesa (HU-3).
     *
     * @param card  carta elegida
     * @param value valor con el que se juega (importa solo para el As)
     * @throws InvalidMoveException si la carta no esta en la mano, el valor no
     *                              corresponde a la carta o la suma pasaria de 50
     */
    public void playCard(Card card, int value) throws InvalidMoveException {
        Player player = getCurrentPlayer();
        if (!player.getHand().contains(card)) {
            throw new InvalidMoveException("La carta " + card + " no esta en la mano de " + player);
        }
        boolean allowed = false;
        for (int v : card.possibleValues()) {
            if (v == value) {
                allowed = true;
                break;
            }
        }
        if (!allowed) {
            throw new InvalidMoveException("La carta " + card + " no puede valer " + value);
        }
        if (tableSum + value > LIMIT) {
            throw new InvalidMoveException("Con " + card + " la suma llegaria a "
                    + (tableSum + value) + " y el maximo es " + LIMIT);
        }
        player.removeCard(card);
        table.add(card);
        tableSum += value;
    }

    /**
     * El jugador del turno toma una carta del mazo para volver a tener 4 (HU-4).
     * Si el mazo esta vacio se recicla la mesa (menos la ultima carta jugada).
     * La suma de la mesa no cambia.
     *
     * @return la carta tomada, o {@code null} si no habia ninguna disponible
     */
    public Card drawForCurrentPlayer() {
        if (deck.isEmpty()) {
            recycleTable();
        }
        try {
            Card card = deck.draw();
            getCurrentPlayer().addCard(card);
            return card;
        } catch (EmptyDeckException e) {
            return null;
        }
    }

    /**
     * Pasa al mazo todas las cartas de la mesa menos la ultima jugada,
     * barajadas. La suma de la mesa no se modifica.
     */
    private void recycleTable() {
        if (table.size() <= 1) {
            return;
        }
        List<Card> recycled = new ArrayList<>(table.subList(0, table.size() - 1));
        Card last = getTopCard();
        table.clear();
        table.add(last);
        deck.shuffleIn(recycled);
    }

    /**
     * Elimina al jugador del turno y manda sus cartas al final del mazo (HU-5).
     */
    public void eliminateCurrentPlayer() {
        Player player = getCurrentPlayer();
        deck.addToBottom(player.clearHand());
        player.eliminate();
    }

    /**
     * Pasa el turno al siguiente jugador que siga en juego, saltando a los
     * eliminados. Si la partida ya termino no hace nada.
     */
    public void nextTurn() {
        if (isOver()) {
            return;
        }
        do {
            currentIndex = (currentIndex + 1) % players.size();
        } while (players.get(currentIndex).isEliminated());
    }
}
