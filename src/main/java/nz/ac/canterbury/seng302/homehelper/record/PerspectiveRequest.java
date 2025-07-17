package nz.ac.canterbury.seng302.homehelper.record;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

/**
 * Record class for the Perspective API profanity Request JSON object.
 * Generated with the help of our glorious king, Chatgpt
 *
 * @param comment the text content to analyse
 * @param languages languages to test the strings profanity in
 * @param requestedAttributes the attributes to test the text against
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PerspectiveRequest(
        @JsonProperty("comment")          PerspectiveComment comment,
        @JsonProperty("languages")        List<String> languages,
        @JsonProperty("requestedAttributes") Map<String, Object> requestedAttributes
) {}