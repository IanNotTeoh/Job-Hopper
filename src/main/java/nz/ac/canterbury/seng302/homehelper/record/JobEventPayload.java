package nz.ac.canterbury.seng302.homehelper.record;

import nz.ac.canterbury.seng302.homehelper.websockets.JobNotifType;

import java.util.Optional;

/**
 * The structure of the body of the payload of messages sent over Websocket
 *
 * @param type               a {@link JobNotifType}
 * @param receiverId         the user id of the receiver
 * @param senderId           the user id of the sender
 * @param jobPostingId       the job posting id of the notification
 * @param applicationMessage an Optional String application message only present when the type is of JobNotifType.APPLIED
 */
public record JobEventPayload(
        JobNotifType type,
        Long receiverId,
        Long senderId,
        Long jobPostingId,
        Optional<String> applicationMessage
) {
    public JobEventPayload(JobNotifType type, Long receiverId, Long senderId, Long jobPostingId) {
        this(type, receiverId, senderId, jobPostingId, Optional.empty());
    }

    public JobEventPayload(JobNotifType type, Long receiverId, Long senderId, Long jobPostingId, String applicationMessage) {
        this(type, receiverId, senderId, jobPostingId, determineApplicationMessage(applicationMessage));
    }

    /**
     * Returns an optional empty if the applicationMessage is null or ""
     *
     * @param applicationMessage the message of the application
     * @return {@link Optional<String>}
     */
    private static Optional<String> determineApplicationMessage(String applicationMessage) {
        Optional<String> message = Optional.empty();
        if (applicationMessage != null && !applicationMessage.isBlank()) {
            message = Optional.of(applicationMessage);
        }
        return message;
    }
}
