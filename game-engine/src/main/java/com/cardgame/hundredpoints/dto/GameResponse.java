package com.cardgame.hundredpoints.dto;

import com.cardgame.hundredpoints.model.GameStatus;
import java.util.List;
import java.util.Map;

public class GameResponse {
    private String gameId;
    private GameStatus status;
    private List<PlayerDTO> players;
    private String currentTurnPlayer;
    private Map<String, String> currentTrick;
    private String winningBid;
    private String trumpSuit;
    private String partnerCard;
    private boolean partnerDisclosed;
    private String partnerName;
    private String result;

    // Getters and Setters
    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public GameStatus getStatus() {
        return status;
    }

    public void setStatus(GameStatus status) {
        this.status = status;
    }

    public List<PlayerDTO> getPlayers() {
        return players;
    }

    public void setPlayers(List<PlayerDTO> players) {
        this.players = players;
    }

    public String getCurrentTurnPlayer() {
        return currentTurnPlayer;
    }

    public void setCurrentTurnPlayer(String currentTurnPlayer) {
        this.currentTurnPlayer = currentTurnPlayer;
    }

    public Map<String, String> getCurrentTrick() {
        return currentTrick;
    }

    public void setCurrentTrick(Map<String, String> currentTrick) {
        this.currentTrick = currentTrick;
    }

    public String getWinningBid() {
        return winningBid;
    }

    public void setWinningBid(String winningBid) {
        this.winningBid = winningBid;
    }

    public String getTrumpSuit() {
        return trumpSuit;
    }

    public void setTrumpSuit(String trumpSuit) {
        this.trumpSuit = trumpSuit;
    }

    public String getPartnerCard() {
        return partnerCard;
    }

    public void setPartnerCard(String partnerCard) {
        this.partnerCard = partnerCard;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public boolean isPartnerDisclosed() {
        return partnerDisclosed;
    }

    public void setPartnerDisclosed(boolean partnerDisclosed) {
        this.partnerDisclosed = partnerDisclosed;
    }

    public String getPartnerName() {
        return partnerName;
    }

    public void setPartnerName(String partnerName) {
        this.partnerName = partnerName;
    }
}
