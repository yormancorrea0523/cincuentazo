package com.cincuentazo.model;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CardTest {

    @Test
    void numberedCardsAddTheirNumber() {
        assertArrayEquals(new int[]{2}, new Card(Rank.TWO, Suit.CLUBS).possibleValues());
        assertArrayEquals(new int[]{8}, new Card(Rank.EIGHT, Suit.HEARTS).possibleValues());
        assertArrayEquals(new int[]{10}, new Card(Rank.TEN, Suit.SPADES).possibleValues());
    }

    @Test
    void nineNeitherAddsNorSubtracts() {
        assertArrayEquals(new int[]{0}, new Card(Rank.NINE, Suit.DIAMONDS).possibleValues());
    }

    @Test
    void figuresSubtractTen() {
        assertArrayEquals(new int[]{-10}, new Card(Rank.JACK, Suit.CLUBS).possibleValues());
        assertArrayEquals(new int[]{-10}, new Card(Rank.QUEEN, Suit.CLUBS).possibleValues());
        assertArrayEquals(new int[]{-10}, new Card(Rank.KING, Suit.CLUBS).possibleValues());
    }

    @Test
    void aceCanBeOneOrTenAndStartsAtOne() {
        Card ace = new Card(Rank.ACE, Suit.SPADES);
        assertArrayEquals(new int[]{1, 10}, ace.possibleValues());
        assertTrue(ace.isAce());
        assertEquals(1, ace.initialValue());
    }

    @Test
    void playableDependsOnTheLimit() {
        Card ten = new Card(Rank.TEN, Suit.HEARTS);
        Card ace = new Card(Rank.ACE, Suit.HEARTS);
        assertTrue(ten.isPlayable(40, 50));
        assertFalse(ten.isPlayable(41, 50));
        // El As todavia entra como 1 aunque como 10 ya no cabria.
        assertTrue(ace.isPlayable(49, 50));
        assertFalse(ace.isPlayable(50, 50));
    }
}
