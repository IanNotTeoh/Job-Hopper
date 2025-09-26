package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.record.LuckyWarrenWagerRequest;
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
    private static final Integer DRAW_COUNT = 10;
    private static final Integer MAX_GRID_NUM = 40;
    /* Multiplier values */
    private static final BigDecimal X0 = bd(0);    // loss
    private static final BigDecimal X01 = bd(0.1);
    private static final BigDecimal X02 = bd(0.2);

    /* CHATGPT generated bd() method, multipliers and payout table */
    private static final BigDecimal X03 = bd(0.3);
    private static final BigDecimal X05 = bd(0.5);
    private static final BigDecimal X1 = bd(1);
    private static final BigDecimal X2 = bd(2);
    private static final BigDecimal X3 = bd(3);
    private static final BigDecimal X4 = bd(4);
    private static final BigDecimal X5 = bd(5);
    private static final BigDecimal X6 = bd(6);
    private static final BigDecimal X8 = bd(8);
    private static final BigDecimal X10 = bd(10);
    private static final BigDecimal X12 = bd(12);
    private static final BigDecimal X14 = bd(14);
    private static final BigDecimal X15 = bd(15);
    /* Payout multipliers by (selectedCount, matches), reflects HTML payout table */
    private static final BigDecimal[][] PAY_OUT_TABLE = new BigDecimal[][]{
            null,
            new BigDecimal[]{X0, X3},
            new BigDecimal[]{X0, X01, X2},
            new BigDecimal[]{X0, X01, X05, X3},
            new BigDecimal[]{X0, X01, X03, X1, X4},
            new BigDecimal[]{X0, X01, X02, X05, X2, X6},
            new BigDecimal[]{X0, X01, X02, X05, X1, X3, X8},
            new BigDecimal[]{X0, X01, X02, X05, X1, X2, X5, X10},
            new BigDecimal[]{X0, X01, X02, X05, X1, X2, X4, X6, X12},
            new BigDecimal[]{X0, X01, X02, X05, X1, X2, X3, X6, X8, X12, X14},
            new BigDecimal[]{X0, X01, X02, X05, X1, X2, X3, X5, X6, X12, X15}
    };
    private final PointsService pointsService;
    private final DailyTicketService dailyTicketService;
    private final UserService userService;

    @Autowired
    public LuckyWarrenService(PointsService pointsService, DailyTicketService dailyTicketService, UserService userService) {
        this.pointsService = pointsService;
        this.dailyTicketService = dailyTicketService;
        this.userService = userService;
    }

    /* Helper to convert value to BigDecimals */
    private static BigDecimal bd(double v) {
        return BigDecimal.valueOf(v);
    }

    /**
     * Handles playing a round of Lucky Warren. Recieeves input from request, draws system numbers,
     * compares to the users selected numbers to find matches, determines multipliers and calculates payout and winnings
     * from wager and updates user points and ticket balance.
     *
     * @param request body that holds selected numbers, wager, user for game play
     * @return ValidLuckyWarrenWagerResponse on valid play which holds various attributes to be reflected on frontend
     */
    @Transactional
    public ValidLuckyWarrenWagerResponse playRound(LuckyWarrenWagerRequest request) {
        final Long userId = request.userID();
        userService.getUserById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        BigDecimal wagerPoints = request.wagerPoints();
        chargeTicketAndWager(userId, wagerPoints);

        List<Integer> selectedNumbers = request.selectedNumbers();
        List<Integer> drawnNumbers = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        List<Integer> matchedNumbers = findMatches(selectedNumbers, drawnNumbers);
        int matchedNumbersCount = matchedNumbers.size();
        BigDecimal multiplier = getMultiplier(selectedNumbers.size(), matchedNumbersCount);
        BigDecimal rawWinnings = wagerPoints.multiply(multiplier).setScale(0, RoundingMode.FLOOR);

        if (rawWinnings.compareTo(BigDecimal.ZERO) != 0) {
            pointsService.changeUserPoints(userId, rawWinnings);
        }

        BigDecimal appliedWinnings = rawWinnings.subtract(wagerPoints).setScale(0, RoundingMode.FLOOR);
        BigDecimal newUserPointBalance = pointsService.getUserPoints(userId);
        Long updatedTickets = dailyTicketService.getUserTicketBalance(userId);
        String resultMessage = createResultMessage(appliedWinnings, matchedNumbersCount);

        return new ValidLuckyWarrenWagerResponse(
                newUserPointBalance,
                updatedTickets,
                drawnNumbers,
                matchedNumbers,
                resultMessage
        );
    }

    /**
     * Returns the payout multiplier for a given selection size and count of matches to drawn system numbers
     *
     * @param selectedNumbersCount count of numbers user selected (1-10)
     * @param matchesCount         count of how many of the selected numbers matched the system drawn numbers
     * @return the payout multiplier
     */
    private BigDecimal getMultiplier(int selectedNumbersCount, int matchesCount) {
        if (selectedNumbersCount < 1 || selectedNumbersCount >= PAY_OUT_TABLE.length) return X0;
        BigDecimal[] row = PAY_OUT_TABLE[selectedNumbersCount];
        if (matchesCount < 0 || matchesCount >= row.length) return X0;
        return row[matchesCount];
    }

    /**
     * Deducts one ticket and the wager amount from the user's balances.
     *
     * @param userId the user ID
     * @param wager  the wager amount to deduct
     */
    private void chargeTicketAndWager(Long userId, BigDecimal wager) {
        dailyTicketService.deductOneTicketFromUser(userId);
        pointsService.changeUserPoints(userId, wager.negate());
    }

    /**
     * Draws random unique numbers from the grid range
     *
     * @return a list of drawn numbers of size DRAW_COUNT (10)
     */
    public List<Integer> drawSystemNumbers() {
        List<Integer> potentialNums = new ArrayList<>();
        for (int i = 1; i <= MAX_GRID_NUM; i++) {
            potentialNums.add(i);
        }
        Collections.shuffle(potentialNums);
        return new ArrayList<>(potentialNums.subList(0, DRAW_COUNT));
    }

    /**
     * Computes the number of matches between user and system drawn numbers
     *
     * @param selectedNumbers the user's selected numbers
     * @param drawnNumbers    the system's drawn numbers
     * @return a list of numbers present in both lists
     */
    private List<Integer> findMatches(List<Integer> selectedNumbers, List<Integer> drawnNumbers) {
        List<Integer> matches = new ArrayList<>();
        for (Integer n : selectedNumbers) {
            if (drawnNumbers.contains(n)) {
                matches.add(n);
            }
        }
        return matches;
    }

    /**
     * Create game end result message depending on if user won or lost points
     *
     * @param appliedWinnings the total winnings/loss points
     * @return formatted message to display on frontend
     */
    private String createResultMessage(BigDecimal appliedWinnings, Integer matchedNumbersCount) {
        if (appliedWinnings.compareTo(BigDecimal.ZERO) > 0) {
            return "Lucky days!\nYou matched " + matchedNumbersCount + " numbers\nYou won " + appliedWinnings + " points!";
        } else if (appliedWinnings.compareTo(BigDecimal.ZERO) < 0) {
            return "No luck this time.\nYou matched " + matchedNumbersCount + "\nYou lost " + appliedWinnings.abs() + " points";
        } else {
            return "You broke even with 0 points and " + matchedNumbersCount + " numbers!";
        }
    }
}