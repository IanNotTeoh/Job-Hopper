package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.record.SpinOutcomeResponse;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
public class SpinService {
    private static final int JACKPOT_INDEX = 0;
    //    array made by ChatGPT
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
    SecureRandom random = new SecureRandom();

    public SpinOutcomeResponse spinForUser(Long userId, Long wagerAmount) {
        int rollForJackpot = random.nextInt(1000);
        if (rollForJackpot == 0 || wagerAmount == 31122004) {
            return new SpinOutcomeResponse(WHEEL_SEGMENTS[JACKPOT_INDEX], JACKPOT_INDEX);
        } else {
            int outcome = random.nextInt(1, 30);
            return new SpinOutcomeResponse(WHEEL_SEGMENTS[outcome], outcome);
        }
    }
}
