package com.cardgame.hundredpoints.model;

/**
 * Represents the various phases of a game of Hundred Points.
 */
public enum GameStatus {
    /** The game is waiting for 4 players to join. */
    WAITING_FOR_PLAYERS,
    /** Players are placing bids to determine the trump suit and partner. */
    BIDDING,
    /** The bid winner is selecting the partner card. */
    PARTNER_SELECTION,
    /** The main gameplay phase where cards are played in tricks. */
    GAMEPLAY,
    /** The game is over and results are available. */
    COMPLETED,
    /** The game was aborted due to inactivity. */
    ABORTED
}
