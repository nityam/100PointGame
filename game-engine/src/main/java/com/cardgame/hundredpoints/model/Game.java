package com.cardgame.hundredpoints.model;

import com.cardgame.hundredpoints.bidding.Bid;
import com.cardgame.hundredpoints.bidding.BiddingManager;
import com.cardgame.hundredpoints.gameplay.GameplayManager;
import com.cardgame.hundredpoints.gameplay.Trick;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import java.util.ArrayList;
import java.util.List;

/**
 * Core engine class representing a single game of Hundred Points.
 * Manages players, bidding, and gameplay phases.
 */
@Entity
@Table(name = "games")
public class Game {
    @Id
    private String id;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "game_id")
    private List<Player> players;

    private int dealerIndex;

    @Enumerated(EnumType.STRING)
    private GameStatus status;

    @Transient
    private Deck deck;

    @Transient
    private BiddingManager biddingManager;

    @Transient
    private GameplayManager gameplayManager;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "winning_bid_amount")),
            @AttributeOverride(name = "trumpSuit", column = @Column(name = "winning_bid_trump_suit"))
    })
    private Bid winningBid;

    @ManyToMany
    @JoinTable(name = "game_passed_players", joinColumns = @JoinColumn(name = "game_id"), inverseJoinColumns = @JoinColumn(name = "player_id"))
    private List<Player> passedPlayers = new ArrayList<>();

    private int currentTurnIndex;

    @Enumerated(EnumType.STRING)
    private Suit trumpSuit;

    @ManyToOne
    @JoinColumn(name = "declarer_id")
    private Player declarer;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "suit", column = @Column(name = "partner_card_suit")),
            @AttributeOverride(name = "rank", column = @Column(name = "partner_card_rank"))
    })
    private Card partnerCard;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "current_trick_id")
    private Trick currentTrick;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "game_id")
    private List<Trick> trickHistory = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "current_turn_player_id")
    private Player currentTurnPlayer;

    private LocalDateTime startedAt;
    private LocalDateTime lastActivityAt;

    private static final int NUM_PLAYERS = 4;

    /**
     * Initializes a new game with a standard deck and no players.
     */
    public Game() {
        this.deck = new Deck();
        this.players = new ArrayList<>();
        this.dealerIndex = 0;
        this.status = GameStatus.WAITING_FOR_PLAYERS;
        this.lastActivityAt = LocalDateTime.now();
    }

    @PostLoad
    private void postLoad() {
        this.deck = new Deck();
        this.biddingManager = new BiddingManager(players);
        this.biddingManager.restoreState(winningBid, passedPlayers, status == GameStatus.BIDDING, currentTurnIndex,
                dealerIndex);

        this.gameplayManager = new GameplayManager(players, trumpSuit, currentTurnPlayer);
        this.gameplayManager.restoreState(trumpSuit, partnerCard, currentTurnPlayer, currentTrick, trickHistory);
    }

    @PrePersist
    @PreUpdate
    private void prePersist() {
        if (biddingManager != null) {
            this.winningBid = biddingManager.getCurrentBid();
            this.passedPlayers.clear();
            this.passedPlayers.addAll(biddingManager.getPassedPlayers());
            if (status == GameStatus.BIDDING) {
                this.currentTurnIndex = biddingManager.getCurrentTurnIndex();
                this.dealerIndex = biddingManager.getDealerIndex();
                this.currentTurnPlayer = biddingManager.getCurrentBidder();
            }
        }
        if (gameplayManager != null) {
            this.trumpSuit = gameplayManager.getTrumpSuit();
            this.partnerCard = gameplayManager.getPartnerCard();
            this.currentTurnPlayer = gameplayManager.getCurrentTurnPlayer();
            this.currentTrick = gameplayManager.getCurrentTrick();
            this.trickHistory.clear();
            this.trickHistory.addAll(gameplayManager.getTrickHistory());
        }
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    /**
     * Adds a player to the game if it is in the waiting phase.
     * 
     * @param name the player's name
     * @throws IllegalStateException if the game is full or already started
     */
    public void addPlayer(String name) {
        if (status != GameStatus.WAITING_FOR_PLAYERS) {
            throw new IllegalStateException("Cannot add players after game started");
        }
        if (players.size() >= NUM_PLAYERS) {
            throw new IllegalStateException("Game is full");
        }
        players.add(new Player(name));
    }

    /**
     * Removes a player from the game if it is in the waiting phase.
     * 
     * @param name the player's name to remove
     * @throws IllegalStateException if the game has already started
     */
    public void removePlayer(String name) {
        if (status != GameStatus.WAITING_FOR_PLAYERS) {
            throw new IllegalStateException("Cannot remove players after game started");
        }
        players.removeIf(p -> p.getName().equals(name));
    }

    /**
     * Starts the game, shuffles the deck, deals cards, and moves to BIDDING phase.
     * 
     * @throws IllegalStateException if exactly 4 players are not present
     */
    public void start() {
        if (players.size() != NUM_PLAYERS) {
            throw new IllegalStateException("Need " + NUM_PLAYERS + " players to start");
        }
        deck.reset();
        deck.shuffle();
        deal();
        this.status = GameStatus.BIDDING;
        this.startedAt = LocalDateTime.now();
        this.lastActivityAt = LocalDateTime.now();
        startBidding();
    }

    /**
     * Internal method to deal 13 cards to each player.
     */
    public void deal() {
        while (deck.remainingCards() > 0) {
            for (int i = 0; i < NUM_PLAYERS; i++) {
                int playerIndex = (dealerIndex + 1 + i) % NUM_PLAYERS;
                if (deck.remainingCards() > 0) {
                    players.get(playerIndex).receiveCard(deck.deal());
                }
            }
        }
        for (Player p : players) {
            p.sortHand();
        }
    }

    /**
     * Sets the starting dealer for the game.
     * 
     * @param index the player index
     */
    public void setDealer(int index) {
        if (index < 0 || index >= NUM_PLAYERS) {
            throw new IllegalArgumentException("Invalid dealer index");
        }
        this.dealerIndex = index;
    }

    /**
     * Initializes the BiddingManager and starts the bidding sequence.
     */
    public void startBidding() {
        this.biddingManager = new BiddingManager(players);
        this.biddingManager.startBidding(dealerIndex);
        this.gameplayManager = null;
    }

    /**
     * Places a bid for the current bidding player.
     * 
     * @param player the player attempting to bid
     * @param amount the bid amount
     * @param suit   the proposed trump suit
     * @return true if the bid was accepted
     */
    public boolean placeBid(Player player, int amount, Suit suit) {
        validateTurn(player, GameStatus.BIDDING);
        boolean success = biddingManager.placeBid(player, amount, suit);
        this.lastActivityAt = LocalDateTime.now();
        checkPhaseTransition();
        return success;
    }

    /**
     * Skips bidding for the current player.
     * 
     * @param player the player passing
     */
    public void pass(Player player) {
        validateTurn(player, GameStatus.BIDDING);
        biddingManager.pass(player);
        this.lastActivityAt = LocalDateTime.now();
        checkPhaseTransition();
    }

    /**
     * Validates that it is the correct player's turn and the correct game phase.
     */
    private void validateTurn(Player player, GameStatus expectedStatus) {
        if (this.status != expectedStatus) {
            throw new IllegalStateException("Invalid game phase: " + status + ". Expected: " + expectedStatus);
        }
        Player current = getCurrentPlayer();
        if (current == null || !current.equals(player)) {
            throw new IllegalStateException("It is not " + player.getName() + "'s turn");
        }
    }

    /**
     * Checks if the bidding phase is over and transitions to PARTNER_SELECTION.
     */
    private void checkPhaseTransition() {
        if (!biddingManager.isBiddingActive() && status == GameStatus.BIDDING) {
            Player winner = biddingManager.getWinner();
            if (winner != null) {
                this.status = GameStatus.PARTNER_SELECTION;
                Bid winningBid = biddingManager.getCurrentBid();
                this.gameplayManager = new GameplayManager(players, winningBid.getTrumpSuit(), winner);
            } else {
                // If all passed, eventually restart or redeal
                this.status = GameStatus.COMPLETED;
            }
        }
    }

    /**
     * Assigns the partner card as chosen by the bid winner.
     * 
     * @param player the bid winner
     * @param card   the card that will identify the partner
     */
    public void setPartnerCard(Player player, Card card) {
        validateTurn(player, GameStatus.PARTNER_SELECTION);
        if (gameplayManager != null) {
            gameplayManager.setPartnerCard(card);
            this.status = GameStatus.GAMEPLAY;
            this.lastActivityAt = LocalDateTime.now();
        }
    }

    /**
     * Returns the partner card for the current game.
     * 
     * @return the card object
     */
    public Card getPartnerCard() {
        if (gameplayManager != null) {
            return gameplayManager.getPartnerCard();
        }
        return null;
    }

    /**
     * Plays a card for the current player in the gameplay phase.
     * 
     * @param player the player playing the card
     * @param card   the card to play
     * @return true if the move was valid and processed
     */
    public boolean playCard(Player player, Card card) {
        validateTurn(player, GameStatus.GAMEPLAY);
        boolean success = gameplayManager.playCard(player, card);
        this.lastActivityAt = LocalDateTime.now();
        if (gameplayManager.isGameComplete()) {
            this.status = GameStatus.COMPLETED;
        }
        return success;
    }

    /**
     * Checks if the game has been inactive for too long and aborts it if necessary.
     */
    public void checkInactivity() {
        if (status == GameStatus.COMPLETED || status == GameStatus.ABORTED
                || status == GameStatus.WAITING_FOR_PLAYERS) {
            return;
        }
        if (lastActivityAt != null && ChronoUnit.MINUTES.between(lastActivityAt, LocalDateTime.now()) >= 5) {
            this.status = GameStatus.ABORTED;
        }
    }

    // --- Getters for State ---

    /**
     * Returns the player whose turn it is to bid.
     * 
     * @return player or null
     */
    public Player getCurrentBidder() {
        if (biddingManager != null && biddingManager.isBiddingActive()) {
            return biddingManager.getCurrentBidder();
        }
        return null;
    }

    /**
     * Returns the player whose turn it is currently (either bidding or gameplay).
     * 
     * @return player or null
     */
    public Player getCurrentPlayer() {
        if (biddingManager != null && biddingManager.isBiddingActive()) {
            return biddingManager.getCurrentBidder();
        }
        if (gameplayManager != null) {
            return gameplayManager.getCurrentTurnPlayer();
        }
        return null;
    }

    /**
     * Returns the current winning bid.
     * 
     * @return bid object or null
     */
    public Bid getCurrentBid() {
        return (biddingManager != null) ? biddingManager.getCurrentBid() : null;
    }

    /**
     * Checks if all tricks have been played.
     * 
     * @return true if complete
     */
    public boolean isGameComplete() {
        return gameplayManager != null && gameplayManager.isGameComplete();
    }

    /**
     * Formats the final game results into a readable string.
     * 
     * @return the game summary
     */
    public String getGameResult() {
        if (!isGameComplete())
            return "Game in progress";

        Player bidder = biddingManager.getWinner();
        Player partner = null;
        Card pCard = getPartnerCard();

        // Identify partner by searching trick history for who played the partner card
        if (pCard != null) {
            for (com.cardgame.hundredpoints.gameplay.Trick trick : gameplayManager.getTrickHistory()) {
                for (java.util.Map.Entry<Player, Card> entry : trick.getCardsPlayed().entrySet()) {
                    if (entry.getValue().equals(pCard)) {
                        partner = entry.getKey();
                        break;
                    }
                }
                if (partner != null)
                    break;
            }
        }

        int teamTotal = gameplayManager.calculateScore(bidder);
        if (partner != null && !partner.equals(bidder)) {
            teamTotal += gameplayManager.calculateScore(partner);
        }

        int bidAmount = getCurrentBid().getAmount();
        boolean bidSuccessful = teamTotal >= bidAmount;

        StringBuilder sb = new StringBuilder();
        sb.append("Result: ").append(bidSuccessful ? "BID SUCCESSFUL" : "BID FAILED").append("\n");
        sb.append("Bid: ").append(bidAmount).append(" | Team Score: ").append(teamTotal).append("\n");
        sb.append("Bidder: ").append(bidder.getName()).append("\n");
        if (partner != null && !partner.equals(bidder)) {
            sb.append("Partner: ").append(partner.getName()).append(" (held ").append(pCard.getRank()).append(" of ")
                    .append(pCard.getSuit()).append(")\n");
        } else {
            sb.append("Partner: None (Bidder played alone)\n");
        }

        sb.append("\nIndividual Scores:\n");
        for (Player p : players) {
            sb.append(p.getName()).append(": ").append(gameplayManager.calculateScore(p)).append("\n");
        }

        return sb.toString();
    }

    /**
     * Checks if bidding is still in progress.
     * 
     * @return true if bidding
     */
    public boolean isBiddingActive() {
        return (biddingManager != null) && biddingManager.isBiddingActive();
    }

    /**
     * Returns the list of all participating players.
     * 
     * @return list of players
     */
    public List<Player> getPlayers() {
        return players;
    }

    /**
     * Returns the cards played in the current trick.
     * 
     * @return list of cards
     */
    public List<Card> getCurrentTrick() {
        if (gameplayManager != null && gameplayManager.getCurrentTrick() != null) {
            return new ArrayList<>(gameplayManager.getCurrentTrick().getCardsPlayed().values());
        }
        return new ArrayList<>();
    }

    /**
     * Returns the list of valid cards a player can play based on follow-suit rules.
     * 
     * @param player the player playing
     * @return list of valid card objects
     */
    public List<Card> getValidCards(Player player) {
        if (gameplayManager == null)
            return new ArrayList<>();

        List<Card> hand = player.getHand();
        Suit leadSuit = gameplayManager.getCurrentTrick().getLeadSuit();

        if (leadSuit == null)
            return new ArrayList<>(hand); // Lead anything

        List<Card> followSuitCards = hand.stream()
                .filter(c -> c.getSuit() == leadSuit)
                .collect(java.util.stream.Collectors.toList());

        if (followSuitCards.isEmpty())
            return new ArrayList<>(hand); // Can't follow, play anything
        return followSuitCards;
    }

    /**
     * Calculates the total points won by a specific player.
     * 
     * @param player the player to score
     * @return the total points
     */
    public int calculateScore(Player player) {
        if (gameplayManager == null)
            return 0;
        return gameplayManager.calculateScore(player);
    }

    /**
     * Returns the current status of the game phase.
     * 
     * @return status enum
     */
    public GameStatus getStatus() {
        return status;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    /**
     * Internal helper for service to get trick history.
     */
    public List<com.cardgame.hundredpoints.gameplay.Trick> getCurrentTrickHistory() {
        if (gameplayManager == null)
            return new ArrayList<>();
        return gameplayManager.getTrickHistory();
    }

    /**
     * Internal helper for service to get current trick details.
     */
    public java.util.Map<Player, Card> getCurrentTrickDetails() {
        if (gameplayManager == null || gameplayManager.getCurrentTrick() == null)
            return new java.util.HashMap<>();
        return gameplayManager.getCurrentTrick().getCardsPlayed();
    }
}
