package nz.ac.canterbury.seng302.homehelper.record;

import java.math.BigDecimal;

/**
 * A record returned by /warren-wager post request containing the newly created game session id upon a successful wager
 * submission, as well as the new ticket and point balance for the user
 *
 * @param gameId            the id of the newly created carrot cache game session
 * @param userPointBalance  the new balance of the user points
 * @param userTicketBalance the new updated ticket balance for the user
 */
public record ValidLuckyWarrenWagerResponse(long gameId, BigDecimal userPointBalance,
                                            long userTicketBalance) implements LuckyWarrenWagerResponse {
}
