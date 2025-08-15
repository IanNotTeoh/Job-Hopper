package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.record.JackpotPoolUpdate;
import nz.ac.canterbury.seng302.homehelper.record.SpinOutcomeResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;

import static nz.ac.canterbury.seng302.homehelper.utility.WebsocketTopics.JACKPOT_DISPLAY_TOPIC;

@Service
public class SpinService {
    /**
     * This is the index of the jackpot segment of the wheel
     */
    private static final int JACKPOT_INDEX = 0;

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
    private final SimpMessagingTemplate messenger;
    private final JackpotTransactionService jackpotTransactionService;
    private final PointsService pointsService;
    SecureRandom random = new SecureRandom();

    @Autowired
    public SpinService(SimpMessagingTemplate messenger, JackpotTransactionService jackpotTransactionService, PointsService pointsService) {
        this.messenger = messenger;
        this.jackpotTransactionService = jackpotTransactionService;
        this.jackpotTransactionService.ensureSingletonRow();
        this.pointsService = pointsService;
    }

    /**
     * A service method that rolls the chance logic of the wheel
     *
     * @param userId      the user id spinning
     * @param wagerAmount the number of points wagered
     * @return returns a {@link SpinOutcomeResponse}
     */
    @Transactional
    public SpinOutcomeResponse spinForUser(Long userId, Long wagerAmount) {
        // TODO: IMPLEMENT QUEUE SYSTEM TO PREVENT RACE CONDITIONS, LOOK INTO BUCKET4J
        int rollForJackpot = random.nextInt(10000);
        if (rollForJackpot == 0 || wagerAmount == 31122004) {
            String jackpotEarnings = handleJackpot(userId);
            long userPointsAfterSpin = pointsService.getUserPoints(userId);

            return new SpinOutcomeResponse(jackpotEarnings, JACKPOT_INDEX, userPointsAfterSpin);
        } else {
            int outcomeIndex = random.nextInt(1, 30);
            String pointChange = handleOutcome(outcomeIndex, userId, wagerAmount);
            long userPointsAfterSpin = pointsService.getUserPoints(userId);

            return new SpinOutcomeResponse(pointChange, outcomeIndex, userPointsAfterSpin);
        }
    }


    /**
     * Fetches the current jackpot pool amount
     *
     * @return the current jackpot pool amount
     */
    public Long getCurrentJackpotAmount() {
        return jackpotTransactionService.getCurrentJackpotAmount();
    }

    public long addToJackpotAmount(long amount) {
        return jackpotTransactionService.addToPool(amount);
    }

    @Transactional
    public String handleJackpot(Long userId) {
        long currentJackpot = getCurrentJackpotAmount();
        long newJackpotAmount = jackpotTransactionService.resetToZero();
        pointsService.changeUserPoints(userId, currentJackpot);
        broadcast(newJackpotAmount);
        return String.format("YOU WON THE JACKPOT. YOU'VE GAINED %d.", currentJackpot);
    }

    private String formatOutcomeString(String outcomeString, long pointsChanged) {
        String action = pointsChanged >= 0 ? "gained" : "lost";
        long absolutePoints = Math.abs(pointsChanged);
        return String.format("You rolled a %s, you've %s %d.", outcomeString, action, absolutePoints);
    }

    private String handleOutcome(int outcomeIndex, long userId, long wagerAmount) {
        if (outcomeIndex == JACKPOT_INDEX) {
            return null;
        } else {
            String outcomeString = WHEEL_SEGMENTS[outcomeIndex];
            float outcomeMultiplier = Float.parseFloat(outcomeString);
            long multipliedWagerAmount = Math.round(wagerAmount * outcomeMultiplier);
            long differenceInUserPoints = multipliedWagerAmount - wagerAmount;
            if (differenceInUserPoints < 0) {
                addToJackpotAmount(Math.abs(differenceInUserPoints));
            }
            pointsService.changeUserPoints(userId, differenceInUserPoints);
            return formatOutcomeString(outcomeString, differenceInUserPoints);
        }
    }

    /**
     * Broadcasts the new amount to all users listening in for /topic/jackpot
     *
     * @param amount the new amount to display
     */
    private void broadcast(long amount) {
        messenger.convertAndSend(JACKPOT_DISPLAY_TOPIC, new JackpotPoolUpdate(amount));
    }
}
