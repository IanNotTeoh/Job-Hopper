package nz.ac.canterbury.seng302.homehelper.notifications;

import nz.ac.canterbury.seng302.homehelper.record.NotificationDTO;

/**
 * Fired whenever a new NotificationDTO is created and needs to be dispatched.
 */
public record NewNotificationEvent(NotificationDTO notification) { }
