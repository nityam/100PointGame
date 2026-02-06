package com.cardgame.hundredpoints.gameplay;

import com.cardgame.hundredpoints.model.Card;
import com.cardgame.hundredpoints.model.Player;
import com.cardgame.hundredpoints.model.Suit;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages the main gameplay phase, including trick resolution and turn
 * progression.
 */
public class GameplayManager {
    private final List<Player> players;
    private final List<Trick> trickHistory;
    private Trick currentTrick;
    private Suit trumpSuit;
    private Card partnerCard;
    private Player currentTurnPlayer;
    private final GameCardComparator comparator;

    /**
     * Initializes the manager for the gameplay phase.
     * 
     * @param players     list of players
     * @param trumpSuit   the decided trump suit
     * @param startPlayer the player who leads the first trick
     */
    public GameplayManager(List<Player> players, Suit trumpSuit, Player startPlayer) {
        this.players = players;
        this.trumpSuit = trumpSuit;
        this.currentTurnPlayer = startPlayer;
        this.trickHistory = new ArrayList<>();
        this.currentTrick = new Trick();
        this.comparator = new StandardGameComparator();
    }

    /**
     * Restores the gameplay manager's state from persistent fields.
     */
    public void restoreState(Suit trumpSuit, Card partnerCard, Player currentTurnPlayer, Trick currentTrick,
            List<Trick> trickHistory) {
        this.trumpSuit = trumpSuit;
        this.partnerCard = partnerCard;
        this.currentTurnPlayer = currentTurnPlayer;
        this.currentTrick = currentTrick;
        this.trickHistory.clear();
        this.trickHistory.addAll(trickHistory);
    }

    /**
     * Sets the partner card for the current game.
     * 
     * @param card the card to set
     */
    public void setPartnerCard(Card card) {
        this.partnerCard = card;
    }

    /**
     * Returns the partner card.
     * 
     * @return the card
     */
    public Card getPartnerCard() {
        return partnerCard;
    }

    /**
     * Processes a card play by a player.
     * 
     * @param player the player playing
     * @param card   the card played
     * @return true if the play was successful
     */
    public boolean playCard(Player player, Card card) {
        if (!player.equals(currentTurnPlayer))
            return false;
        if (!player.getHand().contains(card))
            return false;

        // Check follow suit rule
        if (currentTrick.getLeadSuit() != null) {
            Suit leadSuit = currentTrick.getLeadSuit();
            if (card.getSuit() != leadSuit && player.hasSuit(leadSuit)) {
                return false; // Must follow suit
            }
        }

        player.removeCard(card);
        currentTrick.addCard(player, card);

        if (currentTrick.isComplete(players.size())) {
            resolveTrick();
        } else {
            moveToNextPlayer();
        }
        return true;
    }

    /**
     * Moves turn to the next player in sequence.
     */
    private void moveToNextPlayer() {
        int currentIndex = players.indexOf(currentTurnPlayer);
        currentTurnPlayer = players.get((currentIndex + 1) % players.size());
    }

    /**
     * Resolves the current trick, allocates cards to winner, and sets next leader.
     */
    private void resolveTrick() {
        Player winner = currentTrick.resolveWinner(trumpSuit, comparator);
        winner.addWonCards(new ArrayList<>(currentTrick.getCardsPlayed().values()));

        trickHistory.add(currentTrick);
        currentTrick = new Trick();
        currentTurnPlayer = winner; // Winner leads next trick
    }

    /**
     * Returns the current trick object.
     * 
     * @return trick
     */
    public Trick getCurrentTrick() {
        return currentTrick;
    }

    /**
     * Returns the player whose turn it is.
     * 
     * @return player
     */
    public Player getCurrentTurnPlayer() {
        return currentTurnPlayer;
    }

    /**
     * Returns the history of completed tricks.
     * 
     * @return list of tricks
     */
    public List<Trick> getTrickHistory() {
        return new ArrayList<>(trickHistory);
    }

    /**
     * Checks if all 13 tricks have been played.
     * 
     * @return true if complete
     */
    public boolean isGameComplete() {
        return trickHistory.size() == 13;
    }

    /**
     * Calculates the total points from won cards for a player.
     * 
     * @param player the player to score
     * @return total points
     */
    public int calculateScore(Player player) {
        return player.getWonCards().stream()
                .mapToInt(this::getCardPoints)
                .sum();
    }

    /**
     * Defines point values for specific cards (ACE/TEN=10, FIVE=5).
     * 
     * @param card the card to value
     * @return points
     */
    public int getCardPoints(Card card) {
        switch (card.getRank()) {
            case ACE:
            case TEN:
                return 10;
            case FIVE:
                return 5;
            default:
                return 0;
        }
    }

    /**
     * Returns total number of tricks completed.
     * 
     * @return number of tricks
     */
    public int getTotalTricks() {
        return trickHistory.size();
    }

    public Suit getTrumpSuit() {
        return trumpSuit;
    }

    public Player getDeclarer() {
        // In this game, declarer is the winner of bidding.
        // We might need to store it explicitly or get it from manager.
        return null; // Should be handled in Game sync if needed.
    }
}
