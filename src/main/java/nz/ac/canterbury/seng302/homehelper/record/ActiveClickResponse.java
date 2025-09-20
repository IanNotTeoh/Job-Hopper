package nz.ac.canterbury.seng302.homehelper.record;

import nz.ac.canterbury.seng302.homehelper.enums.CarrotGameStatus;

import java.math.BigDecimal;

/**
 * Response returned when a game click is processed and the game is still active.
 * <p>
 * Contains:
 * <ul>
 *   <li>{@code status} – the current {@link CarrotGameStatus} of the game (e.g., ACTIVE).</li>
 *   <li>{@code tileIndexClicked} – the index of the tile that the user clicked.</li>
 *   <li>{@code isBomb} – the result of the click: True if its a bomb, False otherwise
 *   <li>{@code currentWinnings} – the current winnings so far
 *   </li>
 * </ul>
 * Used as a concrete implementation of {@link CarrotCacheClickResponse}.
 */
public record ActiveClickResponse(
        CarrotGameStatus status, int tileIndexClicked,
        Boolean isBomb, BigDecimal currentWinnings) implements CarrotCacheClickResponse {
}
