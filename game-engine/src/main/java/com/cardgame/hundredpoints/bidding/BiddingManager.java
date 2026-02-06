package com.cardgame.hundredpoints.bidding;

import com.cardgame.hundredpoints.model.Player;
import com.cardgame.hundredpoints.model.Suit;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Manages the bidding phase of the game.
 * Tracks current highest bid and ensures correct turn order.
 */
public class BiddingManager {
    private static final int MIN_BID = 55;

    private final List<Player> players;
    private Bid currentBid;
    private Set<Player> passedPlayers;
    private boolean biddingActive;
    private int currentTurnIndex;
    private int dealerIndex;

    /**
     * Initializes the manager with a list of players.
     * 
     * @param players the participants
     */
    public BiddingManager(List<Player> players) {
        this.players = players;
        this.passedPlayers = new HashSet<>();
        this.biddingActive = false;
    }

    /**
     * Restores the bidding manager's state from persistent fields.
     */
    public void restoreState(Bid currentBid, List<Player> passedPlayers, boolean active, int currentIndex,
            int dealerIndex) {
        this.currentBid = currentBid;
        this.passedPlayers = new HashSet<>(passedPlayers);
        this.biddingActive = active;
        this.currentTurnIndex = currentIndex;
        this.dealerIndex = dealerIndex;
    }

    /**
     * Starts the bidding phase starting from the player to the left of the dealer.
     * 
     * @param dealerIndex index of the dealer player
     */
    public void startBidding(int dealerIndex) {
        this.dealerIndex = dealerIndex;
        this.biddingActive = true;
        this.currentBid = null;
        this.passedPlayers.clear();
        this.currentTurnIndex = (dealerIndex + 1) % players.size();
    }

    /**
     * Places a new bid if it is valid (higher than current, within range).
     * 
     * @param player the player bidding
     * @param amount the bid amount
     * @param suit   the trump suit
     * @return true if bid was accepted
     */
    public boolean placeBid(Player player, int amount, Suit suit) {
        if (!biddingActive)
            return false;
        if (!isPlayerTurn(player))
            return false;
        if (passedPlayers.contains(player))
            return false;

        if (currentBid == null) {
            if (amount < MIN_BID)
                return false;
        } else {
            if (amount <= currentBid.getAmount())
                return false;
        }

        currentBid = new Bid(player, amount, suit);
        moveToNextBidder();
        return true;
    }

    /**
     * Records a pass for a player.
     * 
     * @param player the player passing
     */
    public void pass(Player player) {
        if (!biddingActive)
            return;
        if (!isPlayerTurn(player))
            return;

        // Allow dealer to pass even if no bid exists, but we must handle consequences
        if (passedPlayers.size() == players.size() - 1 && currentBid == null) {
            return;
        }

        passedPlayers.add(player);
        checkBiddingStatus();
        if (biddingActive) {
            moveToNextBidder();
        }
    }

    /**
     * Helper to check if it's the player's turn to bid.
     */
    private boolean isPlayerTurn(Player player) {
        return players.indexOf(player) == currentTurnIndex;
    }

    /**
     * Advances the turn to the next player who has not yet passed.
     */
    private void moveToNextBidder() {
        do {
            currentTurnIndex = (currentTurnIndex + 1) % players.size();
        } while (passedPlayers.contains(players.get(currentTurnIndex)) && passedPlayers.size() < players.size());
    }

    /**
     * Finalizes bidding if only one player remains active.
     */
    private void checkBiddingStatus() {
        if (passedPlayers.size() == players.size() - 1 && currentBid != null) {
            finalizeBid();
        }
        // If everyone passed (no bids)
        if (passedPlayers.size() == players.size()) {
            finalizeBid();
        }
    }

    /**
     * Sets bidding phase to inactive.
     */
    private void finalizeBid() {
        biddingActive = false;
    }

    /**
     * Returns the current winning bid.
     * 
     * @return bid
     */
    public Bid getCurrentBid() {
        return currentBid;
    }

    /**
     * Returns the current player whose turn it is to bid.
     * 
     * @return player or null
     */
    public Player getCurrentBidder() {
        if (!biddingActive)
            return null;
        return players.get(currentTurnIndex);
    }

    /**
     * Checks if the bidding phase is still active.
     * 
     * @return true if active
     */
    public boolean isBiddingActive() {
        return biddingActive;
    }

    /**
     * Returns the winner of the bidding phase.
     * 
     * @return winning player or null
     */
    public Player getWinner() {
        if (biddingActive || currentBid == null)
            return null;
        return currentBid.getBidder();
    }

    public Set<Player> getPassedPlayers() {
        return passedPlayers;
    }

    public int getCurrentTurnIndex() {
        return currentTurnIndex;
    }

    public int getDealerIndex() {
        return dealerIndex;
    }
}
