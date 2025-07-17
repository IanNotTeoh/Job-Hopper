package nz.ac.canterbury.seng302.homehelper.service;

import io.github.bucket4j.Bucket;
import nz.ac.canterbury.seng302.homehelper.exceptions.RateLimitExceededException;
import nz.ac.canterbury.seng302.homehelper.record.PerspectiveRequest;
import nz.ac.canterbury.seng302.homehelper.record.PerspectiveResponse;
import nz.ac.canterbury.seng302.homehelper.record.PerspectiveComment;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Map;

/**
 * Service for analysing profanity in text using the Google Perspective API.
 * This class creates and sends requests to the API to obtain a profanity score for a piece of text, which then
 * determines if it has profanity, depending on the profanity threshold
 */
@Service
public class ProfanityService {

    private static final String API_URL = "https://commentanalyzer.googleapis.com/v1alpha1/comments:analyze";
    private static final double PROFANITY_THRESHOlD = 0.4;
    private final Bucket perspectiveRateLimiter;

    private final RestTemplate restTemplate;

    @Value("${PERSPECTIVE_API_KEY}")
    private String apiKey;

    public ProfanityService(RestTemplate restTemplate, @Qualifier("perspectiveBucket") Bucket perspectiveRateLimiter) {
        this.restTemplate = restTemplate;
        this.perspectiveRateLimiter = perspectiveRateLimiter;
    }

    /**
     * Analyses text for profanity and returns a score between 0.0 and 1.0,
     * higher score profanity more likely to be present in text.
     *
     * @param text the text to analyze for profanity
     * @return the profanity score
     */
    public double getProfanityScore(String text) {
        if (!perspectiveRateLimiter.tryConsume(1)) {
            throw new RateLimitExceededException("Perspective API rate limit exceeded");
        }
        String profanityAttribute = "PROFANITY";
        PerspectiveRequest req = new PerspectiveRequest(
                new PerspectiveComment(text),
                List.of("en"),
                Map.of(profanityAttribute, Map.of())
        );

        String url = UriComponentsBuilder
                .fromHttpUrl(API_URL)
                .queryParam("key", apiKey)
                .toUriString();

        // Handle exception for if API detects rate limit exceeded
        try {
            ResponseEntity<PerspectiveResponse> respEntity =
                    restTemplate.postForEntity(url, req, PerspectiveResponse.class);
            PerspectiveResponse body = respEntity.getBody();

            if (body == null || body.attributeScores() == null || !body.attributeScores().containsKey(profanityAttribute)) {
                return 0.0;
            }
            return body
                    .attributeScores()
                    .get(profanityAttribute)
                    .summaryScore()
                    .value();
        } catch (HttpClientErrorException e) { 
            if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                throw new RateLimitExceededException("Perspective API rate limit exceeded");
            }
            return 0.0;
        }
    }

    /**
     * Checks if profanity score of text exceeds threshold.
     *
     * @return True if threshold exceeded
     */
    public boolean containsProfanity(String text) {
        return getProfanityScore(text) > PROFANITY_THRESHOlD;
    }
}
