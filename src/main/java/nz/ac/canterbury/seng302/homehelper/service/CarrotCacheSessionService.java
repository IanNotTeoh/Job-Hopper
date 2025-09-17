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
            CarrotGame carrotGameSession =createCarrotCacheSession(userId);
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

    public CarrotGame createCarrotCacheSession(Long userId) {
        UserProfile user = userService.getUserById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        CarrotGame carrotGameSession = new CarrotGame(user,NUMBER_OF_BOOMS);
        carrotGameRepository.save(carrotGameSession);
        return carrotGameSession;

    }

    public CarrotGame getCarrotCacheSession(UUID sessionId) {
        return carrotGameRepository.findCarrotGameByUUID(sessionId)
                        .orElseThrow(() -> new IllegalArgumentException("Game session not found: " + sessionId));

    }

    public int playClick(CarrotGame game ,int indexClickTile){
        indexClickTile= indexClickTile-1;
        boolean bomb = new Random().nextBoolean();
        int outcome = bomb ? 1 : 0;

        game.setOneReveledTile(indexClickTile, outcome);
        if(bomb) {
          game.markLost();
          int carrotsLeft = game.getNumberOfCarrotsRemaining();
          int bombsLeft = game.getNumberOfBombsRemaining() - 1;
          revealRemainingTilesRandomly(game, carrotsLeft, bombsLeft);
        } else {
           int carrotsLeft =game.getNumberOfCarrotsRemaining()-1;
           if (carrotsLeft==0){
               int bombsLeft = game.getNumberOfBombsRemaining();
               game.markWon();
               revealRemainingTilesRandomly(game, carrotsLeft, bombsLeft);
           } else {
               game.setNumberOfCarrotsRemaining(carrotsLeft);
           }
        }
        game.touch();
        carrotGameRepository.save(game);
        return outcome;
    }

    private void revealRemainingTilesRandomly(CarrotGame game, int carrotsLeft, int bombsLeft) {
        List<Integer> board = game.getRevealedTiles();
        List<Integer> unrevealedIndices = new ArrayList<>();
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