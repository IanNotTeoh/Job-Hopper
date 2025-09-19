package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.CarrotGame;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.record.CarrotCacheWagerRequest;
import nz.ac.canterbury.seng302.homehelper.record.CarrotCacheWagerResponse;
import nz.ac.canterbury.seng302.homehelper.record.InvalidCarrotWagerResponse;
import nz.ac.canterbury.seng302.homehelper.record.ValidCarrotWagerResponse;
import nz.ac.canterbury.seng302.homehelper.repository.CarrotGameRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class CarrotCacheSessionService {
    private final PointsService pointsService;
    private final DailyTicketService dailyTicketService;
    private final UserService userService;
    private final CarrotGameRepository carrotGameRepository;
    private static final int NUMBER_OF_BOOMS= 13;

    @Autowired
    public CarrotCacheSessionService(PointsService pointsService,
                                     DailyTicketService dailyTicketService,
                                     UserService userService,CarrotGameRepository carrotGameRepository) {
        this.pointsService = pointsService;
        this.dailyTicketService = dailyTicketService;
        this.userService = userService;
        this.carrotGameRepository=carrotGameRepository;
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
        try {
            pointsService.changeUserPoints(userId, wagerPoints.negate());
            CarrotGame carrotGameSession =
                    createCarrotCacheSession(wagerPoints,userId);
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
                                               Long userId) {
        UserProfile user = userService.getUserById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        CarrotGame carrotGameSession = new CarrotGame(user,wagerPoints,
                NUMBER_OF_BOOMS);
        carrotGameRepository.save(carrotGameSession);
        return carrotGameSession;

    }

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
     *   If this was the last carrot, the game is marked as won and the
     *   remaining tiles are revealed and winnings are apply to players
     *   points.
     * </p>
     *
     * <p>
     * After processing the click, the game state is updated (tiles, carrots/bombs remaining,
     * win/loss status, last activity timestamp) and persisted in the repository.
     * </p>
     *
     * @param game          the {@link CarrotGame} instance being played
     * @param indexClickTile the 1-based index of the clicked tile (converted internally to 0-based)
     * @return              the outcome of the click:
     *                      <ul>
     *                        <li>1 if the tile was a bomb</li>
     *                        <li>0 if the tile was a carrot</li>
     *                      </ul>
     */
    public int playClick(CarrotGame game ,int indexClickTile){
        indexClickTile= indexClickTile-1;
        boolean bomb = new Random().nextBoolean();
        int outcome = bomb ? 1 : 0;
        //TODO: CHANGE PROBALILITY
        game.setOneReveledTile(indexClickTile, outcome);
        if(bomb) {
          game.markLost();
          int bombsLeft = game.getNumberOfBombsRemaining() - 1;
          game.setNumberOfBombsRemaining(bombsLeft);
          revealRemainingTilesRandomly(game);
          game.setWinnings(BigDecimal.ZERO);
          carrotGameRepository.delete(game);
        } else {
           int carrotsLeft =game.getNumberOfCarrotsRemaining()-1;
           game.setNumberOfCarrotsRemaining(carrotsLeft);
           BigDecimal winnings =game.getWinnings();
           //todo: currently we add 5 each time it get a carrot
            game.setWinnings(winnings.add(BigDecimal.valueOf(0.5)));
           if (carrotsLeft==0){
               game.markWon();
               revealRemainingTilesRandomly(game);
               carrotGameRepository.delete(game);
           } else {
               game.touch();
               carrotGameRepository.save(game);
           }

        }

        return outcome;
    }

    /**
     * Reveals all remaining unrevealed tiles on the game board randomly.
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
    private void revealRemainingTilesRandomly(CarrotGame game) {
        List<Integer> board = game.getRevealedTiles();
        List<Integer> unrevealedIndices = new ArrayList<>();
        int carrotsLeft = game.getNumberOfCarrotsRemaining();
        int bombsLeft= game.getNumberOfBombsRemaining();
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
    }

}