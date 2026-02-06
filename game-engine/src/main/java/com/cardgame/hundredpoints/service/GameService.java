package com.cardgame.hundredpoints.service;

import com.cardgame.hundredpoints.dto.BidRequest;
import com.cardgame.hundredpoints.dto.GameResponse;
import com.cardgame.hundredpoints.dto.PartnerRequest;
import com.cardgame.hundredpoints.dto.PlayCardRequest;
import com.cardgame.hundredpoints.dto.PlayerDTO;
import com.cardgame.hundredpoints.model.Card;
import com.cardgame.hundredpoints.model.Game;
import com.cardgame.hundredpoints.model.GameStatus;
import com.cardgame.hundredpoints.model.Player;
import com.cardgame.hundredpoints.model.Rank;
import com.cardgame.hundredpoints.model.Suit;
import com.cardgame.hundredpoints.repository.GameRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service layer for managing multiple game instances.
 * Provides an abstraction for controllers to interact with the game engine.
 */
@Service
@Transactional
public class GameService {
    @Autowired
    private GameRepository gameRepository;

    /**
     * Creates a new game instance and returns its unique ID.
     * 
     * @return the generated game ID
     */
    @NonNull
    public String createNewGame() {
        String id = UUID.randomUUID().toString();
        Game game = new Game();
        game.setId(id);
        gameRepository.save(game);
        return Objects.requireNonNull(id);
    }

    /**
     * Retrieves a game instance by its ID.
     * 
     * @param gameId the ID of the game
     * @return the game instance
     * @throws IllegalArgumentException if the game is not found
     */
    public Game getGame(@NonNull String gameId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Game not found: " + gameId));
        game.checkInactivity();
        if (game.getStatus() == GameStatus.ABORTED) {
            gameRepository.save(game);
        }
        return game;
    }

    /**
     * Retrieves the state of a game formatted as a response DTO.
     * 
     * @param gameId the ID of the game
     * @return the game response DTO
     */
    public GameResponse getGameResponse(@NonNull String gameId) {
        Game game = getGame(gameId);
        GameResponse response = new GameResponse();
        response.setGameId(gameId);
        response.setStatus(game.getStatus());

        response.setPlayers(game.getPlayers().stream()
                .map(p -> new PlayerDTO(p.getName(),
                        p.getHand().stream().map(Card::toString).collect(Collectors.toList()),
                        game.calculateScore(p)))
                .collect(Collectors.toList()));

        Player current = game.getCurrentPlayer();
        response.setCurrentTurnPlayer(current != null ? current.getName() : null);

        if (game.getStatus() == GameStatus.COMPLETED) {
            response.setResult(game.getGameResult());
        }

        if (game.getCurrentBid() != null) {
            response.setWinningBid(game.getCurrentBid().getAmount() + " " + game.getCurrentBid().getTrumpSuit());
            response.setTrumpSuit(game.getCurrentBid().getTrumpSuit().name());
        }

        if (game.getPartnerCard() != null) {
            response.setPartnerCard(game.getPartnerCard().toString());

            // Find partner by checking trick history
            Player partner = null;
            for (com.cardgame.hundredpoints.gameplay.Trick trick : game.getCurrentTrickHistory()) {
                for (java.util.Map.Entry<Player, Card> entry : trick.getCardsPlayed().entrySet()) {
                    if (entry.getValue().equals(game.getPartnerCard())) {
                        partner = entry.getKey();
                        break;
                    }
                }
                if (partner != null)
                    break;
            }

            if (partner != null) {
                response.setPartnerDisclosed(true);
                response.setPartnerName(partner.getName());
            }
        }

        // Populate current trick state
        Map<String, String> currentTrickMap = new java.util.HashMap<>();
        for (java.util.Map.Entry<Player, Card> entry : game.getCurrentTrickDetails().entrySet()) {
            currentTrickMap.put(entry.getKey().getName(), entry.getValue().toString());
        }
        response.setCurrentTrick(currentTrickMap);

        return response;
    }

    /**
     * Adds a player by name to a specific game.
     * 
     * @param gameId the game ID
     * @param name   the player name
     */
    public void addPlayer(@NonNull String gameId, String name) {
        Game game = getGame(gameId);
        game.addPlayer(name);
        gameRepository.save(game);
    }

    /**
     * Removes a player from a specific game.
     * 
     * @param gameId the game ID
     * @param name   the player name
     */
    public void removePlayer(@NonNull String gameId, String name) {
        getGame(gameId).removePlayer(name);
    }

    /**
     * Transitions a game from waiting to the bidding phase.
     * 
     * @param gameId the game ID
     */
    public void startGame(@NonNull String gameId) {
        Game game = getGame(gameId);
        game.start();
        gameRepository.save(game);
    }

    /**
     * Processes a bid or a pass for a player in a game.
     * 
     * @param gameId  the game ID
     * @param request the bid request (amount=null implies a pass)
     * @return true if the action was successful
     */
    public boolean placeBid(@NonNull String gameId, BidRequest request) {
        Game game = getGame(gameId);
        Player player = findPlayer(game, request.getPlayerName());
        if (request.getAmount() == null) {
            game.pass(player);
            gameRepository.save(game);
            return true;
        }
        boolean success = game.placeBid(player, request.getAmount(), Suit.valueOf(request.getSuit().toUpperCase()));
        if (success) {
            gameRepository.save(game);
        }
        return success;
    }

    /**
     * Sets the partner card for the bid winner in a game.
     * 
     * @param gameId     the game ID
     * @param playerName the name of the bid winner
     * @param request    the partner selection request
     */
    public void setPartnerCard(@NonNull String gameId, String playerName, PartnerRequest request) {
        Game game = getGame(gameId);
        Player player = findPlayer(game, playerName);
        game.setPartnerCard(player, new Card(Suit.valueOf(request.getSuit().toUpperCase()),
                Rank.valueOf(request.getRank().toUpperCase())));
        gameRepository.save(game);
    }

    /**
     * Plays a card by its index in the player's valid card list.
     * 
     * @param gameId  the game ID
     * @param request the play request
     * @return true if the play was successful
     */
    public boolean playCardByIndex(@NonNull String gameId, PlayCardRequest request) {
        Game game = getGame(gameId);
        Player player = findPlayer(game, request.getPlayerName());
        List<Card> validCards = game.getValidCards(player);
        if (request.getCardIndex() < 0 || request.getCardIndex() >= validCards.size()) {
            throw new IllegalArgumentException("Invalid card index");
        }
        boolean success = game.playCard(player, validCards.get(request.getCardIndex()));
        if (success) {
            gameRepository.save(game);
        }
        return success;
    }

    /**
     * Legacy/Internal method to play a card by its string representation.
     */
    public boolean playCard(@NonNull String gameId, String playerName, String cardString) {
        Game game = getGame(gameId);
        Player player = findPlayer(game, playerName);
        Card card = parseCard(game, cardString, player);
        return game.playCard(player, card);
    }

    /**
     * Finds a player by name within a game instance.
     */
    private Player findPlayer(Game game, String name) {
        return game.getPlayers().stream()
                .filter(p -> p.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + name));
    }

    /**
     * Parses a string into a Card object existing in the player's hand.
     */
    private Card parseCard(Game game, String cardString, Player player) {
        return player.getHand().stream()
                .filter(c -> c.toString().equalsIgnoreCase(cardString))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Card not in hand: " + cardString));
    }
}
