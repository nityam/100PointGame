package com.cardgame.hundredpoints.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

class SortingTest {

    @Test
    void testHandSorting() {
        Player player = new Player("Test");
        player.receiveCard(new Card(Suit.DIAMONDS, Rank.TWO));
        player.receiveCard(new Card(Suit.SPADES, Rank.ACE));
        player.receiveCard(new Card(Suit.HEARTS, Rank.TEN));
        player.receiveCard(new Card(Suit.CLUBS, Rank.FIVE));
        player.receiveCard(new Card(Suit.SPADES, Rank.KING));

        player.sortHand();

        List<Card> sortedHand = player.getHand();

        // Expected order: SPADES (ACE, KING), HEARTS (TEN), CLUBS (FIVE), DIAMONDS
        // (TWO)
        assertEquals(Suit.SPADES, sortedHand.get(0).getSuit());
        assertEquals(Rank.ACE, sortedHand.get(0).getRank());

        assertEquals(Suit.SPADES, sortedHand.get(1).getSuit());
        assertEquals(Rank.KING, sortedHand.get(1).getRank());

        assertEquals(Suit.HEARTS, sortedHand.get(2).getSuit());
        assertEquals(Rank.TEN, sortedHand.get(2).getRank());

        assertEquals(Suit.CLUBS, sortedHand.get(3).getSuit());
        assertEquals(Rank.FIVE, sortedHand.get(3).getRank());

        assertEquals(Suit.DIAMONDS, sortedHand.get(4).getSuit());
        assertEquals(Rank.TWO, sortedHand.get(4).getRank());
    }
}
