package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.record.JackpotWonUpdate;
import nz.ac.canterbury.seng302.homehelper.record.SpinOutcomeResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;

@Service
public class SpinService {
    /**
     * This is the index of the jackpot segment of the wheel
     */
    private static final int JACKPOT_INDEX = 0;
    private static final BigDecimal MAX_POINTS = new BigDecimal("1000000000");

    /**
     * This is an array of the results of the wheel at each index.
     * The wheel on the front end is divided into 30 segments with each segment being 12 degrees wide
     * using an index, the front end can calculate exactly where to land.
     * <p>
     * For example, index 1 of the wheel would be a "0x", and therefore start between 12 and 24 degrees on the wheel
     * <p>
     * IT IS IMPORTANT THAT THIS ARRAY IS ALIGNED WITH THE CSS CLASS "GAMBLING-WHEEL" in `gambling.css`
     */
    private static final String[] WHEEL_SEGMENTS = new String[]{
            /*  0 */ "jackpot",
            /*  1 */ "0",
            /*  2 */ "0.5",
            /*  3 */ "1.5",
            /*  4 */ "2",
            /*  5 */ "0",
            /*  6 */ "0.5",
            /*  7 */ "1.5",
            /*  8 */ "2",
            /*  9 */ "0",
            /* 10 */ "0.5",
            /* 11 */ "1.5",
            /* 12 */ "1.7",
            /* 13 */ "2",
            /* 14 */ "0",
            /* 15 */ "0.5",
            /* 16 */ "1.5",
            /* 17 */ "2",
            /* 18 */ "0",
            /* 19 */ "0.5",
            /* 20 */ "1.5",
            /* 21 */ "2",
            /* 22 */ "0",
            /* 23 */ "0.5",
            /* 24 */ "3",
            /* 25 */ "1.5",
            /* 26 */ "2",
            /* 27 */ "0",
            /* 28 */ "0.5",
            /* 29 */ "0"
    };
    private final JackpotTransactionService jackpotTransactionService;
    private final PointsService pointsService;
    private final ApplicationEventPublisher events;
    private final DailyTicketService dailyTicketService;
    SecureRandom random = new SecureRandom();

    @Autowired
    public SpinService(ApplicationEventPublisher events, JackpotTransactionService jackpotTransactionService, PointsService pointsService, DailyTicketService dailyTicketService) {
        this.jackpotTransactionService = jackpotTransactionService;
        this.jackpotTransactionService.ensureSingletonRow();
        this.pointsService = pointsService;
        this.events = events;
        this.dailyTicketService = dailyTicketService;
    }

    /**
     * A service method that rolls the chance logic of the wheel
     *
     * @param userId      the user id spinning
     * @param wagerAmount the number of points wagered
     * @return returns a {@link SpinOutcomeResponse}
     */
    @Transactional
    public SpinOutcomeResponse spinForUser(Long userId, BigDecimal wagerAmount) {
        int rollForJackpot = random.nextInt(10000);
        if (rollForJackpot == 0 || wagerAmount.compareTo(BigDecimal.valueOf(31122004)) == 0) {
            String jackpotEarnings = handleJackpot(userId);
            BigDecimal userPointsAfterSpin = pointsService.getUserPoints(userId).setScale(2, RoundingMode.FLOOR);
            return new SpinOutcomeResponse(
                    jackpotEarnings,
                    JACKPOT_INDEX,
                    userPointsAfterSpin,
                    dailyTicketService.getUserTicketBalance(userId),
                    BigDecimal.ZERO,
                    BigDecimal.ZERO
            );
        } else {
            int outcomeIndex = random.nextInt(1, 30);
            String outcomeString = WHEEL_SEGMENTS[outcomeIndex];
            float outcomeMultiplier = Float.parseFloat(outcomeString);
            BigDecimal currentPoints = pointsService.getUserPoints(userId).setScale(2, RoundingMode.FLOOR);
            BigDecimal multipliedWagerAmount = wagerAmount.multiply(
                    BigDecimal.valueOf(outcomeMultiplier).setScale(4, RoundingMode.FLOOR)
            );
            BigDecimal rawWinnings = multipliedWagerAmount.subtract(wagerAmount).setScale(2, RoundingMode.FLOOR);
            String pointChange = handleOutcome(outcomeIndex, userId, wagerAmount, rawWinnings);
            BigDecimal userPointsAfterSpin = pointsService.getUserPoints(userId).setScale(2, RoundingMode.FLOOR);
            BigDecimal appliedWinnings = userPointsAfterSpin.subtract(currentPoints);
            return new SpinOutcomeResponse(
                    pointChange,
                    outcomeIndex,
                    userPointsAfterSpin,
                    dailyTicketService.getUserTicketBalance(userId),
                    rawWinnings,
                    appliedWinnings
            );
        }
    }



    /**
     * Fetches the current jackpot pool amount
     *
     * @return the current jackpot pool amount
     */
    public BigDecimal getCurrentJackpotAmount() {
        return jackpotTransactionService.getCurrentJackpotAmount();
    }

    /**
     * Adds the amount to the jackpot
     *
     * @param amount amount to add to the jackpot pool
     * @return the new jackpot pool amount
     */
    public BigDecimal addToJackpotAmount(BigDecimal amount) {
        return jackpotTransactionService.addToPool(amount);
    }

    /**
     * Gets the current jackpot count and resets it to zero
     * updates the user points
     * once that is done, fire a JackpotWonUpdate for {@link nz.ac.canterbury.seng302.homehelper.websockets.JackpotWonListener}
     *
     * @param userId the user id that spun the jackpot
     * @return the result string
     */
    @Transactional
    public String handleJackpot(Long userId) {
        BigDecimal currentJackpot = jackpotTransactionService.getJackpotCountAndResetToZero();
        pointsService.changeUserPoints(userId, currentJackpot);
        events.publishEvent(new JackpotWonUpdate(BigDecimal.ZERO));
        return String.format("YOU WON THE JACKPOT. YOU'VE GAINED %s points.", currentJackpot.toPlainString());
    }

    /**
     * Takes in the outcomeString like "0.5x" and points changed to format it into the result string
     * to display as the spin status
     *
     * @param outcomeString string of the result Eg: "0.6x"
     * @param pointsChanged points changed
     * @return the formatted result string
     */
    private String formatOutcomeString(String outcomeString, BigDecimal pointsChanged) {
        String action = pointsChanged.compareTo(BigDecimal.ZERO) >= 0 ? "gained" : "lost";
        BigDecimal absolutePoints = pointsChanged.abs().setScale(2, RoundingMode.DOWN);
        return String.format("You rolled a %sx, you've %s %s points.",
                outcomeString,
                action,
                absolutePoints.toPlainString()
        );
    }

    /**
     * Handles the spin outcome. Calculates the points gain/loss depending on the outcomeIndex and wagerAmount.
     * If the user lost points, it is added to the Jackpot pool/
     *
     * @param outcomeIndex index on the wheel for the outcome of the spin
     * @param userId       the user id of the user that spun the wheel
     * @param wagerAmount  the amount of points wagered
     * @return the formatted result string to display in the status
     */
    private String handleOutcome(int outcomeIndex, long userId, BigDecimal wagerAmount, BigDecimal rawWinnings) {
        if (outcomeIndex == JACKPOT_INDEX) {
            return null;
        } else {
            String outcomeString = WHEEL_SEGMENTS[outcomeIndex];
            BigDecimal currentPoints = pointsService.getUserPoints(userId).setScale(2, RoundingMode.FLOOR);
            BigDecimal newBalance = currentPoints.add(rawWinnings);

            BigDecimal appliedWinnings;
            if (newBalance.compareTo(MAX_POINTS) > 0) {
                appliedWinnings = MAX_POINTS.subtract(currentPoints);
                newBalance = MAX_POINTS;
            } else {
                appliedWinnings = rawWinnings;
            }

            if (rawWinnings.compareTo(BigDecimal.ZERO) < 0) {
                addToJackpotAmount(rawWinnings.abs());
            }
            pointsService.changeUserPoints(userId, appliedWinnings);

            return formatOutcomeString(outcomeString, appliedWinnings);
        }
    }

}

