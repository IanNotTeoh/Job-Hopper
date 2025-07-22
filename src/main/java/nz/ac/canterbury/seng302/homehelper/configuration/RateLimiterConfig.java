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
     * Allows up to 3000 requests per day
     *
     * @return a rate-limiting {@link Bucket} with a daily limit.
     */
    @Bean("geoapifyBucket")
    public Bucket geoapifyRateLimiter() {
        Bandwidth limit = Bandwidth.classic(3000, Refill.greedy(3000, Duration.ofDays(1L)));
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    /**
     * Creates a rate limiter bucket for Perspectvie API usage.
     * Allows 1 request per second
     *
     * @return a rate-limiting {@link Bucket} with a daily limit.
     */
    @Bean("perspectiveBucket")
    public Bucket perspectiveRateLimiter() {
        Bandwidth limit = Bandwidth.classic(1, Refill.greedy(1, Duration.ofSeconds(1L)));
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
}