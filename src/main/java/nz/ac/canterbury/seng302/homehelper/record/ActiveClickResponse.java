package nz.ac.canterbury.seng302.homehelper.record;

/**
 * Response returned when a game click is processed and the game is still active.
 * <p>
 * Contains:
 * <ul>
 *   <li>{@code status} – the current status of the game (e.g., ACTIVE).</li>
 *   <li>{@code tileIndexClicked} – the index of the tile that the user clicked.</li>
 *   <li>{@code tileOutcome} – the result of the click:
 *       <ul>
 *         <li>0 = carrot</li>
 *         <li>1 = bomb</li>
 *       </ul>
 *   </li>
 * </ul>
 * Used as a concrete implementation of {@link CarrotCacheClickResponse}.
 */
public record ActiveClickResponse(
        String status, int tileIndexClicked,
        int tileOutcome) implements CarrotCacheClickResponse {
}
