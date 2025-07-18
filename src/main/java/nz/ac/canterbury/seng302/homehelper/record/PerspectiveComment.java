package nz.ac.canterbury.seng302.homehelper.record;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Record class for the Perspective API profanity Comment JSON object.
 *
 * @param text the text content to analyse
 */
 @JsonIgnoreProperties(ignoreUnknown = true)
public record PerspectiveComment(
        @JsonProperty("text") String text
) {}