package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.enums.HopRollGameStatus;
import nz.ac.canterbury.seng302.homehelper.record.*;
import nz.ac.canterbury.seng302.homehelper.record.DiceDenGameResponse;
import nz.ac.canterbury.seng302.homehelper.record.InvalidDiceDenGameResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;
import  java.security.SecureRandom;

import java.math.BigDecimal;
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

    public DiceDenGameResponse handleDiceRoll(DiceDenGameRequest diceDenGameRequest) {
        int drawNumber = drawNumber();
        int chances = diceDenGameRequest.winChance();
        int userSelected = 100 - chances;
        DiceDenGameResponse result= null;
        long userId = diceDenGameRequest.userID();
        UserProfile userProfile = userService.getUserById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found with id: " + userId));
        if (drawNumber >= userSelected) {
            result= handleWinGame(userProfile, diceDenGameRequest.wagerPoints(),chances,drawNumber);
        } else {
            result =handleLostGame(userProfile ,drawNumber);
        }
        return result;
    }

    public DiceDenGameResponse handleWinGame(UserProfile userProfile, BigDecimal wagerPoints, int chances, int drawNumber) {

        BigDecimal userPointsBeforeWin = userProfile.getPoints();
        BigDecimal factor = new BigDecimal("0.99");
        BigDecimal base = BigDecimal.valueOf(100);
        BigDecimal selected = BigDecimal.valueOf(chances);
        BigDecimal multiplier =
                        base.divide(selected, 4, RoundingMode.HALF_UP)
                                .multiply(factor);
       BigDecimal winnings = multiplier.multiply(wagerPoints)
                .setScale(0, RoundingMode.FLOOR);

        userProfile.setPoints(userPointsBeforeWin.add(winnings));
        userService.updateUser(userProfile);
        String winMessage = "What a roll!\n" + winnings + " points hopping straight to you!";
        return new ValidDiceDenResponse(userPointsBeforeWin,userProfile.getTicketBalance(),winnings,HopRollGameStatus.WON, winMessage,drawNumber);
    }
    public DiceDenGameResponse handleLostGame(UserProfile userProfile , int drawNumber) {
        String loseMessage = "Tough roll… no points this time.\nBetter luck on the next hop!";
        return new ValidDiceDenResponse(userProfile.getPoints(),userProfile.getTicketBalance(),BigDecimal.ZERO,HopRollGameStatus.LOST, loseMessage,drawNumber);
    }

    private  int drawNumber() {
        SecureRandom random = new SecureRandom();
        return random.nextInt(100) + 1;
    }


}