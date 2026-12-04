package com.cincuentazo.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cincuentazo.exception.InvalidConfigurationException;
import com.cincuentazo.exception.InvalidMoveException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class GameTest {

    private static Card c(Rank rank) {
        return new Card(rank, Suit.SPADES);
    }

    /** Arma un mazo con las cartas en el orden dado (la primera es la de arriba). */
    private static Deck deckOf(Card... cards) {
        Deck deck = new Deck();
        deck.addToBottom(List.of(cards));
        return deck;
    }

    @Test
    void rejectsInvalidNumberOfMachines() {
        assertThrows(InvalidConfigurationException.class, () -> new Game("Ana", 0));
        assertThrows(InvalidConfigurationException.class, () -> new Game("Ana", 4));
    }

    @Test
    void dealsFourCardsToEveryoneAndOneToTheTable() {
        for (int machines = 1; machines <= 3; machines++) {
            Game game = new Game("Ana", machines);
            assertEquals(machines + 1, game.getPlayers().size());
            for (Player p : game.getPlayers()) {
                assertEquals(Game.HAND_SIZE, p.getHand().size());
            }
            assertNotNull(game.getTopCard());
            int dealt = (machines + 1) * Game.HAND_SIZE + 1;
            assertEquals(52 - dealt, game.getDeckSize());
            assertEquals(game.getTopCard().initialValue(), game.getTableSum());
        }
    }

    @Test
    void playingCardsUpdatesTheSum() throws InvalidMoveException {
        // Reparto alterno: humano 5,7,2,3 / maquina 4,K,6,8 / mesa 9 / resto: A
        Deck deck = deckOf(c(Rank.FIVE), c(Rank.FOUR), c(Rank.SEVEN), c(Rank.KING),
                c(Rank.TWO), c(Rank.SIX), c(Rank.THREE), c(Rank.EIGHT),
                c(Rank.NINE), c(Rank.ACE));
        Game game = new Game("Ana", 1, deck);
        assertEquals(0, game.getTableSum());

        game.playCard(c(Rank.FIVE), 5);
        assertEquals(5, game.getTableSum());
        assertEquals(c(Rank.FIVE), game.getTopCard());
        assertEquals(3, game.getCurrentPlayer().getHand().size());

        Card drawn = game.drawForCurrentPlayer();
        assertEquals(c(Rank.ACE), drawn);
        assertEquals(4, game.getCurrentPlayer().getHand().size());

        game.nextTurn();
        game.playCard(c(Rank.KING), -10);
        assertEquals(-5, game.getTableSum());
    }

    @Test
    void cannotPlayACardThatExceedsFifty() throws InvalidMoveException {
        List<Card> cards = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            cards.add(c(Rank.TEN));
        }
        cards.add(c(Rank.TEN)); // mesa: 10
        for (int i = 0; i < 6; i++) {
            cards.add(c(Rank.TEN)); // cartas para reponer
        }
        Game game = new Game("Ana", 1, deckOf(cards.toArray(new Card[0])));
        assertEquals(10, game.getTableSum());

        for (int i = 0; i < 4; i++) {
            game.playCard(c(Rank.TEN), 10);
            game.drawForCurrentPlayer();
            game.nextTurn();
        }
        assertEquals(50, game.getTableSum());
        assertFalse(game.currentPlayerCanPlay());
        assertThrows(InvalidMoveException.class, () -> game.playCard(c(Rank.TEN), 10));
        assertEquals(50, game.getTableSum());
    }

    @Test
    void rejectsACardThatIsNotInTheHand() {
        Game game = new Game("Ana", 1, deckOf(c(Rank.TWO), c(Rank.THREE), c(Rank.FOUR), c(Rank.FIVE),
                c(Rank.SIX), c(Rank.SEVEN), c(Rank.EIGHT), c(Rank.TEN), c(Rank.NINE)));
        assertThrows(InvalidMoveException.class, () -> game.playCard(c(Rank.KING), -10));
    }

    @Test
    void eliminatedPlayerSendsCardsToTheBottomAndGameEnds() {
        Game game = new Game("Ana", 1);
        int before = game.getDeckSize();
        Player first = game.getCurrentPlayer();

        game.eliminateCurrentPlayer();

        assertTrue(first.isEliminated());
        assertEquals(0, first.getHand().size());
        assertEquals(before + Game.HAND_SIZE, game.getDeckSize());
        assertTrue(game.isOver());
        assertNotNull(game.getWinner());
        assertFalse(game.getWinner().isEliminated());
    }

    @Test
    void gameContinuesWhileMoreThanOnePlayerRemains() {
        Game game = new Game("Ana", 2);
        game.eliminateCurrentPlayer();
        assertFalse(game.isOver());
        assertNull(game.getWinner());
        game.nextTurn();
        assertFalse(game.getCurrentPlayer().isEliminated());
    }

    @Test
    void emptyDeckIsRebuiltFromTheTableKeepingTheLastCard() throws InvalidMoveException {
        // 8 cartas de mano + 1 de mesa y ninguna mas: el mazo queda vacio tras repartir.
        Deck deck = deckOf(c(Rank.TWO), c(Rank.THREE), c(Rank.FOUR), c(Rank.FIVE),
                c(Rank.SIX), c(Rank.SEVEN), c(Rank.EIGHT), c(Rank.TEN), c(Rank.NINE));
        Game game = new Game("Ana", 1, deck);
        assertEquals(0, game.getDeckSize());

        game.playCard(c(Rank.TWO), 2);
        Card drawn = game.drawForCurrentPlayer();

        assertEquals(c(Rank.NINE), drawn);      // la carta inicial de la mesa se reciclo
        assertEquals(c(Rank.TWO), game.getTopCard()); // la ultima jugada se queda
        assertEquals(2, game.getTableSum());    // la suma no cambia
        assertEquals(4, game.getCurrentPlayer().getHand().size());
    }
}
