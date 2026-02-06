package com.cardgame.hundredpoints.model;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class GameplayTest {

    @Test
    void testGameplayFlow() {
        Game game = new Game();
        game.addPlayer("P1");
        game.addPlayer("P2");
        game.addPlayer("P3");
        game.addPlayer("P4");
        game.start();

        // Simulate Bidding to get a winner
        Player bidder = game.getCurrentBidder();
        game.placeBid(bidder, 60, Suit.SPADES);

        // Others pass
        for (int i = 0; i < 3; i++) {
            game.pass(game.getCurrentBidder());
        }

        assertFalse(game.isBiddingActive());
        Player trickLeader = game.getCurrentPlayer();
        assertEquals(bidder, trickLeader, "Bid winner should lead the first trick");

        // Clear hands to ensure deterministic behavior for test
        for (Player p : game.getPlayers()) {
            List<Card> hand = p.getHand(); // Copy
            for (Card c : hand) {
                p.removeCard(c);
            }
        }

        // Set Partner Card (e.g., Ace of Hearts)
        Card partnerCard = new Card(Suit.HEARTS, Rank.ACE);
        game.setPartnerCard(trickLeader, partnerCard);
        assertEquals(partnerCard, game.getPartnerCard());

        // Play a Trick
        // Leader plays Ace of Spades (Trump)
        Card c1 = new Card(Suit.SPADES, Rank.ACE);
        // Force giving the card to the player for test purposes (in real game, deal is
        // random)
        trickLeader.receiveCard(c1);

        boolean move1 = game.playCard(trickLeader, c1);
        assertTrue(move1, "Leader should be able to play a card they have");

        // Determine next players
        List<Player> players = game.getPlayers();
        int leaderIdx = players.indexOf(trickLeader);
        Player p2 = players.get((leaderIdx + 1) % 4);
        Player p3 = players.get((leaderIdx + 2) % 4);
        Player p4 = players.get((leaderIdx + 3) % 4);

        // P2 has Spades, must follow suit
        Card c2 = new Card(Suit.SPADES, Rank.TWO);
        p2.receiveCard(c2);
        assertTrue(game.playCard(p2, c2));

        // P3 has no Spades, plays Hearts (Partner card holder maybe?)
        // Ensure P3 doesn't have spades
        // In this test setup, we just injected cards, so hand is empty otherwise or
        // random
        // If we rely on random deal, tests are flaky.
        // Better to clear hands or handle specific cards.
        // For unit test, checking logic is key.
        Card c3 = new Card(Suit.HEARTS, Rank.KING);
        p3.receiveCard(c3);
        assertTrue(game.playCard(p3, c3));

        // P4 plays Spades King
        Card c4 = new Card(Suit.SPADES, Rank.KING);
        p4.receiveCard(c4);
        assertTrue(game.playCard(p4, c4));

        // Trick complete. Winner should be Leader (Ace of Spades > King of Spades)
        // P3 played Hearts (non-trump, non-lead suit).
        // Trump is Spades.

        Player winner = game.getCurrentPlayer(); // Winner becomes next leader
        assertEquals(trickLeader, winner);
        assertEquals(4, winner.getWonCards().size());
    }

    @Test
    void testFollowSuitRule() {
        Game game = new Game();
        game.addPlayer("P1");
        game.addPlayer("P2");
        game.addPlayer("P3");
        game.addPlayer("P4");
        game.start();

        // Fast forward bidding
        Player bidder = game.getCurrentBidder();
        game.placeBid(bidder, 60, Suit.CLUBS);
        for (int i = 0; i < 3; i++)
            game.pass(game.getCurrentBidder());
        game.setPartnerCard(bidder, new Card(Suit.SPADES, Rank.ACE));

        // Clear hands
        for (Player p : game.getPlayers()) {
            List<Card> hand = p.getHand();
            for (Card c : hand) {
                p.removeCard(c);
            }
        }

        Player p1 = game.getCurrentPlayer();
        Card leadCard = new Card(Suit.HEARTS, Rank.FIVE);
        p1.receiveCard(leadCard);
        game.playCard(p1, leadCard);

        Player p2 = game.getCurrentPlayer();
        Card heartCard = new Card(Suit.HEARTS, Rank.SIX);
        Card clubCard = new Card(Suit.CLUBS, Rank.TWO);
        p2.receiveCard(heartCard);
        p2.receiveCard(clubCard);

        // Try to play Club when holding Heart (Lead suit is Heart)
        assertFalse(game.playCard(p2, clubCard), "Should not allow playing Club when holding Heart led suit");

        // Play Heart
        assertTrue(game.playCard(p2, heartCard));
    }

    @Test
    void testTrumpLogic() {
        Game game = new Game();
        game.addPlayer("P1");
        game.addPlayer("P2");
        game.addPlayer("P3");
        game.addPlayer("P4");
        game.start();

        // Setup: Bid Spades
        Player bidder = game.getCurrentBidder();
        game.placeBid(bidder, 60, Suit.SPADES);
        for (int i = 0; i < 3; i++)
            game.pass(game.getCurrentBidder());
        game.setPartnerCard(bidder, new Card(Suit.HEARTS, Rank.ACE));

        // Clear hands
        for (Player p : game.getPlayers()) {
            List<Card> hand = p.getHand();
            for (Card c : hand)
                p.removeCard(c);
        }

        List<Player> players = game.getPlayers();
        // Assume turn order is P1 (Bidder), P2, P3, P4
        Player p1 = game.getCurrentPlayer(); // Bidder
        Player p2 = players.get((players.indexOf(p1) + 1) % 4);
        Player p3 = players.get((players.indexOf(p1) + 2) % 4);
        Player p4 = players.get((players.indexOf(p1) + 3) % 4);

        // Trick:
        // P1 leads Hearts 10 (Non-Trump)
        Card c1 = new Card(Suit.HEARTS, Rank.TEN);
        p1.receiveCard(c1);
        game.playCard(p1, c1);

        // P2 follows Hearts King (Higher Non-Trump)
        Card c2 = new Card(Suit.HEARTS, Rank.KING);
        p2.receiveCard(c2);
        game.playCard(p2, c2);

        // P3 has no Hearts, Trumps with Spades 2
        Card c3 = new Card(Suit.SPADES, Rank.TWO);
        p3.receiveCard(c3);
        game.playCard(p3, c3);

        // P4 has no Hearts, Over-Trumps with Spades Ace
        Card c4 = new Card(Suit.SPADES, Rank.ACE);
        p4.receiveCard(c4);
        game.playCard(p4, c4);

        // Resolution:
        // C2 beats C1 (King > 10)
        // C3 beats C2 (Trump > Non-Trump)
        // C4 beats C3 (Higher Trump > Lower Trump)
        // Winner should be P4

        Player winner = game.getCurrentPlayer();
        assertEquals(p4, winner, "Player with highest trump should win the trick");
    }
}
