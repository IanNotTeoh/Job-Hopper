package nz.ac.canterbury.seng302.homehelper.notifications;

import nz.ac.canterbury.seng302.homehelper.entity.Subscription;
import nz.ac.canterbury.seng302.homehelper.record.WebsocketEventPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import static nz.ac.canterbury.seng302.homehelper.utility.WebsocketTopics.JOB_TOPIC;

/**
 * Event Listener Class listens for notification-related events and broadcasts messages
 * over WebSocket topics depending on the specified event.
 * Messages are sent in WebSocketEventPayloads to allow for the front end to
 * determine which kind of notification is being received
 */
@Component
public class NotificationEventListener {
    private final SimpMessagingTemplate messagingTemplate;
    Logger logger = LoggerFactory.getLogger(NotificationEventListener.class);

    public NotificationEventListener(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Handles broadcasting of notification of subscription addition when user is added to the
     * notification system.
     *
     * @param event the RemovedNotification Event containing the Subscription to remove
     */
    @EventListener
    public void onSubscriptionCreated(CreateNotificationEvent event) {
        Subscription subscription = event.getSubscription();
        Long jobPostingId = subscription.getJobPosting().getJobPostingId();
        String role = subscription.getType();
        String msg = "Subscribed to job " + jobPostingId;
        WebsocketEventPayload eventPayload = new WebsocketEventPayload(
                WebsocketEventType.NOTIFICATION_ADDED, msg,subscription.getUserProfile().getUid());

        logger.info("Sending created subscription to /topic/job/{}/{}", jobPostingId, role);

        messagingTemplate.convertAndSend(JOB_TOPIC + jobPostingId + "/" + role, eventPayload);
    }

    /**
     * Handles broadcasting of notification of subscription removal when user is removed from
     * notification system.
     *
     * @param event the RemovedNotification Event containing the Subscription to remove
     */
    @EventListener
    public void onSubscriptionRemoved(RemoveNotificationEvent event) {
        Subscription subscription = event.getSubscription();
        Long jobId = subscription.getJobPosting().getJobPostingId();
        String type = subscription.getType();
        String msg = "Unsubscribed from job " + jobId;
        WebsocketEventPayload eventPayload = new WebsocketEventPayload(
                WebsocketEventType.SUBSCRIPTION_REMOVED, msg, subscription.getUserProfile().getUid());

        logger.info("Unsubscribing {} from channel /topic/job/{}/{} : {}", type, jobId, type, msg);

        messagingTemplate.convertAndSend(JOB_TOPIC + jobId + "/" + type, eventPayload);
    }

    /**
     * Handles job application events by broadcasting application notifications
     * to the job owner topic after the transaction commits. Transaction means only occurs after methods before
     * it are fully complete from the function it is called from
     *
     * @param event the JobAppliedEvent containing job and applicant information
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onJobApplied(JobApplicationEvent event) {
        Long jobPostingId = event.getJobPosting().getJobPostingId();
        String applicantFullName = event.getApplicant().getFirstName() + " " + event.getApplicant().getLastName();
        String baseMsg = applicantFullName + " applied to job " + jobPostingId;
        WebsocketEventPayload eventPayload = new WebsocketEventPayload(
                WebsocketEventType.NOTIFICATION_ADDED, baseMsg, event.getApplicant().getUid());

        logger.info("Sending application notif to owner /topic/job/{}/'owner : {}", jobPostingId, baseMsg);

        messagingTemplate.convertAndSend(JOB_TOPIC + jobPostingId + "/owner", "[Owner] " + eventPayload);
    }
}
