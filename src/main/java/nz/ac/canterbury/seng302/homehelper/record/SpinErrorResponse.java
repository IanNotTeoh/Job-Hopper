package nz.ac.canterbury.seng302.homehelper.record;

/**
 * A record returned by /spin post request containing the error message
 *
 * @param errorMessage error message to be displayed
 */
public record SpinErrorResponse(String errorMessage) implements SpinResponse {
}
