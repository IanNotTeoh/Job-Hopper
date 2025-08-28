package nz.ac.canterbury.seng302.homehelper.websockets;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.Notification;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.record.JobEventPayload;
import nz.ac.canterbury.seng302.homehelper.record.JobNotification;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.NotificationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import static nz.ac.canterbury.seng302.homehelper.utility.WebsocketTopics.USER_NOTIFICATIONS;

@Component
public class JobNotificationsEventListener {
    private final String ACCEPTED_MESSAGE = "Your application for %s has been accepted!";
    private final String REJECTED_MESSAGE = "Your application for %s has been rejected!";
    private final String COMPLETED_MESSAGE = "Your point balance has been updated and a ticket added to your account";

    private final String COMPLETED_TITLE = "The job %s has been completed!";
    private final String ACCEPTED_TITLE = "%s has accepted your job application";
    private final String REJECTED_TITLE = "%s has rejected your job application";
    private final String APPLIED_TITLE = "%s has applied to your job!";


    private final SimpMessagingTemplate simpMessagingTemplate;
    private final JobPostingService jobPostingService;
    private final NotificationService notificationService;
    private final UserService userService;
    private final JobService jobService;
    Logger logger = LoggerFactory.getLogger(JobNotificationsEventListener.class);

    public JobNotificationsEventListener(SimpMessagingTemplate simpMessagingTemplate,
                                         JobPostingService jobPostingService,
                                         NotificationService notificationService,
                                         UserService userService, JobService jobService) {
        this.notificationService = notificationService;
        this.simpMessagingTemplate = simpMessagingTemplate;
        this.jobPostingService = jobPostingService;
        this.userService = userService;
        this.jobService = jobService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onJobNotificationReceived(JobEventPayload jobEventPayload) {
        JobPosting jobPosting = jobPostingService.getJobPostingById(jobEventPayload.jobPostingId()).orElse(null);
        if (jobPosting == null) {
            logger.error("JobEventPayload received for non-existent JobPosting: {}", jobEventPayload.jobPostingId());
            return;
        }
        Job job = jobPosting.getAssociatedJob();
        UserProfile recipient = userService.getUserById(jobEventPayload.receiverId()).orElse(null);
        UserProfile sender = userService.getUserById(jobEventPayload.senderId()).orElse(null);

        if (recipient == null) {
            logger.error("JobEventPayload received for non-existent UserProfile: {}", jobEventPayload.receiverId());
            return;
        }
        if (sender == null) {
            logger.error("JobEventPayload received for non-existent UserProfile: {}", jobEventPayload.senderId());
            return;
        }
        switch (jobEventPayload.type()) {
            case ACCEPTED:
                JobNotification payload = createAndSaveAcceptedNotif(jobEventPayload, jobPosting, recipient, sender, job);
                simpMessagingTemplate.convertAndSend(USER_NOTIFICATIONS, payload);
                break;
            case COMPLETED:
                simpMessagingTemplate.convertAndSend(USER_NOTIFICATIONS, jobEventPayload);
                break;
            case REJECTED:
                break;
            case APPLIED:
                break;
            default:
                throw new IllegalArgumentException("Unknown JobNotifType: " + jobEventPayload.type());
        }
    }

    private JobNotification createAndSaveAcceptedNotif(JobEventPayload jobEventPayload, JobPosting jobPosting, UserProfile recipient, UserProfile sender, Job job) {
        String title = String.format(ACCEPTED_TITLE, jobEventPayload.senderId());
        String message = String.format(ACCEPTED_MESSAGE, jobEventPayload.jobPostingId());
        Notification notification = notificationService.createNotificationObject(jobPosting, recipient, sender, message);
        return new JobNotification(title, message, job.getName(), notification.getDate(), jobService.getJobImagePaths(job.getJobId()).get(0));
    }

    private JobNotification createAndSaveRejectedNotif(JobEventPayload jobEventPayload, JobPosting jobPosting, UserProfile recipient, UserProfile sender, Job job) {
        String title = String.format(REJECTED_TITLE, jobEventPayload.senderId());
        String message = String.format(REJECTED_MESSAGE, jobEventPayload.jobPostingId());
        Notification notification = notificationService.createNotificationObject(jobPosting, recipient, sender, message);
        return new JobNotification(title, message, job.getName(), notification.getDate(), jobService.getJobImagePaths(job.getJobId()).get(0));
    }

    private JobNotification createAndSaveCompletedNotif(JobEventPayload jobEventPayload, JobPosting jobPosting, UserProfile recipient, UserProfile sender, Job job) {
        String title = String.format(COMPLETED_TITLE, job.getName());
        Notification notification = notificationService.createNotificationObject(jobPosting, recipient, sender, COMPLETED_MESSAGE);
        return new JobNotification(title, COMPLETED_MESSAGE, job.getName(), notification.getDate(), jobService.getJobImagePaths(job.getJobId()).get(0));
    }


}
