package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.record.InvalidLuckyWarrenWagerResponse;
import nz.ac.canterbury.seng302.homehelper.record.LuckyWarrenWagerRequest;
import nz.ac.canterbury.seng302.homehelper.record.LuckyWarrenWagerResponse;
import nz.ac.canterbury.seng302.homehelper.record.ValidLuckyWarrenWagerResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class LuckyWarrenSessionService {
    private final PointsService pointsService;
    private final DailyTicketService dailyTicketService;

    @Autowired
    public LuckyWarrenSessionService(PointsService pointsService, DailyTicketService dailyTicketService) {
        this.pointsService = pointsService;
        this.dailyTicketService = dailyTicketService;
    }

    /**
     * The method that handles deducting the user wager amount for lucky warren and creating a lucky warren game session
     * for the user.
     *
     * @param luckyWarrenWagerRequest {@link LuckyWarrenWagerRequest}
     * @return a {@link ValidLuckyWarrenWagerResponse} upon success, {@link InvalidLuckyWarrenWagerResponse} otherwise
     */
    public LuckyWarrenWagerResponse handleValidLuckyWarrenRequest(LuckyWarrenWagerRequest luckyWarrenWagerRequest) {
        Long userId = luckyWarrenWagerRequest.userID();
        BigDecimal wagerPoints = luckyWarrenWagerRequest.wagerPoints();
        try {
            pointsService.changeUserPoints(userId, wagerPoints.negate());
            // TODO: CALL THE GAME SESSION CREATION HERE :)
            return new ValidLuckyWarrenWagerResponse(1L, pointsService.getUserPoints(userId), dailyTicketService.getUserTicketBalance(userId));
        } catch (Exception e) {
            return new InvalidLuckyWarrenWagerResponse(e.getMessage());
        }
    }
}