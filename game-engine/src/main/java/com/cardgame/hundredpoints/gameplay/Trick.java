package com.cardgame.hundredpoints.gameplay;

import java.time.LocalDateTime;
import com.cardgame.hundredpoints.model.Card;
import com.cardgame.hundredpoints.model.Player;
import com.cardgame.hundredpoints.model.Rank;
import com.cardgame.hundredpoints.model.Suit;
import jakarta.persistence.*;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Represents a single trick where each player plays one card.
 */
@Entity
@Table(name = "tricks")
public class Trick {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "trick_cards", joinColumns = @JoinColumn(name = "trick_id"))
    @MapKeyJoinColumn(name = "player_id")
    @Column(name = "card_str")
    private Map<Player, String> cardsPlayedStrings = new LinkedHashMap<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "trick_card_timestamps", joinColumns = @JoinColumn(name = "trick_id"))
    @MapKeyJoinColumn(name = "player_id")
    @Column(name = "played_at")
    private Map<Player, LocalDateTime> playTimestamps = new LinkedHashMap<>();

    @Transient
    private Map<Player, Card> cardsPlayed = new LinkedHashMap<>();

    @Enumerated(EnumType.STRING)
    private Suit leadSuit;

    @ManyToOne
    @JoinColumn(name = "winner_id")
    private Player winner;

    /**
     * Initializes an empty trick.
     */
    public Trick() {
        this.cardsPlayed = new LinkedHashMap<>();
    }

    @PostLoad
    private void postLoad() {
        this.cardsPlayed = cardsPlayedStrings.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> parseCard(e.getValue()),
                        (v1, v2) -> v1,
                        LinkedHashMap::new));
    }

    @PrePersist
    @PreUpdate
    private void prePersist() {
        this.cardsPlayedStrings = cardsPlayed.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().toString(),
                        (v1, v2) -> v1,
                        LinkedHashMap::new));
    }

    private Card parseCard(String cardStr) {
        String[] parts = cardStr.split(" of ");
        return new Card(Suit.valueOf(parts[1].toUpperCase()), Rank.valueOf(parts[0].toUpperCase()));
    }

    /**
     * Adds a card played by a player to the trick.
     * 
     * @param player the player who played the card
     * @param card   the card played
     */
    public void addCard(Player player, Card card) {
        if (cardsPlayed.isEmpty()) {
            leadSuit = card.getSuit();
        }
        cardsPlayed.put(player, card);
        playTimestamps.put(player, LocalDateTime.now());
    }

    /**
     * Returns the suit that was led in this trick.
     * 
     * @return the lead suit
     */
    public Suit getLeadSuit() {
        return leadSuit;
    }

    /**
     * Returns an unmodifiable map of players and the cards they played.
     * 
     * @return map of player to card
     */
    public Map<Player, Card> getCardsPlayed() {
        return Collections.unmodifiableMap(cardsPlayed);
    }

    /**
     * Checks if the trick has the required number of cards.
     * 
     * @param numPlayers the expected number of players
     * @return true if complete
     */
    public boolean isComplete(int numPlayers) {
        return cardsPlayed.size() == numPlayers;
    }

    /**
     * Resolves and returns the winner of the trick based on trump suit and
     * comparator.
     * 
     * @param trumpSuit  the current trump suit
     * @param comparator the comparator to use for card values
     * @return the winning player
     */
    public Player resolveWinner(Suit trumpSuit, GameCardComparator comparator) {
        Player currentWinner = null;
        Card highestCard = null;

        for (Map.Entry<Player, Card> entry : cardsPlayed.entrySet()) {
            Player player = entry.getKey();
            Card card = entry.getValue();

            if (currentWinner == null) {
                currentWinner = player;
                highestCard = card;
                continue;
            }

            // compare(new, old) > 0 means new is better
            if (comparator.compare(card, highestCard, trumpSuit, leadSuit) > 0) {
                currentWinner = player;
                highestCard = card;
            }
        }
        this.winner = currentWinner;
        return currentWinner;
    }

    /**
     * Returns the winner of the trick if it has been resolved.
     * 
     * @return the winning player
     */
    public Player getWinner() {
        return winner;
    }
}
