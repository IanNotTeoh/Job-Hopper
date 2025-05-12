package nz.ac.canterbury.seng302.homehelper.configuration;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class RateLimiterConfig {

    /**
     * Creates a rate limiter bucket for Geoapify API usage.
     * Allows up to 3000 requests per day in the form of 2 request per minute
     *
     * @return a rate-limiting {@link Bucket} with a daily limit.
     */
    @Bean
    public Bucket geoapifyRateLimiter() {
        Bandwidth limit = Bandwidth.classic(500, Refill.greedy(2, Duration.ofMinutes(1L)));
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
}