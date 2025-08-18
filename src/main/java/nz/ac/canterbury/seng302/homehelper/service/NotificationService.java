package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.Notification;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.NotificationsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {
    private final NotificationsRepository notificationsRepository;
    private final String APPLIED_TITLE = " has applied to your job.";
    private final String ACCEPTED_TITLE = " has approved your job application.";
    private final String REJECTED_TITLE = " has rejected your job application.";
    private final String JOB_COMPLETED_TITLE = " has marked their job as completed.";
    private final String DEFAULT_TITLE = " has sent you a notification.";

    @Autowired
    public NotificationService(NotificationsRepository notificationsRepository) {
        this.notificationsRepository = notificationsRepository;
    }

    /**
     * Creates a new notification object with the specified attributes.
     *
     * @param jobPosting the job posting associated with the notification; can be null if not applicable
     * @param recipient  the user profile to whom the notification will be sent
     * @param sender     the user profile who sends the notification
     * @param message    the content of the notification message
     * @param type       the type of the notification, representing its category or purpose
     * @return a new instance of the Notification entity containing the provided attributes
     */
    public Notification createNotificationObject(JobPosting jobPosting, UserProfile recipient, UserProfile sender, String message, Notification.NotificationType type) {
        return new Notification(message, java.time.LocalDateTime.now(), jobPosting, recipient, sender, type);
    }

    /**
     * Generates the title of a notification based on its type and sender information.
     *
     * @param notification the notification instance containing details such as the sender and type
     * @return a string representing the notification title, contextualized based on the sender and notification type
     */
    public String getNotificationTitle(Notification notification) {
        String senderName = (notification.getSender() != null)
                ? (notification.getSender().getFirstName())
                : "Someone";

        if (notification.getType() == null) {
            return senderName + DEFAULT_TITLE;
        }
        return switch (notification.getType()) {
            case APPLIED -> senderName + APPLIED_TITLE;
            case ACCEPTED -> senderName + ACCEPTED_TITLE;
            case REJECTED -> senderName + REJECTED_TITLE;
            case JOB_COMPLETE -> senderName + JOB_COMPLETED_TITLE;
        };
    }

    /**
     * Saves the given notification entity to the notification's repository.
     *
     * @param notification the notification entity to be saved
     * @return the saved notification entity
     */
    public Notification saveNotification(Notification notification) {
        return notificationsRepository.save(notification);
    }

    /**
     * Retrieves all notifications associated with the specified user ID.
     *
     * @param userId the unique identifier of the user whose notifications are to be retrieved
     * @return a list of notifications corresponding to the specified user ID
     */
    public List<Notification> getAllNotificationsByUserId(Long userId) {
        return notificationsRepository.findAllByUserId(userId);
    }

    /**
     * Retrieves a notification by its unique identifier.
     *
     * @param notificationId the unique ID of the notification to retrieve
     * @return an Optional containing the notification if found, or an empty Optional if not found
     */
    public Optional<Notification> getNotificationById(Long notificationId) {
        return notificationsRepository.findById(notificationId);
    }

    /**
     * Retrieves the count of notifications that had not been read associated
     * with the specified user ID.
     *
     * @param userId the unique identifier of the user whose notifications are to be retrieved
     * @return the number of unread notifications elements
     */
    public int getUnreadNotificationCountByUserId(Long userId) {
        return notificationsRepository.countUnreadNotificationByUserId(userId);
    }

    /**
     * Retrieves the latest notification for a specific user created between the start
     * of the current day and the start of the next day.
     *
     * @param userId the unique identifier of the user whose latest notification is to be retrieved
     * @return an Optional containing the latest notification if found, or an empty Optional if no notification exists
     */
    public Optional<Notification> getLatestNotificationByUserId(Long userId) {
        LocalDateTime todayDate = LocalDate.now().atStartOfDay();
        LocalDateTime tomorrowDate = LocalDate.now().plusDays(1).atStartOfDay();
        return notificationsRepository
                .findAllByUserIdInRange(userId, todayDate, tomorrowDate)
                .stream()
                .findFirst();
    }

    /**
     * Retrieves all notifications for a specific user that were created today.
     *
     * @param userId the unique identifier of the user whose today's notifications are to be retrieved
     * @return a list of notifications created today corresponding to the specified user ID
     */
    public List<Notification> getTodayNotificationByUserId(Long userId) {
        LocalDateTime todayDate = LocalDate.now().atStartOfDay();
        LocalDateTime tomorrowDate = LocalDate.now().plusDays(1).atStartOfDay();
        return notificationsRepository.findAllByUserIdInRange(userId, todayDate, tomorrowDate);
    }

    /**
     * Retrieves all notifications for a specified user that were created yesterday.
     *
     * @param userId the unique identifier of the user whose yesterday's notifications are to be retrieved
     * @return a list of notifications created yesterday corresponding to the specified user ID
     */
    public List<Notification> getYesterdayNotificationByUserId(Long userId) {
        LocalDateTime yesterdayDate = LocalDate.now().minusDays(1).atStartOfDay();
        LocalDateTime todayDate = LocalDate.now().atStartOfDay();
        return notificationsRepository.findAllByUserIdInRange(userId, yesterdayDate, todayDate);
    }

    /**
     * Retrieves all notifications for a specific user that were created before yesterday.
     *
     * @param userId the unique identifier of the user whose older notifications are to be retrieved
     * @return a list of notifications created before yesterday corresponding to the specified user ID
     */
    public List<Notification> getOlderNotificationByUserId(Long userId) {
        LocalDateTime yesterdayDate = LocalDate.now().minusDays(1).atStartOfDay();
        return notificationsRepository.findAllByUserIdOlderThan(userId, yesterdayDate);
    }
}