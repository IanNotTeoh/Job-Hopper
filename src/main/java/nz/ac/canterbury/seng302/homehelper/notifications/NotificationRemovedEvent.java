package nz.ac.canterbury.seng302.homehelper.notifications;

import nz.ac.canterbury.seng302.homehelper.entity.Subscription;

public class NotificationRemovedEvent {
    private final Subscription subscription;

    public NotificationRemovedEvent(Subscription subscription) {
        this.subscription = subscription;
    }
    public Subscription getSubscription() { return subscription; }
}
