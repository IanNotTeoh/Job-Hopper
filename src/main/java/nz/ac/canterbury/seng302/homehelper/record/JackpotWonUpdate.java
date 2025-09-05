package nz.ac.canterbury.seng302.homehelper.record;

import java.math.BigDecimal;

/**
 * Event fired when a jackpot is won to be caught by AFTER_TRANSACTION event listeners
 *
 * @param newPoolAmount 0 by default
 */
public record JackpotWonUpdate(
        BigDecimal newPoolAmount
) {
}
