package com.cardgame.hundredpoints.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Represents a player in the game, holding a hand of cards and tracking won
 * tricks.
 */
@Entity
@Table(name = "players")
public class Player {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @ElementCollection
    @CollectionTable(name = "player_hand", joinColumns = @JoinColumn(name = "player_id"))
    @Column(name = "card")
    private List<String> handStrings = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "player_won_cards", joinColumns = @JoinColumn(name = "player_id"))
    @Column(name = "card")
    private List<String> wonCardStrings = new ArrayList<>();

    @Transient
    private List<Card> hand = new ArrayList<>();

    @Transient
    private List<Card> wonCards = new ArrayList<>();

    /**
     * Default constructor for JPA.
     */
    public Player() {
    }

    /**
     * Constructs a player with the specified name.
     * 
     * @param name the player's name
     */
    public Player(String name) {
        this.name = name;
        this.hand = new ArrayList<>();
        this.wonCards = new ArrayList<>();
    }

    @PostLoad
    private void postLoad() {
        this.hand = handStrings.stream().map(this::parseCard).collect(Collectors.toCollection(ArrayList::new));
        this.wonCards = wonCardStrings.stream().map(this::parseCard).collect(Collectors.toCollection(ArrayList::new));
    }

    @PrePersist
    @PreUpdate
    private void prePersist() {
        List<String> newHandStrings = hand.stream().map(Card::toString).collect(Collectors.toList());
        this.handStrings.clear();
        this.handStrings.addAll(newHandStrings);

        List<String> newWonCardStrings = wonCards.stream().map(Card::toString).collect(Collectors.toList());
        this.wonCardStrings.clear();
        this.wonCardStrings.addAll(newWonCardStrings);
    }

    private Card parseCard(String cardStr) {
        String[] parts = cardStr.split(" of ");
        return new Card(Suit.valueOf(parts[1].toUpperCase()), Rank.valueOf(parts[0].toUpperCase()));
    }

    /**
     * Returns the name of the player.
     * 
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Adds a card to the player's hand.
     * 
     * @param card the card to receive
     */
    public void receiveCard(Card card) {
        hand.add(card);
        if (!handStrings.contains(card.toString())) {
            handStrings.add(card.toString());
        }
    }

    /**
     * Returns a copy of the player's hand.
     * 
     * @return the list of cards in hand
     */
    public List<Card> getHand() {
        return new ArrayList<>(hand);
    }

    /**
     * Returns the number of cards in the player's hand.
     * 
     * @return the hand size
     */
    public int getHandSize() {
        return hand.size();
    }

    /**
     * Sorts the player's hand by suit and rank.
     */
    public void sortHand() {
        hand.sort((c1, c2) -> {
            int s1 = getSuitWeight(c1.getSuit());
            int s2 = getSuitWeight(c2.getSuit());
            if (s1 != s2)
                return Integer.compare(s1, s2);
            // Sort rank descending (seniority)
            return Integer.compare(c2.getRank().ordinal(), c1.getRank().ordinal());
        });
        // Resync handStrings after sort to maintain consistent order in DB
        List<String> sortedStrings = hand.stream().map(Card::toString).collect(Collectors.toList());
        this.handStrings.clear();
        this.handStrings.addAll(sortedStrings);
    }

    /**
     * Helper to define suit ordering for hand sorting.
     */
    private int getSuitWeight(Suit suit) {
        switch (suit) {
            case SPADES:
                return 0;
            case HEARTS:
                return 1;
            case CLUBS:
                return 2;
            case DIAMONDS:
                return 3;
            default:
                return 4;
        }
    }

    @Override
    public String toString() {
        return "Player{" +
                "name='" + name + '\'' +
                ", hand=" + hand +
                '}';
    }

    /**
     * Adds cards won in a trick to the player's won list.
     * 
     * @param cards the cards won
     */
    public void addWonCards(List<Card> cards) {
        wonCards.addAll(cards);
        for (Card card : cards) {
            String s = card.toString();
            if (!wonCardStrings.contains(s)) {
                wonCardStrings.add(s);
            }
        }
    }

    /**
     * Returns a copy of the cards won by this player.
     * 
     * @return the list of won cards
     */
    public List<Card> getWonCards() {
        return new ArrayList<>(wonCards);
    }

    /**
     * Removes a card from the player's hand.
     * 
     * @param card the card to remove
     * @return true if the card was found and removed
     */
    public boolean removeCard(Card card) {
        return hand.remove(card);
    }

    /**
     * Checks if the player has any cards of a specific suit.
     * 
     * @param suit the suit to check for
     * @return true if the player has the suit
     */
    public boolean hasSuit(Suit suit) {
        return hand.stream().anyMatch(c -> c.getSuit() == suit);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Player player = (Player) o;
        return id != null && id.equals(player.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
