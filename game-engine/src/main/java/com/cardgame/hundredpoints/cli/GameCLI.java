package com.cardgame.hundredpoints.cli;

import com.cardgame.hundredpoints.model.Player;
import com.cardgame.hundredpoints.model.Card;
import com.cardgame.hundredpoints.model.Suit;
import com.cardgame.hundredpoints.model.Rank;
import com.cardgame.hundredpoints.model.GameStatus;
import com.cardgame.hundredpoints.dto.BidRequest;
import com.cardgame.hundredpoints.dto.PartnerRequest;
import com.cardgame.hundredpoints.dto.PlayCardRequest;
import com.cardgame.hundredpoints.service.GameService;

import org.springframework.lang.NonNull;
import java.util.List;
import java.util.Scanner;

public class GameCLI {
    private final GameService gameService;
    private final Scanner scanner;
    @NonNull
    private String gameId = "";

    public GameCLI() {
        this.gameService = new GameService();
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        System.out.println("Welcome to Hundred Points Card Game!");
        this.gameId = gameService.createNewGame();

        // 1. Add Players
        for (int i = 1; i <= 4; i++) {
            System.out.print("Enter name for Player " + i + ": ");
            String name = scanner.nextLine();
            gameService.addPlayer(gameId, name);
        }

        gameService.startGame(gameId);
        System.out.println("Game started! Cards dealt.");

        // 2. Bidding Phase
        handleBidding();

        // 3. Partner Selection
        handlePartnerSelection();

        // 4. Gameplay Phase
        handleGameplay();

        // 5. Result
        System.out.println("\n=== Game Over ===");
        System.out.println(gameService.getGame(gameId).getGameResult());
    }

    private void handleBidding() {
        while (gameService.getGame(gameId).getStatus() == GameStatus.BIDDING) {
            Player current = gameService.getGame(gameId).getCurrentBidder();
            System.out.println("\n" + current.getName() + "'s turn to bid.");
            System.out.println("Your hand: " + current.getHand());

            System.out.println("Suits: 0:CLUBS, 1:DIAMONDS, 2:HEARTS, 3:SPADES");
            System.out.print("Enter bid (amount suit_index) or 'pass': ");
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("pass")) {
                BidRequest request = new BidRequest();
                request.setPlayerName(current.getName());
                request.setAmount(null);
                gameService.placeBid(gameId, request);
            } else {
                try {
                    String[] parts = input.split(" ");
                    int amount = Integer.parseInt(parts[0]);
                    int suitIdx = Integer.parseInt(parts[1]);
                    Suit suit = Suit.values()[suitIdx];

                    BidRequest request = new BidRequest();
                    request.setPlayerName(current.getName());
                    request.setAmount(amount);
                    request.setSuit(suit.name());

                    if (!gameService.placeBid(gameId, request)) {
                        System.out.println("Invalid bid! Must be higher than current bid.");
                    }
                } catch (Exception e) {
                    System.out.println("Invalid input. Example: '55 3' (for 55 SPADES)");
                }
            }
        }
        System.out.println(
                "Bidding finished! Winner: " + gameService.getGame(gameId).getCurrentBid().getBidder().getName());
    }

    private void handlePartnerSelection() {
        Player winner = gameService.getGame(gameId).getCurrentBid().getBidder();
        System.out.println("\n" + winner.getName() + " (Bid Winner), call your partner card.");

        System.out.println("Select Rank:");
        Rank[] ranks = Rank.values();
        for (int i = 0; i < ranks.length; i++) {
            System.out.print(i + ":" + ranks[i] + "  ");
            if (i == 6)
                System.out.println();
        }
        System.out.println("\nSelect Suit:");
        Suit[] suits = Suit.values();
        for (int i = 0; i < suits.length; i++) {
            System.out.print(i + ":" + suits[i] + "  ");
        }

        boolean success = false;
        while (!success) {
            try {
                System.out.print("\nEnter rank_index and suit_index (e.g., 12 3 for ACE SPADES): ");
                String input = scanner.nextLine();
                String[] parts = input.split(" ");
                int rankIdx = Integer.parseInt(parts[0]);
                int suitIdx = Integer.parseInt(parts[1]);

                PartnerRequest request = new PartnerRequest();
                request.setRank(ranks[rankIdx].name());
                request.setSuit(suits[suitIdx].name());

                gameService.setPartnerCard(gameId, winner.getName(), request);
                success = true;
            } catch (Exception e) {
                System.out.println("Invalid selection. Please use the indices shown.");
            }
        }
    }

    private void handleGameplay() {
        while (gameService.getGame(gameId).getStatus() == GameStatus.GAMEPLAY) {
            Player current = gameService.getGame(gameId).getCurrentPlayer();
            System.out.println("\n--- Current Trick ---");
            System.out.println("Trick: " + gameService.getGame(gameId).getCurrentTrick());
            System.out.println(current.getName() + "'s turn.");

            List<Card> validCards = gameService.getGame(gameId).getValidCards(current);
            System.out.println("Your hand: " + current.getHand());
            System.out.println("Valid moves:");
            for (int i = 0; i < validCards.size(); i++) {
                System.out.println(i + ": " + validCards.get(i));
            }

            System.out.print("Select card number to play: ");
            boolean success = false;
            while (!success) {
                String input = scanner.nextLine();
                try {
                    int index = Integer.parseInt(input);
                    PlayCardRequest request = new PlayCardRequest();
                    request.setPlayerName(current.getName());
                    request.setCardIndex(index);

                    if (gameService.playCardByIndex(gameId, request)) {
                        success = true;
                    } else {
                        System.out.println("Error playing card. Try again.");
                    }
                } catch (Exception e) {
                    System.out.println("Invalid selection. Enter the number corresponding to the card.");
                }
            }
        }
    }

    public static void main(String[] args) {
        new GameCLI().run();
    }
}
