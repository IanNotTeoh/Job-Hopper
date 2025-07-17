package nz.ac.canterbury.seng302.homehelper.record;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/**
 * Record class for the Perspective API profanity Response JSON object.
 * Generated with the help of our glorious king, Chatgpt
 *
 * @param attributeScores A map where the keys are attributes e.g "PROFANITY" and score
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PerspectiveResponse(
        @JsonProperty("attributeScores")
        Map<String, PerspectiveResponse.AttributeScore> attributeScores
) {
    /**
     * Represents the score details for a single attribute.
     *
     * @param summaryScore The summary score representing the overall strength of the attribute.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AttributeScore(
            @JsonProperty("summaryScore") SummaryScore summaryScore
    ) {}

    /**
     * Represents the final numeric score for an attribute.
     * Higher values indicate a stronger likelihood that the attribute is present.
     * Since we are just using profanity attribute, same as single attribute score
     *
     * @param value the numeric value of the attribute score, ranging from 0 to 1.
     * @return the likelihood score of the attribute.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SummaryScore(
            double value
    ) {}
}