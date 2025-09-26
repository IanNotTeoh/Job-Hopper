package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.CarrotGame;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.enums.CarrotGameStatus;
import nz.ac.canterbury.seng302.homehelper.record.*;
import nz.ac.canterbury.seng302.homehelper.repository.CarrotGameRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

import static java.lang.Math.abs;

@Service
public class CarrotCacheSessionService {
    private final PointsService pointsService;
    private final DailyTicketService dailyTicketService;
    private final UserService userService;
    private final CarrotGameRepository carrotGameRepository;
    private final Random random = new Random();
    private final Logger logger = LoggerFactory.getLogger(CarrotCacheSessionService.class);

    @Autowired
    public CarrotCacheSessionService(PointsService pointsService,
                                     DailyTicketService dailyTicketService,
                                     UserService userService, CarrotGameRepository carrotGameRepository) {
        this.pointsService = pointsService;
        this.dailyTicketService = dailyTicketService;
        this.userService = userService;
        this.carrotGameRepository = carrotGameRepository;
    }

    /**
     * The method that handles deducting the user wager amount for carrot cache and creating a carrot cache game session
     * for the user.
     *
     * @param carrotCacheWagerRequest {@link CarrotCacheWagerRequest}
     * @return a {@link ValidCarrotWagerResponse} upon success, {@link InvalidCarrotWagerResponse} otherwise
     */
    public CarrotCacheWagerResponse handleValidCarrotWagerRequest(CarrotCacheWagerRequest carrotCacheWagerRequest) {
        Long userId = carrotCacheWagerRequest.userID();
        BigDecimal wagerPoints = carrotCacheWagerRequest.wagerPoints();
        int bombCount = carrotCacheWagerRequest.bombCount();
        try {
            pointsService.changeUserPoints(userId, wagerPoints.negate());
            CarrotGame carrotGameSession =
                    createCarrotCacheSession(wagerPoints, userId, bombCount);
            String sessionNumber = carrotGameSession.getId().toString();
            return new ValidCarrotWagerResponse(sessionNumber,
                    pointsService.getUserPoints(userId), dailyTicketService.getUserTicketBalance(userId));
        } catch (Exception e) {
            return new InvalidCarrotWagerResponse(e.getMessage());
        }
    }

    /**
     * Creates and saves a new Carrot Cache game session for the given user.
     * <p>
     * If the user cannot be found, an {@link IllegalArgumentException} is thrown.
     * The new game session is initialized with default values and persisted
     * before being returned.
     *
     * @param userId the ID of the user starting the game
     * @return the created game session
     * @throws IllegalArgumentException if the user does not exist
     */
    public CarrotGame createCarrotCacheSession(BigDecimal wagerPoints,
                                               Long userId, int bombCount) {
        UserProfile user = userService.getUserById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        CarrotGame carrotGameSession = new CarrotGame(user, wagerPoints,
                bombCount);
        carrotGameRepository.save(carrotGameSession);
        return carrotGameSession;

    }

    /**
     * Retrieves a Carrot Cache game session by its unique identifier.
     * <p>
     * Looks up the game session in the repository using the provided UUID.
     * If the session does not exist, an {@link IllegalArgumentException} is thrown.
     * </p>
     *
     * @param sessionId the unique identifier of the game session to retrieve
     * @return the {@link CarrotGame} associated with the given session ID
     * @throws IllegalArgumentException if no game session is found for the given ID
     */
    public CarrotGame getCarrotCacheSession(UUID sessionId) {
        return carrotGameRepository.findCarrotGameByUUID(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Game session not found: " + sessionId));

    }

    /**
     * Handles a user's tile click in the Carrot Cache game.
     * <p>
     * The method determines randomly whether the clicked tile is a bomb or a carrot.
     * - If the tile is a bomb: marks the game as lost and reveals all
     * remaining tiles randomly and sets winnings to 0.
     * - If the tile is a carrot: decreases the number of carrots left and
     * increases number of winnings.
     * If this was the last carrot, the game is marked as won and the
     * remaining tiles are revealed and winnings are apply to players
     * points.
     * </p>
     *
     * <p>
     * After processing the click, the game state is updated (tiles, carrots/bombs remaining,
     * win/loss status, last activity timestamp) and persisted in the repository.
     * </p>
     *
     * @param game           the {@link CarrotGame} instance being played
     * @param indexClickTile the 1-based index of the clicked tile (converted internally to 0-based)
     * @return the outcome of the click {@link CarrotCacheClickResponse}
     */
    public CarrotCacheClickResponse playClick(CarrotGame game, int indexClickTile) {
        int arrayIndex = indexClickTile - 1;
        //TODO: CHANGE PROBABILITY T4 PEOPLE
        int remainingCarrots = game.getNumberOfCarrotsRemaining();
        int remainingBombs = game.getNumberOfBombsRemaining();
        int tilesRemaining = remainingCarrots + remainingBombs;
        int tilesRando = random.nextInt(tilesRemaining);

        if (remainingCarrots < ((25 - remainingBombs) / 2) && tilesRando > 1) {
            tilesRando -= 1;
            logger.info("luck bias factor triggered");
        }
        boolean isBomb = (tilesRando < game.getNumberOfBombsRemaining());
        logger.info("tiles remaining: " + game.getRevealedTiles() + ", count: " + tilesRemaining);
        logger.info("tiles rando value is: " + tilesRando);
        logger.info("with " + game.getNumberOfBombsRemaining() + " bombs, this cell is " + isBomb);

        game.setOneRevealedTile(arrayIndex, isBomb ? 1 : 0);
        if (isBomb) {
            return handleGameLost(game);
        } else {
            return handleCarrotClicked(game, indexClickTile);
        }
    }

    /**
     * Handles the logic for when a carrot tile is revealed.
     * <p>
     * Deducts the number of carrot tiles remaining and updates the current winnings
     * If there no more carrot tiles remaining, then pays out the winnings and returns a WON {@link TerminalClickResponse}
     * Otherwise, returns an {@link ActiveClickResponse}
     *
     * @param game           the current {@link CarrotGame} session object
     * @param indexClickTile the 1-based index of the clicked tile (converted internally to 0-based)
     * @return {@link TerminalClickResponse} upon winning, otherwise {@link ActiveClickResponse}
     */
    private CarrotCacheClickResponse handleCarrotClicked(CarrotGame game, int indexClickTile) {
        int carrotsLeft = game.getNumberOfCarrotsRemaining() - 1;
        game.setNumberOfCarrotsRemaining(carrotsLeft);
        // TODO: T4 people, please implement proper logic to the winnings increment :)
        logger.info("current winnings before: " + game.getWinnings());
        BigDecimal currentWinnings = game.getWinnings().add(findCarrotCacheWinningsIncrement(game));
        logger.info("current winnings after: " + currentWinnings);
        game.setWinnings(currentWinnings);
        if (carrotsLeft == 0) {
            return handleGameWon(game, false);

        } else {
            carrotGameRepository.save(game);
            return new ActiveClickResponse(CarrotGameStatus.ACTIVE, indexClickTile, false, currentWinnings);
        }
    }

    /**
     * Logical handling for the amount of winnings returned per-click for valid tiles.
     * This first calculates a basic linear multiplier for the entire game, and then modifies
     *  that multiplier for this specific click based on how many carrots have been clicked.
     * The calculation used for this utilizes a 1/16 scaling factor to make the amount of winnings
     *  during the game scale up exponentially - hence the 0.125 and 1.75 values used.
     *
     * @param game The game instance that we are calculating the current winnings for.
     * @return A BigDecimal representing the amount to increase the winnings by - if this amount would be
     *         less than one carrot, it is rounded up.
     */
    private BigDecimal findCarrotCacheWinningsIncrement(CarrotGame game) {
        double maxMultiplier = game.getMaxMultiplier();
        double totalCarrots = (double) 25 - game.getNumberOfBombsRemaining();
        double selectedCarrots = totalCarrots - game.getNumberOfCarrotsRemaining();

        double linearMultiplier = maxMultiplier / totalCarrots;
        double adjustedMultiplier = linearMultiplier * ((0.125) + 1.75 * (selectedCarrots / totalCarrots));
        BigDecimal adjustedWinnings = BigDecimal.valueOf(adjustedMultiplier).multiply(game.getWager());

        return (adjustedWinnings.compareTo(BigDecimal.ONE) < 0 ? BigDecimal.ONE : adjustedWinnings.setScale(2, RoundingMode.HALF_DOWN));
    }

    /**
     * Marks the game as lost, reveals all remaining unrevealed tiles, and deletes the game session from the database
     *
     * @param game the current {@link CarrotGame} session object
     * @return {@link TerminalClickResponse} with the LOST status
     */
    private CarrotCacheClickResponse handleGameLost(CarrotGame game) {
        game.markLost();
        int bombsLeft = game.getNumberOfBombsRemaining() - 1;
        game.setNumberOfBombsRemaining(bombsLeft);
        game.setWinnings(BigDecimal.ZERO);
        List<Integer> allRevealedTiles = revealRemainingTilesRandomly(game);
        carrotGameRepository.delete(game);
        UserProfile connectedUser = game.getConnectedUser();
        String resultMessage = "Boom! You lost your winnings and your wager"
                + "\nThe garden explodes… no carrots for you.";
        return new TerminalClickResponse(CarrotGameStatus.LOST, allRevealedTiles,
                connectedUser.getPoints(), resultMessage);
    }

    /**
     * Reveals all remaining unrevealed tiles on the game board randomly and returns the final tile arrangement
     * <p>
     * The method collects indices of all unrevealed tiles, shuffles them randomly,
     * and then assigns outcomes based on the remaining counts of carrots and bombs:
     * - Places carrots (0) until no carrots are left.
     * - Then places bombs (1) until no bombs are left.
     * </p>
     *
     * <p>
     * After assignment, the game's remaining carrot and bomb counts are set to zero,
     * since all tiles have been revealed.
     * </p>
     * Note: make sure the remaining carrots adn the remaining bombs are
     * always equal to the number of nulls in the Reveled tile if not you
     * will end up with nulls in the board after calling this function
     *
     * @param game the {@link CarrotGame} instance whose board will be updated
     */
    private List<Integer> revealRemainingTilesRandomly(CarrotGame game) {
        List<Integer> board = game.getRevealedTiles();
        List<Integer> unrevealedIndices = new ArrayList<>();
        int carrotsLeft = game.getNumberOfCarrotsRemaining();
        int bombsLeft = game.getNumberOfBombsRemaining();
        for (int i = 0; i < board.size(); i++) {
            if (board.get(i) == null) {
                unrevealedIndices.add(i);
            }
        }
        Collections.shuffle(unrevealedIndices, new Random());
        for (int idx : unrevealedIndices) {
            if (carrotsLeft > 0) {
                board.set(idx, 0);
                carrotsLeft--;
            } else if (bombsLeft > 0) {
                board.set(idx, 1);
                bombsLeft--;
            }
        }
        game.setNumberOfCarrotsRemaining(0);
        game.setNumberOfBombsRemaining(0);
        return game.getRevealedTiles();
    }

    /**
     * Adds the current winnings to the user's account, on top of the original wager amount
     *
     * @param userId   the user who won
     * @param winnings the current winnings
     * @param wager    the original wager amount
     */
    private void payOutWinnings(Long userId, BigDecimal winnings, BigDecimal wager) {
        this.pointsService.changeUserPoints(userId, winnings.add(wager).setScale(0, RoundingMode.FLOOR));
    }

    /**
     * Makes a game end by deleting game session, and runs method to update users new points
     * For game winning or cash out
     * @param game session object
     * @param isCashOut to return the correct result message depending on game status
     * @return the end of game click response
     */
    public TerminalClickResponse handleGameWon(CarrotGame game, Boolean isCashOut) {
        BigDecimal currentWinnings = game.getWinnings();
        game.markWon();
        UserProfile connectedUser = game.getConnectedUser();
        payOutWinnings(connectedUser.getUid(), currentWinnings, game.getWager());
        List<Integer> allRevealedTiles = revealRemainingTilesRandomly(game);
        carrotGameRepository.delete(game);
        String resultMessage = isCashOut ? "Smart rabbit!" : "Carrot queen!";
        resultMessage += " You won " + currentWinnings.setScale(0, RoundingMode.FLOOR) + " points!";
        resultMessage += isCashOut ? "\nYou hopped away with your carrots safely" : "\nYou dodged every bomb!";

        return new TerminalClickResponse(CarrotGameStatus.WON, allRevealedTiles,
                connectedUser.getPoints(), resultMessage);
    }
}