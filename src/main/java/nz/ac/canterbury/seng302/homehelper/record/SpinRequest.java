package nz.ac.canterbury.seng302.homehelper.record;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SpinRequest(
        Long wagerPoints,
        Long userID
) {
}
