package com.cardgame.hundredpoints.model;

import com.cardgame.hundredpoints.gameplay.GameplayManager;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ScoringTest {

    @Test
    void testCardPoints() {
        GameplayManager gm = new GameplayManager(java.util.Collections.emptyList(), Suit.SPADES, null);

        assertEquals(10, gm.getCardPoints(new Card(Suit.SPADES, Rank.ACE)), "Ace should be 10 points");
        assertEquals(10, gm.getCardPoints(new Card(Suit.HEARTS, Rank.TEN)), "Ten should be 10 points");
        assertEquals(5, gm.getCardPoints(new Card(Suit.CLUBS, Rank.FIVE)), "Five should be 5 points");
        assertEquals(0, gm.getCardPoints(new Card(Suit.DIAMONDS, Rank.KING)), "King should be 0 points");
        assertEquals(0, gm.getCardPoints(new Card(Suit.SPADES, Rank.TWO)), "Two should be 0 points");
    }

    @Test
    void testScorecalculation() {
        // Setup dummy game manager for calculation test
        GameplayManager gm = new GameplayManager(java.util.Collections.emptyList(), Suit.SPADES, null);

        Player player = new Player("Test Player");

        // Add some cards to wonCards
        player.addWonCards(java.util.Collections.singletonList(new Card(Suit.SPADES, Rank.ACE))); // 10
        player.addWonCards(java.util.Collections.singletonList(new Card(Suit.HEARTS, Rank.TEN))); // 10
        player.addWonCards(java.util.Collections.singletonList(new Card(Suit.CLUBS, Rank.FIVE))); // 5
        player.addWonCards(java.util.Collections.singletonList(new Card(Suit.DIAMONDS, Rank.TWO))); // 0

        // Total should be 25
        int totalScore = gm.calculateScore(player);

        assertEquals(25, totalScore, "Total score should be 25");
    }
}
