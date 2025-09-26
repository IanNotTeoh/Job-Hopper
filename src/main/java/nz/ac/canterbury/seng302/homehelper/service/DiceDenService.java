package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.enums.HopRollGameStatus;
import nz.ac.canterbury.seng302.homehelper.record.DiceDenGameRequest;
import nz.ac.canterbury.seng302.homehelper.record.DiceDenGameResponse;
import nz.ac.canterbury.seng302.homehelper.record.InvalidDiceDenGameResponse;
import nz.ac.canterbury.seng302.homehelper.record.ValidDiceDenResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.util.NoSuchElementException;

@Service
public class DiceDenService {
    private final PointsService pointsService;
    private final DailyTicketService dailyTicketService;
    private final UserService userService;

    @Autowired
    public DiceDenService(PointsService pointsService, DailyTicketService dailyTicketService, UserService userService) {
        this.pointsService = pointsService;
        this.dailyTicketService = dailyTicketService;
        this.userService = userService;
    }

    /**
     * The method that handles deducting the user wager amount for dice den and creating a dice den game
     * for the user.
     *
     * @param diceDenGameRequest {@link DiceDenGameRequest}
     * @return a {@link ValidDiceDenResponse} upon success, {@link InvalidDiceDenGameResponse} otherwise
     */
    public DiceDenGameResponse handleValidDiceDenRequest(DiceDenGameRequest diceDenGameRequest) {
        Long userId = diceDenGameRequest.userID();
        BigDecimal wagerPoints = diceDenGameRequest.wagerPoints();
        try {
            pointsService.changeUserPoints(userId, wagerPoints.negate());
            return handleDiceRoll(diceDenGameRequest);
        } catch (Exception e) {
            return new InvalidDiceDenGameResponse(e.getMessage());
        }
    }

    /**
     * Handles the logic for a dice roll in the Dice Den game. Determines the outcome of the game
     * (win or loss) based on a random draw number, the user's selected win chance, and wagered points.
     * Updates the user's profile accordingly and generates a response indicating the result of the game.
     *
     * @param diceDenGameRequest the request containing the user's details, wagered points, and win chance
     * @return a {@link DiceDenGameResponse} that encapsulates the outcome of the dice roll, including
     * the result (win or loss), updated user balances, and a result message
     */
    private DiceDenGameResponse handleDiceRoll(DiceDenGameRequest diceDenGameRequest) {
        int drawNumber = drawNumber();
        int chances = diceDenGameRequest.winChance();
        int userSelected = 100 - chances;
        UserProfile userProfile = userService.getUserById(diceDenGameRequest.userID()).orElseThrow(() -> new NoSuchElementException("User not found with id: " + diceDenGameRequest.userID()));

        DiceDenGameResponse result;
        if (drawNumber >= userSelected) {
            result = handleWinGame(userProfile, diceDenGameRequest.wagerPoints(), chances, drawNumber);
        } else {
            result = handleLostGame(userProfile, drawNumber);
        }
        return result;
    }

    /**
     * Handles the logic for processing a winning scenario in the Dice Den game. Calculates the winnings
     * based on the wagered points, win chance, and predefined multiplier formula. Updates the user's
     * point balance with the winnings and generates a response indicating the successful outcome of the game.
     *
     * @param userProfile The user's profile which contains their current point balance and other details.
     * @param wagerPoints The number of points the user wagered in the game.
     * @param chances     The win chance selected by the user (expressed as a percentage).
     * @param drawNumber  The randomly generated number used to determine the outcome of the game.
     * @return A {@link DiceDenGameResponse} encapsulating the details of the win, including the winnings,
     * updated user balances, and a success message.
     */
    private DiceDenGameResponse handleWinGame(UserProfile userProfile, BigDecimal wagerPoints, int chances, int drawNumber) {
        BigDecimal pointsBeforeWin = userProfile.getPoints();
        BigDecimal selected = BigDecimal.valueOf(chances);
        BigDecimal multiplier = BigDecimal.valueOf(100).divide(selected, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("0.99"));
        BigDecimal winnings = multiplier.multiply(wagerPoints).setScale(0, RoundingMode.FLOOR);

        pointsService.changeUserPoints(userProfile.getUid(), winnings);
        String winMessage = "What a roll!\n" + winnings + " points hopping straight to you!";

        return new ValidDiceDenResponse(pointsBeforeWin, userProfile.getTicketBalance(), winnings, HopRollGameStatus.WON, winMessage, drawNumber);
    }

    /**
     * Handles the outcome of a lost game in the Dice Den. Generates a response indicating
     * that the user has not won any points, with a corresponding message and game result.
     *
     * @param userProfile The user's profile which contains their current point balance and other details.
     * @param drawNumber  The randomly generated number used to determine the outcome of the game.
     * @return A {@link DiceDenGameResponse} encapsulating the details of the loss, including the
     * updated user balances, the loss message, and the game status.
     */
    private DiceDenGameResponse handleLostGame(UserProfile userProfile, int drawNumber) {
        String loseMessage = "Tough roll… no points this time.\nBetter luck on the next hop!";
        return new ValidDiceDenResponse(userProfile.getPoints(), userProfile.getTicketBalance(), BigDecimal.ZERO, HopRollGameStatus.LOST, loseMessage, drawNumber);
    }

    /**
     * Generates a random number between 2 and 98 (inclusive).
     *
     * @return a randomly generated integer between 2 and 98
     */
    public int drawNumber() {
        SecureRandom random = new SecureRandom();
        return 2 + random.nextInt(97);
    }
}