package nz.ac.canterbury.seng302.homehelper.record;

/**
 * A record returned by /carrot-wager post request containing the error message
 *
 * @param errorMessage error message to be displayed
 */
public record InvalidCarrotWagerResponse(String errorMessage) implements CarrotCacheWagerResponse {
}
