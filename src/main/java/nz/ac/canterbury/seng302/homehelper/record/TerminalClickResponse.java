package nz.ac.canterbury.seng302.homehelper.record;

import java.util.List;

public record TerminalClickResponse(String status,
                                    List<Integer> reveledTiles) implements CarrotCacheClickResponse {
}
