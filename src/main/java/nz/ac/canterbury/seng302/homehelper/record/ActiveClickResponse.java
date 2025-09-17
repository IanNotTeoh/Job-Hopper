package nz.ac.canterbury.seng302.homehelper.record;

import nz.ac.canterbury.seng302.homehelper.enums.CarrotGameStatus;

public record ActiveClickResponse(
        String status, int tileIndexClicked,
        int tileOutcome) implements CarrotCacheClickResponse {
}
