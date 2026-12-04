package com.cincuentazo.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MachinePlayerTest {

    @Test
    void returnsNullWhenNoCardCanBePlayed() {
        MachinePlayer machine = new MachinePlayer("Maquina 1");
        machine.addCard(new Card(Rank.TEN, Suit.CLUBS));
        machine.addCard(new Card(Rank.EIGHT, Suit.CLUBS));
        assertNull(machine.chooseMove(48, 50));
    }

    @Test
    void onlyChoosesPlayableCards() {
        MachinePlayer machine = new MachinePlayer("Maquina 1");
        machine.addCard(new Card(Rank.TEN, Suit.CLUBS));
        machine.addCard(new Card(Rank.TWO, Suit.CLUBS));
        for (int i = 0; i < 30; i++) {
            Move move = machine.chooseMove(45, 50);
            assertNotNull(move);
            assertEquals(Rank.TWO, move.getCard().getRank());
        }
    }

    @Test
    void aceIsPlayedAsTenWhenItFitsAndAsOneWhenItDoesNot() {
        MachinePlayer machine = new MachinePlayer("Maquina 1");
        machine.addCard(new Card(Rank.ACE, Suit.HEARTS));
        assertEquals(10, machine.chooseMove(20, 50).getValue());
        assertEquals(1, machine.chooseMove(45, 50).getValue());
        assertTrue(machine.hasPlayableCard(50 - 1, 50));
    }
}
