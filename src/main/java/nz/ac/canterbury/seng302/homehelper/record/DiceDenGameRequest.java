package nz.ac.canterbury.seng302.homehelper.record;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/**
 * Represents the structure of a request for a Dice Den game.
 *
 * @param wagerPoints the amount of points the user chooses to wager
 * @param userID      the unique identifier of the user making the request
 * @param winChance   the percentage chance to win, specified as an integer
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DiceDenGameRequest(
        BigDecimal wagerPoints,
        Long userID,
        int winChance
) {
}