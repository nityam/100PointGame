package com.cardgame.hundredpoints.gameplay;

import com.cardgame.hundredpoints.model.Card;
import com.cardgame.hundredpoints.model.Suit;

/**
 * Interface for comparing two cards based on current game rules (trump and lead
 * suit).
 */
public interface GameCardComparator {
    /**
     * Compares two cards in the context of a game (Trump suit and Lead suit).
     * 
     * @param c1        The first card.
     * @param c2        The second card.
     * @param trumpSuit The current trump suit.
     * @param leadSuit  The suit led in the current trick.
     * @return a negative integer, zero, or a positive integer as the first argument
     *         is less than, equal to, or greater than the second.
     */
    int compare(Card c1, Card c2, Suit trumpSuit, Suit leadSuit);
}
