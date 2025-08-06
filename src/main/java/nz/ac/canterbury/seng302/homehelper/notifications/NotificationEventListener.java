package nz.ac.canterbury.seng302.homehelper.notifications;

import nz.ac.canterbury.seng302.homehelper.entity.Subscription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotificationEventListener {

    private final SimpMessagingTemplate ws;
    Logger logger = LoggerFactory.getLogger(NotificationEventListener.class);

    public NotificationEventListener(SimpMessagingTemplate ws) {
        this.ws = ws;
    }

    // When someone subscribes  broadcast on their role topic
    @EventListener
    public void onSubscriptionCreated(CreateNotificationEvent ev) {
        Subscription s = ev.getSubscription();
        Long jobId     = s.getJobPosting().getJobPostingId();
        String role    = s.getType(); // e.g. "applicant" or "owner"
        String msg     = "Subscribed to job " + jobId;

        logger.info("Sending to /topic/job/{}/{} : {}", jobId, role, jobId);

        ws.convertAndSend(
                "/topic/job/" + jobId + "/" + role,
                msg
        );
    }

    // When someone unsubscribes → broadcast on their role topic
    @EventListener
    public void onSubscriptionRemoved(RemoveNotificationEvent ev) {
        Subscription s = ev.getSubscription();
        Long jobId     = s.getJobPosting().getJobPostingId();
        String role    = s.getType();
        String msg     = "Unsubscribed from job " + jobId;

        ws.convertAndSend(
                "/topic/job/" + jobId + "/" + role,
                msg
        );
    }

    /**
     * Handles job application events by broadcasting application notifications
     * to the job owner topic after the transaction commits. Transaction means only occurs after methods before
     * it are fully complete from the function it is called from
     * @param event the JobAppliedEvent containing job and applicant information
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onJobApplied(JobAppliedEvent event) {
        Long jobPostingId       = event.getJobPosting().getJobPostingId();
        String applicantFullName = event.getApplicant().getFirstName() + " " + event.getApplicant().getLastName();
        String baseMsg   = applicantFullName + " applied to job " + jobPostingId;

        // Sends application notification to owner
        ws.convertAndSend(
                "/topic/job/" + jobPostingId + "/owner",
                "[Owner] " + baseMsg
        );
    }
}
