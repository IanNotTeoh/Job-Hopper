package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.record.InvalidLuckyWarrenWagerResponse;
import nz.ac.canterbury.seng302.homehelper.record.LuckyWarrenWagerRequest;
import nz.ac.canterbury.seng302.homehelper.record.LuckyWarrenWagerResponse;
import nz.ac.canterbury.seng302.homehelper.record.ValidLuckyWarrenWagerResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class LuckyWarrenService {
    private final PointsService pointsService;
    private final DailyTicketService dailyTicketService;

    // CHATGPT generated bd() method, multipliers and payout table, reflects the payout table in HTML
    private static BigDecimal bd(double v) {
        return BigDecimal.valueOf(v);
    }

    private static final BigDecimal X0  = bd(0);    // loss
    private static final BigDecimal X01 = bd(0.1);
    private static final BigDecimal X02 = bd(0.2);
    private static final BigDecimal X03 = bd(0.3);
    private static final BigDecimal X05 = bd(0.5);
    private static final BigDecimal X1 = bd(1);
    private static final BigDecimal X2  = bd(2);
    private static final BigDecimal X3  = bd(3);
    private static final BigDecimal X4  = bd(4);
    private static final BigDecimal X5  = bd(5);
    private static final BigDecimal X6  = bd(6);
    private static final BigDecimal X8  = bd(8);
    private static final BigDecimal X10 = bd(10);
    private static final BigDecimal X12 = bd(12);
    private static final BigDecimal X14 = bd(14);
    private static final BigDecimal X15 = bd(15);

    private static final BigDecimal[][] PAY_OUT_TABLE = new BigDecimal[][]{
            null,
            new BigDecimal[]{ X0, X3 },
            new BigDecimal[]{ X0, X01, X2 },
            new BigDecimal[]{ X0, X01, X05, X3 },
            new BigDecimal[]{ X0, X01, X03, X1,  X4 },
            new BigDecimal[]{ X0, X01, X02, X05, X2,  X6 },
            new BigDecimal[]{ X0, X01, X02, X05, X1,  X3,  X8 },
            new BigDecimal[]{ X0, X01, X02, X05, X1,  X2,  X5,  X10 },
            new BigDecimal[]{ X0, X01, X02, X05, X1,  X2,  X4,  X6,  X12 },
            new BigDecimal[]{ X0, X01, X02, X05, X1,  X2,  X3,  X6,  X8,  X12, X14 },
            new BigDecimal[]{ X0, X01, X02, X05, X1,  X2,  X3,  X5,  X6,  X12, X15 }
    };


    @Autowired
    public LuckyWarrenService(PointsService pointsService, DailyTicketService dailyTicketService) {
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
            return new ValidLuckyWarrenWagerResponse(pointsService.getUserPoints(userId), dailyTicketService.getUserTicketBalance(userId));
        } catch (Exception e) {
            return new InvalidLuckyWarrenWagerResponse(e.getMessage());
        }
    }

    private static BigDecimal getMultiplier(int selectedNumbersCount, int matchesCount) {
        if (selectedNumbersCount < 1 || selectedNumbersCount >= PAY_OUT_TABLE.length) return X0;
        BigDecimal[] row = PAY_OUT_TABLE[selectedNumbersCount];
        if (row == null || matchesCount < 0 || matchesCount >= row.length) return X0;
        return row[matchesCount];
    }
}