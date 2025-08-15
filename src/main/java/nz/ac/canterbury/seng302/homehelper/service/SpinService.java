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
            /*  1 */ "0x",
            /*  2 */ "0.5x",
            /*  3 */ "1.5x",
            /*  4 */ "2x",
            /*  5 */ "0x",
            /*  6 */ "0.5x",
            /*  7 */ "1.5x",
            /*  8 */ "2x",
            /*  9 */ "0x",
            /* 10 */ "0.5x",
            /* 11 */ "1.5x",
            /* 12 */ "1.7x",
            /* 13 */ "2x",
            /* 14 */ "0x",
            /* 15 */ "0.5x",
            /* 16 */ "1.5x",
            /* 17 */ "2x",
            /* 18 */ "0x",
            /* 19 */ "0.5x",
            /* 20 */ "1.5x",
            /* 21 */ "2x",
            /* 22 */ "0x",
            /* 23 */ "0.5x",
            /* 24 */ "3x",
            /* 25 */ "1.5x",
            /* 26 */ "2x",
            /* 27 */ "0x",
            /* 28 */ "0.5x",
            /* 29 */ "0x"
    };
    private final SimpMessagingTemplate messenger;
    private final JackpotTransactionService jackpotTransactionService;
    SecureRandom random = new SecureRandom();

    @Autowired
    public SpinService(SimpMessagingTemplate messenger, JackpotTransactionService jackpotTransactionService) {
        this.messenger = messenger;
        this.jackpotTransactionService = jackpotTransactionService;
        this.jackpotTransactionService.ensureSingletonRow();
    }

    /**
     * A service method that rolls the chance logic of the wheel
     *
     * @param userId      the user id spinning
     * @param wagerAmount the number of points wagered
     * @return returns a {@link SpinOutcomeResponse}
     */
    public SpinOutcomeResponse spinForUser(Long userId, Long wagerAmount) {
        // TODO: ADD POINT ADDITION OR REDUCTION LOGIC HERE
        // TODO: MAKE THE OUTCOME STRING DISPLAY THE POINTS GAIN OR LOST AS OPPOSED TO "0X"
        // TODO: IMPLEMENT QUEUE SYSTEM TO PREVENT RACE CONDITIONS, LOOK INTO BUCKET4J
        int rollForJackpot = random.nextInt(1000);
        if (rollForJackpot == 0 || wagerAmount == 31122004) {
            handleJackpot(userId);
            return new SpinOutcomeResponse(WHEEL_SEGMENTS[JACKPOT_INDEX], JACKPOT_INDEX);
        } else {
            int outcome = random.nextInt(1, 30);
            return new SpinOutcomeResponse(WHEEL_SEGMENTS[outcome], outcome);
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
    public void handleJackpot(Long userId) {
        long newJackpotAmount = jackpotTransactionService.resetToZero();
        broadcast(newJackpotAmount);
        // TODO: ADD JACKPOT POINT ADDITION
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
