package nz.ac.canterbury.seng302.homehelper.record;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/**
 * The structure of the body of the dice-wager /POST request
 *
 * @param wagerPoints the amount of points wagered by the user
 * @param userID      the user spinning
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DiceDenWagerRequest(
        BigDecimal wagerPoints,
        Long userID,
        int winChance
) {
}
