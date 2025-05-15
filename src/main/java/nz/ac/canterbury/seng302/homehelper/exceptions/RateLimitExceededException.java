package nz.ac.canterbury.seng302.homehelper.exceptions;

/**
 * This exception will be thrown by all classes that calls third party APIs
 */
public class RateLimitExceededException extends RuntimeException {
    public RateLimitExceededException(String message) {
        super(message);
    }
}