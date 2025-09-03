package nz.ac.canterbury.seng302.homehelper.record;

/**
 * Record class for Job notifications
 * <p>
 * It only contains the notificationId as the way job notifications
 * is handled on the front end is that it makes a /GET request using the
 * notification id.
 *
 * @param notificationId the id of the notification
 * @param recipientId    the id of the intended receiver
 */
public record JobNotification(long notificationId, long recipientId) {
}
