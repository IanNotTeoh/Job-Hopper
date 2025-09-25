package nz.ac.canterbury.seng302.homehelper.record;

/**
 * Response type for the {@code POST /carrot-wager/{gameId}/click} endpoint.
 * <p>
 * Implementations represent one of:
 * <ul>
 *   <li><b>Active</b> – the game is still in progress; includes status, the clicked tile index, and the tile result.</li>
 *   <li><b>Terminal</b> – the game has finished (either WON or LOST); includes final status and all revealed tiles.</li>
 *   <li><b>Error</b> – the request was invalid (e.g., bad state, invalid tile index, or authorization issues).</li>
 * </ul>
 * This sealed interface ensures callers handle all possible response shapes explicitly.
 */
public sealed interface CarrotCacheClickResponse permits ActiveClickResponse ,
        TerminalClickResponse,ErrorClickResponse {
}
