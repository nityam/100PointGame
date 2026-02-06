package com.cardgame.hundredpoints.dto;

import java.util.List;

public class PlayerDTO {
    private String name;
    private List<String> hand;
    private int wonPoints;

    public PlayerDTO() {
    }

    public PlayerDTO(String name, List<String> hand, int wonPoints) {
        this.name = name;
        this.hand = hand;
        this.wonPoints = wonPoints;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getHand() {
        return hand;
    }

    public void setHand(List<String> hand) {
        this.hand = hand;
    }

    public int getWonPoints() {
        return wonPoints;
    }

    public void setWonPoints(int wonPoints) {
        this.wonPoints = wonPoints;
    }
}
