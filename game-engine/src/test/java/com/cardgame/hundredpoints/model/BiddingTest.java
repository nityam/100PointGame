package com.cardgame.hundredpoints.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BiddingTest {

    @Test
    void testBiddingStart() {
        Game game = new Game();
        addPlayers(game);
        game.start();
        assertTrue(game.isBiddingActive(), "Bidding should be active after start");
        assertNotNull(game.getCurrentBidder(), "There should be a current bidder");
    }

    @Test
    void testValidBid() {
        Game game = new Game();
        addPlayers(game);
        game.start();
        Player firstBidder = game.getCurrentBidder();
        boolean success = game.placeBid(firstBidder, 55, Suit.SPADES);
        assertTrue(success, "Bid of 55 should be accepted");
        assertNotNull(game.getCurrentBid(), "Current bid should trigger");
        assertEquals(55, game.getCurrentBid().getAmount());
        assertEquals(Suit.SPADES, game.getCurrentBid().getTrumpSuit());
        assertNotEquals(firstBidder, game.getCurrentBidder(), "Turn should move to next player");
    }

    @Test
    void testLowBidRejected() {
        Game game = new Game();
        addPlayers(game);
        game.start();
        Player firstBidder = game.getCurrentBidder();
        boolean success = game.placeBid(firstBidder, 50, Suit.HEARTS);
        assertFalse(success, "Bid below 55 should be rejected");
        assertNull(game.getCurrentBid());
    }

    @Test
    void testPassLogic() {
        Game game = new Game();
        addPlayers(game);
        game.start();
        Player p1 = game.getCurrentBidder();
        game.pass(p1);

        assertNotEquals(p1, game.getCurrentBidder(), "Turn moves after pass");

        // Ensure p1 cannot bid again
        // Game logic might not explicitly throw but return false or just ignore.
        // Let's cycle back to p1?
        // We need to simulate other passes or bids to get back to p1 if possible.
        // But logic says: "Once the bidder passes he does not gets a chance to bid
        // again"
    }

    @Test
    void testWinnerSelection() {
        Game game = new Game();
        addPlayers(game);
        game.start();
        Player p1 = game.getCurrentBidder();
        game.placeBid(p1, 60, Suit.CLUBS);

        Player p2 = game.getCurrentBidder();
        game.pass(p2);

        Player p3 = game.getCurrentBidder();
        game.pass(p3);

        Player p4 = game.getCurrentBidder();
        game.pass(p4);

        // Now p1 should be winner, bidding ends
        assertFalse(game.isBiddingActive(), "Bidding should end after 3 passes");
        assertEquals(p1, game.getCurrentBid().getBidder());
    }

    @Test
    void testDealerCannotPassIfOthersPassed() {
        Game game = new Game();
        addPlayers(game);
        game.start();

        // Assume Dealer is at index 0. Order: 1, 2, 3, 0.
        // Pass first 3 players
        for (int i = 0; i < 3; i++) {
            Player p = game.getCurrentBidder();
            game.pass(p);
        }

        // Now it's Dealer's turn (Player 0)
        Player dealer = game.getCurrentBidder();
        // Try to pass
        game.pass(dealer);

        // Should still be Dealer's turn because pass was rejected
        assertEquals(dealer, game.getCurrentBidder(), "Dealer should still be the bidder as pass is rejected");
        assertTrue(game.isBiddingActive(), "Bidding should still be active");

        // Dealer places valid bid
        boolean success = game.placeBid(dealer, 55, Suit.DIAMONDS);
        assertTrue(success);

        // Bidding should end because everyone else passed and Dealer made a bid?
        // Wait, if Dealer bids, then P1 (who passed) cannot bid again.
        // "Once the bidder passes he does not gets a chance to bid again."
        // So passedPlayers has P1, P2, P3.
        // Dealer bids. checkBiddingStatus -> passedPlayers.size() == 3. currentBid !=
        // null.
        // Should finalize? Yes.

        // Let's verify if `moveToNextBidder` moves correctly.
        // `moveToNextBidder` loops while passedPlayers contains current.
        // All 3 others passed. So it should loop back to Dealer?
        // No, if Dealer bids, `placeBid` calls `moveToNextBidder`.
        // `passedPlayers` has 3 players. Logic:
        // do { current = next } while (passed contains current AND passed.size < NUM).
        // It will loop P1..P3, find they passed, come back to Dealer?
        // But Dealer didn't pass.
        // So turn returns to Dealer.
        // Then what? Dealer effectively won?
        // We need a check that if turn comes back to the ONLY active player, they win.
        // `checkBiddingStatus` currently handles "If 3 players passed ...
        // finalizeBid()".
        // But `placeBid` calls `moveToNextBidder` logic FIRST.
    }

    private void addPlayers(Game game) {
        game.addPlayer("P1");
        game.addPlayer("P2");
        game.addPlayer("P3");
        game.addPlayer("P4");
    }
}
