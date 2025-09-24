package nz.ac.canterbury.seng302.homehelper.record;

import java.math.BigDecimal;
import java.util.List;

 /**
 * Represents a valid response for a Lucky Warren wager request.
 * This response is used when a wager submission has been successfully processed.
 *
 * @param userPointBalance updated user point balance
 * @param userTicketBalance updated user ticket balance
 * @param drawnSystemNumbers the 10 unique numbers the system drew
 * @param matchedNumbers subset of drawn numbers the user selected
 */
public record ValidLuckyWarrenWagerResponse(
        BigDecimal userPointBalance,
        long userTicketBalance,
        List<Integer> drawnSystemNumbers,
        List<Integer> matchedNumbers,
        String resultMessage
        ) implements LuckyWarrenWagerResponse {
}