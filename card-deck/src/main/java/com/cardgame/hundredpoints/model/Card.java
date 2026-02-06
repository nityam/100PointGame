package com.cardgame.hundredpoints.model;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.util.Objects;

/**
 * Represents a playing card with a specific suit and rank.
 */
@Embeddable
public class Card {
    @Enumerated(EnumType.STRING)
    private Suit suit;
    @Enumerated(EnumType.STRING)
    private Rank rank;

    /**
     * Default constructor for JPA.
     */
    public Card() {
    }

    /**
     * Constructs a card with the specified suit and rank.
     * 
     * @param suit the suit of the card
     * @param rank the rank of the card
     */
    public Card(Suit suit, Rank rank) {
        this.suit = suit;
        this.rank = rank;
    }

    /**
     * Returns the suit of the card.
     * 
     * @return the suit
     */
    public Suit getSuit() {
        return suit;
    }

    /**
     * Returns the rank of the card.
     * 
     * @return the rank
     */
    public Rank getRank() {
        return rank;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Card card = (Card) o;
        return suit == card.suit && rank == card.rank;
    }

    @Override
    public int hashCode() {
        return Objects.hash(suit, rank);
    }

    @Override
    public String toString() {
        return rank + " of " + suit;
    }
}
