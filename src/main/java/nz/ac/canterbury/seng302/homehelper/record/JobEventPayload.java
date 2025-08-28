package nz.ac.canterbury.seng302.homehelper.record;

import nz.ac.canterbury.seng302.homehelper.websockets.JobNotifType;

/**
 * The structure of the body of the payload of messages sent over Websocket
 */
public record JobEventPayload(
        JobNotifType type,
        Long receiverId,
        Long senderId,
        Long jobPostingId
) {
}
