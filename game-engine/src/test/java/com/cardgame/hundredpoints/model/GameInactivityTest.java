package com.cardgame.hundredpoints.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class GameInactivityTest {

    @Test
    void testGameAbortedAfter5Minutes() {
        Game game = new Game();
        // Simulate game started 6 minutes ago
        try {
            java.lang.reflect.Field lastActivityField = Game.class.getDeclaredField("lastActivityAt");
            lastActivityField.setAccessible(true);
            lastActivityField.set(game, LocalDateTime.now().minusMinutes(6));

            // Set status to BIDDING to allow abortion (initial status is
            // WAITING_FOR_PLAYERS which might be ignored if strict, but let's check)
            // Wait, waiting for players is IGNORED in checkInactivity. So we must advance
            // state.
            // But we can't easily advance state without players.
            // Let's rely on reflection to set status if needed, or add players and start.

            game.addPlayer("P1");
            game.addPlayer("P2");
            game.addPlayer("P3");
            game.addPlayer("P4");
            game.start();

            // Re-set time after start() resets it
            lastActivityField.set(game, LocalDateTime.now().minusMinutes(6));

            game.checkInactivity();

            assertEquals(GameStatus.ABORTED, game.getStatus());

        } catch (Exception e) {
            fail("Exception during test: " + e.getMessage());
        }
    }

    @Test
    void testGameActiveWithin5Minutes() {
        Game game = new Game();
        game.addPlayer("P1");
        game.addPlayer("P2");
        game.addPlayer("P3");
        game.addPlayer("P4");
        game.start();

        // Default is now()
        game.checkInactivity();

        assertEquals(GameStatus.BIDDING, game.getStatus());
    }
}
