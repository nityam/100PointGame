package com.cardgame.hundredpoints.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Represents a deck of 52 standard playing cards.
 */
public class Deck {
    private final List<Card> cards;

    /**
     * Constructs a new deck of cards and initializes it with 52 cards.
     */
    public Deck() {
        this.cards = new ArrayList<>();
        reset();
    }

    /**
     * Resets the deck to contain 52 standard cards in original order.
     */
    public void reset() {
        cards.clear();
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                cards.add(new Card(suit, rank));
            }
        }
    }

    /**
     * Shuffles the cards currently in the deck.
     */
    public void shuffle() {
        Collections.shuffle(cards);
    }

    /**
     * Deals a single card from the top of the deck.
     * 
     * @return the card dealt
     * @throws NoSuchElementException if the deck is empty
     */
    public Card deal() {
        if (cards.isEmpty()) {
            throw new NoSuchElementException("Deck is empty");
        }
        return cards.remove(cards.size() - 1);
    }

    /**
     * Returns the number of cards remaining in the deck.
     * 
     * @return the number of remaining cards
     */
    public int remainingCards() {
        return cards.size();
    }
}
