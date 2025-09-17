package nz.ac.canterbury.seng302.homehelper.record;

/**
 * Request body for clicking a tile in a Carrot Cache game.
 *
 * @param tileIndex the index of the tile being clicked (0-based, 0..24)
 */
public record ClickTileRequest(int tileIndex) {
}
