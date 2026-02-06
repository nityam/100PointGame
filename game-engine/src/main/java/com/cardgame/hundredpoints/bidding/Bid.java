package com.cardgame.hundredpoints.bidding;

import com.cardgame.hundredpoints.model.Player;
import com.cardgame.hundredpoints.model.Suit;
import jakarta.persistence.*;

/**
 * Represents a bid placed by a player during the bidding phase.
 */
@Embeddable
public class Bid {
    @ManyToOne
    @JoinColumn(name = "bidder_id")
    private Player bidder;

    private int amount;

    @Enumerated(EnumType.STRING)
    private Suit trumpSuit;

    /**
     * Default constructor for JPA.
     */
    public Bid() {
    }

    /**
     * Constructs a bid with the bidder, amount, and proposed trump suit.
     * 
     * @param bidder    the player who placed the bid
     * @param amount    the bid amount (55-80)
     * @param trumpSuit the proposed trump suit
     */
    public Bid(Player bidder, int amount, Suit trumpSuit) {
        this.bidder = bidder;
        this.amount = amount;
        this.trumpSuit = trumpSuit;
    }

    /**
     * Returns the player who placed the bid.
     * 
     * @return the bidder
     */
    public Player getBidder() {
        return bidder;
    }

    /**
     * Returns the amount of the bid.
     * 
     * @return the bid amount
     */
    public int getAmount() {
        return amount;
    }

    /**
     * Returns the proposed trump suit for this bid.
     * 
     * @return the trump suit
     */
    public Suit getTrumpSuit() {
        return trumpSuit;
    }

    @Override
    public String toString() {
        return "Bid{" +
                "bidder=" + bidder.getName() +
                ", amount=" + amount +
                ", trumpSuit=" + trumpSuit +
                '}';
    }
}
