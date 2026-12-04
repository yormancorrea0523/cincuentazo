package com.cincuentazo.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cincuentazo.exception.EmptyDeckException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class DeckTest {

    @Test
    void shuffledDeckHas52DifferentCards() throws EmptyDeckException {
        Deck deck = Deck.createShuffled();
        assertEquals(52, deck.size());
        Set<Card> seen = new HashSet<>();
        while (!deck.isEmpty()) {
            seen.add(deck.draw());
        }
        assertEquals(52, seen.size());
    }

    @Test
    void drawingFromEmptyDeckThrowsCheckedException() {
        Deck deck = new Deck();
        assertTrue(deck.isEmpty());
        assertThrows(EmptyDeckException.class, deck::draw);
    }

    @Test
    void returnedCardsGoToTheBottom() throws EmptyDeckException {
        Deck deck = new Deck();
        Card first = new Card(Rank.TWO, Suit.CLUBS);
        Card second = new Card(Rank.THREE, Suit.CLUBS);
        deck.addToBottom(List.of(first));
        deck.addToBottom(List.of(second));
        assertEquals(first, deck.draw());
        assertEquals(second, deck.draw());
    }

    @Test
    void shuffleInKeepsAllCards() {
        Deck deck = new Deck();
        deck.shuffleIn(List.of(new Card(Rank.FIVE, Suit.HEARTS), new Card(Rank.SIX, Suit.HEARTS),
                new Card(Rank.SEVEN, Suit.HEARTS)));
        assertEquals(3, deck.size());
    }
}
