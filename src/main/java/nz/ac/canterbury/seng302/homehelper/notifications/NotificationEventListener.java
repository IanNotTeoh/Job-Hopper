package nz.ac.canterbury.seng302.homehelper.notifications;

import nz.ac.canterbury.seng302.homehelper.entity.Subscription;
import nz.ac.canterbury.seng302.homehelper.service.JobApplicationService;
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
    public void onSubscriptionCreated(NewNotificationEvent ev) {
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
    public void onSubscriptionRemoved(NotificationRemovedEvent ev) {
        Subscription s = ev.getSubscription();
        Long jobId     = s.getJobPosting().getJobPostingId();
        String role    = s.getType();
        String msg     = "Unsubscribed from job " + jobId;

        ws.convertAndSend(
                "/topic/job/" + jobId + "/" + role,
                msg
        );
    }

    // When a new application happens → broadcast to both roles
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onJobApplied(JobAppliedEvent ev) {


        Long jobId       = ev.getJob().getJobPostingId();
        String applicant = ev.getApplicant().getFirstName();
        String baseMsg   = applicant + " applied to job " + jobId;
        logger.info("Sending to /topic/job/{}/{} : {}", jobId, applicant, baseMsg);

        // 1) OWNERs listening on /topic/job/{jobId}/owner
        ws.convertAndSend(
                "/topic/job/" + jobId + "/owner",
                "[Owner] " + baseMsg
        );

//        // 2) APPLICANTs (other applicants) listening on /topic/job/{jobId}/applicant
//        ws.convertAndSend(
//                "/topic/job/" + jobId + "/applicant",
//                "[Applicant] " + baseMsg
//        );
    }
}
