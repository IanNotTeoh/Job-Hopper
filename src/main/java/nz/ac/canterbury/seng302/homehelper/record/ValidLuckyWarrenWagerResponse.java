package nz.ac.canterbury.seng302.homehelper.record;

import java.math.BigDecimal;

/**
 * Represents a valid response for a Lucky Warren wager request.
 * This response is used when a wager submission has been successfully processed.
 *
 * @param userPointBalance The user's updated point balance after the wager.
 * @param userTicketBalance The user's updated ticket balance after the wager.
 */
public record ValidLuckyWarrenWagerResponse(BigDecimal userPointBalance,
                                            long userTicketBalance) implements LuckyWarrenWagerResponse {
}
