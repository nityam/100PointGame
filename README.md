# 100PointGame

A multi-module Spring Boot application implementing the "Hundred Points" (100 Points) card game logic and REST API.

## Project Structure

The project is divided into three main Maven modules:

- **`card-deck`**: The core domain model for standard playing cards (Suits, Ranks, Deck, and Hand management).
- **`game-engine`**: The game logic implementation, including bidding, trick-taking, partner selection, and scoring.
- **`game-web`**: The Spring Boot web application providing a RESTful API to interact with the game engine.

## Game Logic Overview

Hundred Points is a trick-taking card game played with 4 players.

### 1. Bidding Phase
- Players take turns placing bids (starting from 55 up to 80 points) or passing.
- A bid includes an amount and a proposed trump suit.
- The highest bidder wins and becomes the "Declarer".

### 2. Partner Selection
- The Declarer chooses a "Partner Card" (e.g., Ace of Spades).
- The player holding that card becomes the Declarer's partner, but their identity remains hidden until the card is played.
- The Declarer and their partner form one team; the other two players form the opposing team.

### 3. Gameplay (Tricks)
- The Declarer leads the first trick.
- Players must follow the lead suit if they have it. If not, they can play any card (including a trump card).
- The highest card of the lead suit wins the trick, unless a trump card is played, in which case the highest trump wins.
- The winner of a trick leads the next trick.

### 4. Scoring
- Points are found on specific cards:
    - **ACE**: 10 points
    - **TEN**: 10 points
    - **FIVE**: 5 points
- Total points available in the deck: 100.
- If the Declarer's team meets or exceeds their bid amount, they win. Otherwise, the opposing team wins.

## API Usage

### Game Management
- `POST /api/games`: Create a new game instance.
- `GET /api/games/{id}`: Get the current game status and player hands.
- `POST /api/games/{id}/players?name={name}`: Add a player to the game.
- `POST /api/games/{id}/start`: Start the game (requires 4 players).

### Actions
- `POST /api/games/{id}/bid`: Place a bid or pass.
- `POST /api/games/{id}/partner`: Select the partner card (Declarer only).
- `POST /api/games/{id}/play`: Play a card from your hand.

## Development

### Prerequisites
- Java 17+
- Maven 3.8+

### Building the project
```bash
mvn clean install
```

### Running the application
```bash
mvn -pl game-web spring-boot:run
```
