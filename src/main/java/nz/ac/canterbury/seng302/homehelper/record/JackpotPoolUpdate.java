package nz.ac.canterbury.seng302.homehelper.record;

import java.math.BigDecimal;

/**
 * This is the websocket update that gets pushed whenever a jackpot pool count has changed
 *
 * @param jackpotPoolCount long of the current jackpot pool count
 */
public record JackpotPoolUpdate(
        BigDecimal jackpotPoolCount
) {
}
