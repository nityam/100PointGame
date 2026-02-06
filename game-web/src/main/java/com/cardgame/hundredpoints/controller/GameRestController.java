package com.cardgame.hundredpoints.controller;

import com.cardgame.hundredpoints.dto.*;
import com.cardgame.hundredpoints.service.GameService;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for interacting with game instances over HTTP.
 * Exposes endpoints for managing players, bidding, and gameplay.
 */
@RestController
@RequestMapping("/api/games")
public class GameRestController {
    private final GameService gameService;

    /**
     * Initializes the controller with the game service.
     */
    public GameRestController(GameService gameService) {
        this.gameService = gameService;
    }

    /**
     * Creates a new game instance.
     * 
     * @return the unique game ID
     */
    @PostMapping
    public java.util.Map<String, String> createGame() {
        String id = gameService.createNewGame();
        return java.util.Collections.singletonMap("gameId", id);
    }

    /**
     * Retrieves the current state of a game.
     * 
     * @param id the game ID
     * @return the game status response
     */
    @GetMapping("/{id}")
    public GameResponse getGameState(@PathVariable @NonNull String id) {
        return gameService.getGameResponse(id);
    }

    /**
     * Adds a player to a game.
     * 
     * @param id   the game ID
     * @param name the name of the player to add
     * @return confirmation message
     */
    @PostMapping("/{id}/players")
    public java.util.Map<String, String> addPlayer(@PathVariable @NonNull String id, @RequestParam String name) {
        gameService.addPlayer(id, name);
        return java.util.Collections.singletonMap("message", "Player added: " + name);
    }

    /**
     * Removes a player from a game.
     * 
     * @param id   the game ID
     * @param name the name of the player to remove
     * @return confirmation message
     */
    @DeleteMapping("/{id}/players")
    public java.util.Map<String, String> removePlayer(@PathVariable @NonNull String id, @RequestParam String name) {
        gameService.removePlayer(id, name);
        return java.util.Collections.singletonMap("message", "Player removed: " + name);
    }

    /**
     * Starts the specified game.
     * 
     * @param id the game ID
     * @return confirmation message
     */
    @PostMapping("/{id}/start")
    public java.util.Map<String, String> startGame(@PathVariable @NonNull String id) {
        gameService.startGame(id);
        return java.util.Collections.singletonMap("message", "Game started");
    }

    /**
     * Places a bid for the current player in a game.
     * 
     * @param id      the game ID
     * @param request the bid request body
     * @return success or failure message
     */
    @PostMapping("/{id}/bid")
    public java.util.Map<String, Object> placeBid(@PathVariable @NonNull String id, @RequestBody BidRequest request) {
        boolean success = gameService.placeBid(id, request);
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("success", success);
        response.put("message", success ? "Bid processed" : "Bid failed");
        return response;
    }

    /**
     * Sets the partner card for the bid winner.
     * 
     * @param id         the game ID
     * @param playerName the name of the winner
     * @param request    the partner selection request
     * @return confirmation message
     */
    @PostMapping("/{id}/partner")
    public java.util.Map<String, String> setPartner(@PathVariable @NonNull String id, @RequestParam String playerName,
            @RequestBody PartnerRequest request) {
        gameService.setPartnerCard(id, playerName, request);
        return java.util.Collections.singletonMap("message", "Partner card set");
    }

    /**
     * Plays a card in a game.
     * 
     * @param id      the game ID
     * @param request the play request body
     * @return success or failure message
     */
    @PostMapping("/{id}/play")
    public java.util.Map<String, Object> playCard(@PathVariable @NonNull String id,
            @RequestBody PlayCardRequest request) {
        boolean success = gameService.playCardByIndex(id, request);
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("success", success);
        response.put("message", success ? "Card played" : "Play failed");
        return response;
    }
}
