package nz.ac.canterbury.seng302.homehelper.record;

/**
 * A sealed interface defining the possible responses for a Dice Den wager request.
 * This interface is implemented by two record classes representing either a valid response
 * (a successful wager) or an invalid response (an error in the wager request).
 * <p>
 * Implementing Classes:
 * - ValidDiceDenWagerResponse: Represents a successful wager response, including updated user balances.
 * - InvalidDiceDenWagerResponse: Represents an error response with details about the error.
 * <p>
 * This interface is primarily used to define the contract for handling and processing the outcomes
 * of Dice Den wager requests.
 */
public sealed interface DiceDenWagerResponse permits ValidDiceDenWagerResponse, InvalidDiceDenWagerResponse {
}
