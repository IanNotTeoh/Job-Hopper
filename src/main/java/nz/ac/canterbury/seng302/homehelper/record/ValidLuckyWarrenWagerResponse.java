package nz.ac.canterbury.seng302.homehelper.record;

import java.math.BigDecimal;
import java.util.List;

 /**
 * Represents a valid response for a Lucky Warren wager request.
 * This response is used when a wager submission has been successfully processed.
 *
 * @param newUserPointBalance updated user point balance
 * @param newUserTicketBalance updated user ticket balance
 * @param drawnSystemNumbers the 10 unique numbers the system drew
 * @param matchedNumbers subset of drawn numbers the user selected
 * @param matchedNumbersCount size of matchedNumbers
 * @param multiplier payout multiplier derived from payout table
 * @param rawWinnings wager * multiplier, floored to 2dp
 * @param appliedWinnings rawWinnings - wager, the amount the user receives, floored to 2dp
 * @param message message for note that winnings are floored
 */
public record ValidLuckyWarrenWagerResponse(
        BigDecimal newUserPointBalance,
        long newUserTicketBalance,
        List<Integer> drawnSystemNumbers,
        List<Integer> matchedNumbers,
        int matchedNumbersCount,
        BigDecimal multiplier,
        BigDecimal rawWinnings,
        BigDecimal appliedWinnings,
        String message
        ) implements LuckyWarrenWagerResponse {
}