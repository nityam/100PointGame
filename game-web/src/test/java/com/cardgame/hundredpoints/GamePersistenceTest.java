package com.cardgame.hundredpoints;

import com.cardgame.hundredpoints.model.Game;
import com.cardgame.hundredpoints.repository.GameRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class GamePersistenceTest {

    @Autowired
    private GameRepository gameRepository;

    @Test
    @Transactional
    public void testSaveAndLoadGame() {
        Game game = new Game();
        game.setId("test-game-1");
        game.addPlayer("Alice");
        game.addPlayer("Bob");
        game.addPlayer("Charlie");
        game.addPlayer("David");

        gameRepository.save(game);

        Game loaded = gameRepository.findById("test-game-1").orElse(null);
        assertNotNull(loaded);
        assertEquals(4, loaded.getPlayers().size());
        assertEquals("Alice", loaded.getPlayers().get(0).getName());
    }
}
