package nz.ac.canterbury.seng302.homehelper.record;

import nz.ac.canterbury.seng302.homehelper.notifications.WebsocketEventType;

/**
 * The structure of the body of the payload of messages sent over Websocket
 *
 * @param eventType the type of event that is sent over the websocket
 * @param message the message to be sent with the event
 */
public record WebsocketEventPayload(
        WebsocketEventType eventType,
        String message,
        Long userId
) {}
