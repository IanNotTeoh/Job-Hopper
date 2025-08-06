package nz.ac.canterbury.seng302.homehelper.notifications;

import nz.ac.canterbury.seng302.homehelper.entity.Subscription;
import nz.ac.canterbury.seng302.homehelper.record.NotificationDTO;

/**
 * Fired whenever a new NotificationDTO is created and needs to be dispatched.
 */
public class NewNotificationEvent {
    private final Subscription subscription;

    public NewNotificationEvent(Subscription subscription) {
        this.subscription = subscription;
    }
    public Subscription getSubscription() { return subscription; }
}