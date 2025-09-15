package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.record.CarrotCacheWagerRequest;
import nz.ac.canterbury.seng302.homehelper.record.CarrotCacheWagerResponse;
import nz.ac.canterbury.seng302.homehelper.record.InvalidCarrotWagerResponse;
import nz.ac.canterbury.seng302.homehelper.record.ValidCarrotWagerResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class CarrotCacheSessionService {
    private final PointsService pointsService;
    private final DailyTicketService dailyTicketService;

    @Autowired
    public CarrotCacheSessionService(PointsService pointsService, DailyTicketService dailyTicketService) {
        this.pointsService = pointsService;
        this.dailyTicketService = dailyTicketService;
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
            // TODO: CALL THE GAME SESSION CREATION HERE :)
            return new ValidCarrotWagerResponse(1L, pointsService.getUserPoints(userId), dailyTicketService.getUserTicketBalance(userId));
        } catch (Exception e) {
            return new InvalidCarrotWagerResponse(e.getMessage());
        }
    }
}