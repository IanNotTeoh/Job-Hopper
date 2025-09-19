package nz.ac.canterbury.seng302.homehelper.record;

/**
 * Response returned when a click request cannot be processed due to an error.
 * <p>
 * Typical reasons include:
 * <ul>
 *   <li>Invalid tile index</li>
 *   <li>Game already finished (won or lost)</li>
 *   <li>Malformed or unauthorized request</li>
 * </ul>
 *
 * @param errorMessage a human-readable description of the error
 */
public record ErrorClickResponse(String errorMessage)
        implements CarrotCacheClickResponse {
}
