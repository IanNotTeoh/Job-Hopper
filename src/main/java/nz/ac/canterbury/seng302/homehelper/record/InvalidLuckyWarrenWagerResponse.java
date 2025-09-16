package nz.ac.canterbury.seng302.homehelper.record;

/**
 * A record returned by /warren-wager post request containing the error message
 *
 * @param errorMessage error message to be displayed
 */
public record InvalidLuckyWarrenWagerResponse(String errorMessage) implements LuckyWarrenWagerResponse {
}
