package nz.ac.canterbury.seng302.homehelper.record;

import java.math.BigDecimal;

/**
 * A record to be returned to the front end via {@link nz.ac.canterbury.seng302.homehelper.controller.GamblingLogicController}
 *
 * @param result            the string result to display on the status bar like "1.1x orr -500 points"
 * @param segmentIndex      the index of the wheel to land on
 * @param userPoints        the new balance of the user points
 * @param userTicketBalance the new updated ticket balance for the user
 */
public record SpinOutcomeResponse(
        String result,
        int segmentIndex,
        BigDecimal userPoints,
        long userTicketBalance,
        BigDecimal rawWinnings,
        BigDecimal appliedWinnings
) implements SpinResponse {
}
