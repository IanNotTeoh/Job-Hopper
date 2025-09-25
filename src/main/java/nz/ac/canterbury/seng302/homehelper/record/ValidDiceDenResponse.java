package nz.ac.canterbury.seng302.homehelper.record;

import nz.ac.canterbury.seng302.homehelper.enums.HopRollGameStatus;

import java.math.BigDecimal;

/**
 * Represents a valid response for a Dice Den wager request.
 * This response is used when a wager submission has been successfully processed.
 *
 * @param userPointBalance  The user's updated point balance after deducting the wager amount.
 * @param userTicketBalance The user's updated ticket balance after consuming one ticket for the roll.
 * @param winnings          The amount of points won from the wager. May be {@code BigDecimal.ZERO} if the wager was lost.
 * @param status            The current status of the Hop Roll game after the wager has been processed.
 * @param resultMessage     A descriptive message summarizing the result of the wager (e.g. win, loss, or special outcome).
 */
public record ValidDiceDenResponse(BigDecimal userPointBalance,
                                   long userTicketBalance,
                                   BigDecimal winnings ,
                                   HopRollGameStatus status,
                                   String resultMessage, int drawnNumber) implements DiceDenGameResponse {
}
