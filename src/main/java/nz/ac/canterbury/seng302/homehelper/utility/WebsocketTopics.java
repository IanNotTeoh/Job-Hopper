package nz.ac.canterbury.seng302.homehelper.utility;

/**
 * This is a utility class used to store all the topic urls used across the app
 */
public final class WebsocketTopics {
    public static final String JACKPOT_DISPLAY_TOPIC = "/topic/jackpot";
    public static final String JOB_TOPIC = "/topic/job/";

    private WebsocketTopics() {
        // Empty private constructor for utility classes
    }
}
