package nz.ac.canterbury.seng302.homehelper.record;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/**
 * Request structure for validating a cash-out operation in the Carrot Wager system.
 * <p>
 * This record represents the input data needed to perform a validation of the user's cash-out request
 * initiated in a specific game. It includes the identifier of the game and the user making the request.
 * <p>
 * Annotations such as {@code @JsonIgnoreProperties(ignoreUnknown = true)} ensure that any unexpected
 * JSON fields are ignored during deserialization.
 *
 * @param gameId Unique identifier of the game for which the cash-out is being validated.
 * @param userId Unique identifier of the user requesting the cash-out.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ValidCarrotWagerCashoutRequest(String gameId, BigDecimal userId) {
}
