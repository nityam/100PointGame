package com.cardgame.hundredpoints.repository;

import com.cardgame.hundredpoints.model.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Game entities.
 */
@Repository
public interface GameRepository extends JpaRepository<Game, String> {
}
