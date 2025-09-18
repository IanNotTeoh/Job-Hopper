package nz.ac.canterbury.seng302.homehelper.record;

/**
 * A sealed interface defining the possible responses for a Lucky Warren wager request.
 * This interface is implemented by two record classes representing either a valid response
 * (a successful wager) or an invalid response (an error in the wager request).
 *
 * Implementing Classes:
 * - ValidLuckyWarrenWagerResponse: Represents a successful wager response, including updated user balances.
 * - InvalidLuckyWarrenWagerResponse: Represents an error response with details about the error.
 *
 * This interface is primarily used to define the contract for handling and processing the outcomes
 * of Lucky Warren wager requests.
 */
public sealed interface LuckyWarrenWagerResponse permits ValidLuckyWarrenWagerResponse, InvalidLuckyWarrenWagerResponse {
}
