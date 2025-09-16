package nz.ac.canterbury.seng302.homehelper.record;

/**
 * A sealed interface so that the /warren-wager post request controller method can return either a game id upon a valid
 * wager submission, or an error response on an invalid request.
 */
public sealed interface LuckyWarrenWagerResponse permits ValidLuckyWarrenWagerResponse, InvalidLuckyWarrenWagerResponse {
}
