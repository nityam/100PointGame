package com.cardgame.hundredpoints.gameplay;

import com.cardgame.hundredpoints.model.Card;
import com.cardgame.hundredpoints.model.Player;
import com.cardgame.hundredpoints.model.Rank;
import com.cardgame.hundredpoints.model.Suit;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TrickWinnerTest {

    @Test
    public void testTrickWinnerStartsNextTrick() {
        List<Player> players = new ArrayList<>();
        Player p1 = new Player("Player 1");
        Player p2 = new Player("Player 2");
        Player p3 = new Player("Player 3");
        Player p4 = new Player("Player 4");
        players.add(p1);
        players.add(p2);
        players.add(p3);
        players.add(p4);

        // Deck dealing simulation
        p1.receiveCard(new Card(Suit.SPADES, Rank.ACE));
        p2.receiveCard(new Card(Suit.SPADES, Rank.TEN));
        p3.receiveCard(new Card(Suit.SPADES, Rank.TWO));
        p4.receiveCard(new Card(Suit.SPADES, Rank.THREE));

        GameplayManager manager = new GameplayManager(players, Suit.HEARTS, p1);

        // Player 1 leads ACE of SPADES
        manager.playCard(p1, p1.getHand().get(0));
        // Player 2 plays TEN of SPADES
        manager.playCard(p2, p2.getHand().get(0));
        // Player 3 plays TWO of SPADES
        manager.playCard(p3, p3.getHand().get(0));
        // Player 4 plays THREE of SPADES
        manager.playCard(p4, p4.getHand().get(0));

        // Trick should be complete. P1 won with ACE of SPADES.
        assertEquals(1, manager.getTrickHistory().size(), "Trick should be resolved");
        assertEquals(p1, manager.getCurrentTurnPlayer(), "Player 1 (winner) should start next trick");

        // Now simulate P2 winning
        p1.receiveCard(new Card(Suit.CLUBS, Rank.TWO));
        p2.receiveCard(new Card(Suit.CLUBS, Rank.ACE));
        p3.receiveCard(new Card(Suit.CLUBS, Rank.THREE));
        p4.receiveCard(new Card(Suit.CLUBS, Rank.FOUR));

        // P1 leads
        manager.playCard(p1, p1.getHand().get(0));
        // P2 plays ACE - wins
        manager.playCard(p2, p2.getHand().get(0));
        manager.playCard(p3, p3.getHand().get(0));
        manager.playCard(p4, p4.getHand().get(0));

        assertEquals(2, manager.getTrickHistory().size(), "Second trick should be resolved");
        assertEquals(p2, manager.getCurrentTurnPlayer(), "Player 2 (winner) should start the following trick");
    }
}
