package nz.ac.canterbury.seng302.homehelper.record;

import java.math.BigDecimal;
import java.util.List;

/**
 * Represents a valid response for a Lucky Warren wager request.
 * This response is used when a wager submission has been successfully processed.
 *
 * @param userPointBalance The user's updated point balance after the wager.
 * @param userTicketBalance The user's updated ticket balance after the wager.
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
