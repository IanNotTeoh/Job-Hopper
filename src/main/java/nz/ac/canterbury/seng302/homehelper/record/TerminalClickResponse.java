package nz.ac.canterbury.seng302.homehelper.record;

import nz.ac.canterbury.seng302.homehelper.enums.CarrotGameStatus;

import java.math.BigDecimal;
import java.util.List;

/**
 * Response returned when the game ends (WON or LOST).
 *
 * @param status        final game status {@link CarrotGameStatus}
 * @param revealedTiles full board state with all tiles revealed in the form of a list of integers. The values at each
 *                      index corresponds to the tile at that index. null = unrevealed,
 *                      1 = bomb, 0 = carrot.
 * @param userPointBalance the user's new point balance to display
 */
public record TerminalClickResponse(CarrotGameStatus status,
                                    List<Integer> revealedTiles,
                                    BigDecimal userPointBalance,
                                    String resultMessage) implements CarrotCacheClickResponse {
}
