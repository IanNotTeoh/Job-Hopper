package nz.ac.canterbury.seng302.homehelper.notifications;

import nz.ac.canterbury.seng302.homehelper.entity.Subscription;

/**
 * Event Class to remove a subscription from the notification system.
 */
public class RemoveNotificationEvent {
    private final Subscription subscription;

    public RemoveNotificationEvent(Subscription subscription) {
        this.subscription = subscription;
    }

    public Subscription getSubscription() { return subscription; }
}
