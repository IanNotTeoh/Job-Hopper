package nz.ac.canterbury.seng302.homehelper.record;

import java.util.List;

/**
 * Response returned when the game ends (WON or LOST).
 *
 * @param status        final game status
 * @param revealedTiles full board state with all tiles revealed
 */
public record TerminalClickResponse(String status,
                                    List<Integer> revealedTiles) implements CarrotCacheClickResponse {
}
