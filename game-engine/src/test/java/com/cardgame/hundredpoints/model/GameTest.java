package com.cardgame.hundredpoints.model;

import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

public class GameTest {

    @Test
    void testGameInitialization() {
        Game game = new Game();
        addPlayers(game);
        List<Player> players = game.getPlayers();
        assertEquals(4, players.size(), "Should have 4 players");
        assertEquals("P1", players.get(0).getName());
    }

    @Test
    void testDeal() {
        Game game = new Game();
        addPlayers(game);
        game.start();

        List<Player> players = game.getPlayers();
        Set<Card> allCards = new HashSet<>();

        for (Player player : players) {
            assertEquals(13, player.getHandSize(), "Each player should have 13 cards");
            allCards.addAll(player.getHand());
        }

        assertEquals(52, allCards.size(), "All 52 cards should be distributed uniquely");
    }

    @Test
    void testBiddingTurnRotation() {
        Game game = new Game();
        addPlayers(game);
        game.start();

        // Check dealer is P1 (index 0), so first bidder should be P2
        game.setDealer(0);
        game.startBidding(); // restarts bidding with specific dealer

        Player p2 = game.getPlayers().get(1);
        assertEquals(p2, game.getCurrentPlayer(), "P2 should be the first bidder");

        // P2 passes
        game.pass(p2);

        // Should rotate to P3
        Player p3 = game.getPlayers().get(2);
        assertEquals(p3, game.getCurrentPlayer(), "Turn should rotate to P3");
    }

    @Test
    void testAllPass() {
        Game game = new Game();
        addPlayers(game);
        game.start();
        game.setDealer(0);
        game.startBidding();

        // P2, P3, P4, P1 pass
        // P2, P3, P4 pass
        game.pass(game.getPlayers().get(1));
        game.pass(game.getPlayers().get(2));
        game.pass(game.getPlayers().get(3));

        // Dealer (P1) attempts to pass
        game.pass(game.getPlayers().get(0));

        // Bidding should still be active because Dealer cannot pass if all others
        // passed
        assertTrue(game.isBiddingActive(), "Bidding should remain active as dealer pass is rejected");
        assertEquals(game.getPlayers().get(0), game.getCurrentPlayer(), "Turn should remain with Dealer");
        assertNotEquals(GameStatus.COMPLETED, game.getStatus(), "Game should not be COMPLETED");
    }

    private void addPlayers(Game game) {
        game.addPlayer("P1");
        game.addPlayer("P2");
        game.addPlayer("P3");
        game.addPlayer("P4");
    }
}
