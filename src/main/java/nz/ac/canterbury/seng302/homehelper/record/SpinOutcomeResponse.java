package nz.ac.canterbury.seng302.homehelper.record;

/**
 * A record to be returned to the front end via {@link nz.ac.canterbury.seng302.homehelper.controller.GamblingLogicController}
 *
 * @param result       the string result to display on the status bar like "1.1x orr -500 points"
 * @param segmentIndex the index of the wheel to land on
 */
public record SpinOutcomeResponse(
        String result,
        int segmentIndex,
        long userPoints,
        long userTicketBalance
) implements SpinResponse {
}
