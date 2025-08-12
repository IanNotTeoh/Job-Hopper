package nz.ac.canterbury.seng302.homehelper.notifications;

import nz.ac.canterbury.seng302.homehelper.entity.Subscription;

/**
 * Event class for creating notification for a subscription
 */
public class CreateNotificationEvent {
    private final Subscription subscription;

    public CreateNotificationEvent(Subscription subscription) {
        this.subscription = subscription;
    }

    public Subscription getSubscription() { return subscription; }
}