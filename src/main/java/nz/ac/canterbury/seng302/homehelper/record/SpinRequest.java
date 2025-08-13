package nz.ac.canterbury.seng302.homehelper.record;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * The structure of the body of the spin /POST request
 *
 * @param wagerPoints the amount of points wagered by the user
 * @param userID      the user spinning
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SpinRequest(
        Long wagerPoints,
        Long userID
) {
}
