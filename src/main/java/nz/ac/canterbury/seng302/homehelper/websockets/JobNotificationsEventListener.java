package nz.ac.canterbury.seng302.homehelper.websockets;

import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.Notification;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.record.JobEventPayload;
import nz.ac.canterbury.seng302.homehelper.record.JobNotification;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.NotificationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import static nz.ac.canterbury.seng302.homehelper.utility.WebsocketTopics.USER_NOTIFICATIONS;

@Component
public class JobNotificationsEventListener {
    private final String ACCEPTED_MESSAGE = "Your application for %s has been accepted!";
    private final String REJECTED_MESSAGE = "Your application for %s has been rejected!";
    private final String COMPLETED_MESSAGE = "Your point balance has been updated and a ticket is added to your account";
    private final String APPLIED_DEFAULT_MESSAGE = "Your job %s has a new application!";

    private final String COMPLETED_TITLE = "The job %s has been completed!";
    private final String ACCEPTED_TITLE = "%s has accepted your job application";
    private final String REJECTED_TITLE = "%s has rejected your job application";
    private final String APPLIED_TITLE = "%s has applied to your job!";


    private final SimpMessagingTemplate simpMessagingTemplate;
    private final JobPostingService jobPostingService;
    private final NotificationService notificationService;
    private final UserService userService;
    Logger logger = LoggerFactory.getLogger(JobNotificationsEventListener.class);

    public JobNotificationsEventListener(SimpMessagingTemplate simpMessagingTemplate,
                                         JobPostingService jobPostingService,
                                         NotificationService notificationService,
                                         UserService userService) {
        this.notificationService = notificationService;
        this.simpMessagingTemplate = simpMessagingTemplate;
        this.jobPostingService = jobPostingService;
        this.userService = userService;
    }

    /**
     * Listens for a {@link JobEventPayload} fired by the notification service.
     * Based on its type, it will format the appropriate title and message and sends a {@link JobNotification}
     * to the user's notification websocket topic
     *
     * @param jobEventPayload a {@link JobEventPayload} received
     */
    @EventListener
    public void onJobNotificationReceived(JobEventPayload jobEventPayload) {
        JobPosting jobPosting = jobPostingService.getJobPostingById(jobEventPayload.jobPostingId()).orElse(null);
        UserProfile recipient = userService.getUserById(jobEventPayload.receiverId()).orElse(null);
        UserProfile sender = userService.getUserById(jobEventPayload.senderId()).orElse(null);
        if (jobPosting == null) {
            logger.error("JobEventPayload received for non-existent JobPosting: {}", jobEventPayload.jobPostingId());
            return;
        }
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
                JobNotification payload = getAppliedRejectNotification(jobEventPayload.type(), jobPosting, recipient, sender, ACCEPTED_TITLE, ACCEPTED_MESSAGE);
                simpMessagingTemplate.convertAndSend(USER_NOTIFICATIONS + recipient.getUid(), payload);
                break;
            case COMPLETED:
                JobNotification completedPayload = getJobCompletedNotification(jobEventPayload.type(), jobPosting, recipient, sender);
                simpMessagingTemplate.convertAndSend(USER_NOTIFICATIONS + recipient.getUid(), completedPayload);
                break;
            case REJECTED:
                JobNotification rejectedPayload = getAppliedRejectNotification(jobEventPayload.type(), jobPosting, recipient, sender, REJECTED_TITLE, REJECTED_MESSAGE);
                simpMessagingTemplate.convertAndSend(USER_NOTIFICATIONS + recipient.getUid(), rejectedPayload);
                break;
            case APPLIED:
                JobNotification appliedPayload = getAppliedNotification(jobEventPayload, jobPosting, recipient, sender);
                simpMessagingTemplate.convertAndSend(USER_NOTIFICATIONS + recipient.getUid(), appliedPayload);
                break;
            default:
                throw new IllegalArgumentException("Unknown JobNotifType: " + jobEventPayload.type());
        }
    }

    /**
     * Helper method to format the title and message for a reject/accept applicant notification from the job owner to
     * the applicant.
     * <p>
     * Creates the notification and sends the newly created notification id via the user notification websocket topic
     *
     * @param type          {@link JobNotifType}
     * @param jobPosting    the notification's job posting
     * @param recipient     the receiver of the notification
     * @param sender        the sender of the notification
     * @param titleFormat   the title format to use
     * @param messageFormat the message format to use
     * @return a {@link JobNotification} to send to the websocket
     */
    private JobNotification getAppliedRejectNotification(JobNotifType type, JobPosting jobPosting, UserProfile recipient, UserProfile sender, String titleFormat, String messageFormat) {
        String title = String.format(titleFormat, sender.getFirstName() + " " + sender.getLastName());
        String message = String.format(messageFormat, jobPosting.getAssociatedJob().getName());
        Notification notification = notificationService.createNotificationObject(jobPosting, recipient, sender, message, title, type);
        return new JobNotification(notification.getNotificationId(), recipient.getUid());
    }


    /**
     * Helper method to format the title and message for a completed job notification from the job owner to the workers.
     * Creates the notification and sends the newly created notification id via the user notification websocket topic
     *
     * @param jobEventPayload {@link JobEventPayload} containing the application message
     * @param jobPosting      the notification's job posting
     * @param recipient       the receiver of the notification
     * @param sender          the sender of the notification
     * @return a {@link JobNotification} to send to the websocket
     */
    private JobNotification getAppliedNotification(JobEventPayload jobEventPayload, JobPosting jobPosting, UserProfile recipient, UserProfile sender) {
        String title = String.format(APPLIED_TITLE, sender.getFirstName() + " " + sender.getLastName());
        String message = jobEventPayload.applicationMessage().orElse(String.format(APPLIED_DEFAULT_MESSAGE, jobPosting.getAssociatedJob().getName()));
        Notification notification = notificationService.createNotificationObject(jobPosting, recipient, sender, message, title, jobEventPayload.type());
        return new JobNotification(notification.getNotificationId(), recipient.getUid());
    }

    /**
     * Helper method to format the title and message for a completed job notification from the job owner to the workers.
     * Creates the notification and sends the newly created notification id via the user notification websocket topic
     *
     * @param type       {@link JobNotifType}
     * @param jobPosting the notification's job posting
     * @param recipient  the receiver of the notification
     * @param sender     the sender of the notification
     * @return a {@link JobNotification} to send to the websocket
     */
    private JobNotification getJobCompletedNotification(JobNotifType type, JobPosting jobPosting, UserProfile recipient, UserProfile sender) {
        String title = String.format(COMPLETED_TITLE, jobPosting.getAssociatedJob().getName());
        Notification notification = notificationService.createNotificationObject(jobPosting, recipient, sender, COMPLETED_MESSAGE, title, type);
        return new JobNotification(notification.getNotificationId(), recipient.getUid());
    }
}
