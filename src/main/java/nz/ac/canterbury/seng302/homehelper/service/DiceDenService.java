package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.record.DiceDenWagerRequest;
import nz.ac.canterbury.seng302.homehelper.record.DiceDenWagerResponse;
import nz.ac.canterbury.seng302.homehelper.record.InvalidDiceDenWagerResponse;
import nz.ac.canterbury.seng302.homehelper.record.ValidDiceDenWagerResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class DiceDenService {
    private final PointsService pointsService;
    private final DailyTicketService dailyTicketService;

    @Autowired
    public DiceDenService(PointsService pointsService, DailyTicketService dailyTicketService) {
        this.pointsService = pointsService;
        this.dailyTicketService = dailyTicketService;
    }

    /**
     * The method that handles deducting the user wager amount for dice den and creating a dice den game
     * for the user.
     *
     * @param diceDenWagerRequest {@link DiceDenWagerRequest}
     * @return a {@link ValidDiceDenWagerResponse} upon success, {@link InvalidDiceDenWagerResponse} otherwise
     */
    public DiceDenWagerResponse handleValidDiceDenRequest(DiceDenWagerRequest diceDenWagerRequest) {
        Long userId = diceDenWagerRequest.userID();
        BigDecimal wagerPoints = diceDenWagerRequest.wagerPoints();
        try {
            pointsService.changeUserPoints(userId, wagerPoints.negate());
            return new ValidDiceDenWagerResponse(pointsService.getUserPoints(userId), dailyTicketService.getUserTicketBalance(userId));
        } catch (Exception e) {
            return new InvalidDiceDenWagerResponse(e.getMessage());
        }
    }
}