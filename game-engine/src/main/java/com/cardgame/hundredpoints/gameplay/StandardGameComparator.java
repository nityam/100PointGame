package com.cardgame.hundredpoints.gameplay;

import com.cardgame.hundredpoints.model.Card;
import com.cardgame.hundredpoints.model.Suit;

/**
 * Standard implementation of card comparison for trick-taking games.
 * Supports trump suit priority and lead suit following.
 */
public class StandardGameComparator implements GameCardComparator {

    @Override
    public int compare(Card c1, Card c2, Suit trumpSuit, Suit leadSuit) {
        boolean c1IsTrump = c1.getSuit() == trumpSuit;
        boolean c2IsTrump = c2.getSuit() == trumpSuit;

        // Trump checks
        if (c1IsTrump && !c2IsTrump)
            return 1;
        if (!c1IsTrump && c2IsTrump)
            return -1;

        if (c1IsTrump) { // Both trumps
            return Integer.compare(c1.getRank().ordinal(), c2.getRank().ordinal());
        }

        // Neither is trump
        boolean c1IsLead = c1.getSuit() == leadSuit;
        boolean c2IsLead = c2.getSuit() == leadSuit;

        if (c1IsLead && !c2IsLead)
            return 1;
        if (!c1IsLead && c2IsLead)
            return -1;

        if (c1IsLead) { // Both lead suit
            return Integer.compare(c1.getRank().ordinal(), c2.getRank().ordinal());
        }

        // Neither is Trump nor Lead suit.
        // In standard trick taking, if you can't follow suit and don't trump, you
        // provided junk.
        // It's hard to compare two junk cards. Usually, they don't win.
        // However, this comparator is asked to compare them.
        // Let's rely on rank ordinal as a fallback, or just 0 if we consider them equal
        // in "uselessness".
        // But to be consistent with "Seniority might change", let's stick to rank
        // ordinal for now,
        // assuming Suit hierarchy isn't a thing unless specified.
        return Integer.compare(c1.getRank().ordinal(), c2.getRank().ordinal());
    }
}
