package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.record.InvalidLuckyWarrenWagerResponse;
import nz.ac.canterbury.seng302.homehelper.record.LuckyWarrenWagerRequest;
import nz.ac.canterbury.seng302.homehelper.record.LuckyWarrenWagerResponse;
import nz.ac.canterbury.seng302.homehelper.record.ValidLuckyWarrenWagerResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class LuckyWarrenService {
    private final PointsService pointsService;
    private final DailyTicketService dailyTicketService;
    private final UserService userService;
    private final Integer DRAW_COUNT = 10;
    private final Integer MAX_GRID_NUM = 40;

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
    public LuckyWarrenService(PointsService pointsService, DailyTicketService dailyTicketService, UserService userService) {
        this.pointsService = pointsService;
        this.dailyTicketService = dailyTicketService;
        this.userService = userService;
    }

    @Transactional
    public ValidLuckyWarrenWagerResponse playRound(LuckyWarrenWagerRequest request) {
        final Long userId = request.userID();
        userService.getUserById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        BigDecimal wagerPoints = request.wagerPoints();
        chargeTicketAndWager(userId, wagerPoints);

        List<Integer> selectedNumbers = request.selectedNumbers();
        List<Integer> drawnNumbers = drawSystemNumbers();
        List<Integer> matchedNumbers = findMatches(selectedNumbers, drawnNumbers);
        int matchedNumbersCount = matchedNumbers.size();
        BigDecimal multiplier = getMultiplier(selectedNumbers.size(), matchedNumbersCount);
        BigDecimal rawWinnings = wagerPoints.multiply(multiplier).setScale(2, RoundingMode.FLOOR);
        BigDecimal appliedWinnings = rawWinnings.subtract(wagerPoints).setScale(2, RoundingMode.FLOOR);

        if (appliedWinnings.compareTo(BigDecimal.ZERO) != 0) {
            pointsService.changeUserPoints(userId, appliedWinnings);
        }
        BigDecimal newUserPointBalance = pointsService.getUserPoints(userId);
        Long updatedTickets = dailyTicketService.getUserTicketBalance(userId);

        return new ValidLuckyWarrenWagerResponse(
                newUserPointBalance,
                updatedTickets,
                drawnNumbers,
                matchedNumbers,
                matchedNumbersCount,
                multiplier,
                rawWinnings,
                appliedWinnings,
                "Note: your final winnings are floored to 2 decimal places."
        );
    }

    private BigDecimal getMultiplier(int selectedNumbersCount, int matchesCount) {
        if (selectedNumbersCount < 1 || selectedNumbersCount >= PAY_OUT_TABLE.length) return X0;
        BigDecimal[] row = PAY_OUT_TABLE[selectedNumbersCount];
        if (matchesCount < 0 || matchesCount >= row.length) return X0;
        return row[matchesCount];
    }

    private void chargeTicketAndWager(Long userId, BigDecimal wager) {
        dailyTicketService.deductOneTicketFromUser(userId);
        pointsService.changeUserPoints(userId, wager.negate());
    }

    public List<Integer> drawSystemNumbers() {
        List<Integer> potentialNums = new ArrayList<>();
        for (int i = 1; i <= MAX_GRID_NUM; i++) {
            potentialNums.add(i);
        }
        Collections.shuffle(potentialNums);
        return new ArrayList<>(potentialNums.subList(0, DRAW_COUNT));
    }

    public List<Integer> findMatches(List<Integer> selectedNumbers, List<Integer> drawnNumbers) {
        List<Integer> matches = new ArrayList<>();
        for (Integer n : selectedNumbers) {
            if (drawnNumbers.contains(n)) {
                matches.add(n);
            }
        }
        return matches;
    }
}