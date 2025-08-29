package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.Notification;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.record.JobEventPayload;
import nz.ac.canterbury.seng302.homehelper.repository.NotificationsRepository;
import nz.ac.canterbury.seng302.homehelper.websockets.JobNotifType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {
    private final NotificationsRepository notificationsRepository;
    private final ApplicationEventPublisher events;

    @Autowired
    public NotificationService(NotificationsRepository notificationsRepository, ApplicationEventPublisher events) {
        this.notificationsRepository = notificationsRepository;
        this.events = events;
    }

    /**
     * Creates a new notification object with the specified attributes and saves to repository.
     *
     * @param jobPosting the job posting associated with the notification; can be null if not applicable
     * @param recipient  the user profile to whom the notification will be sent
     * @param sender     the user profile who sends the notification
     * @param message    the content of the notification message
     * @param title      the title of the notification
     * @param type       {@link JobNotifType} of the notification
     * @return a new instance of the Notification entity containing the provided attributes
     */
    public Notification createNotificationObject(JobPosting jobPosting, UserProfile recipient, UserProfile sender, String message, String title, JobNotifType type) {
        Notification notification = new Notification(title, message, java.time.LocalDateTime.now(), jobPosting, recipient, sender, type);
        return notificationsRepository.save(notification);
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
     * Publishes the {@link JobEventPayload} to be picked up by {@link nz.ac.canterbury.seng302.homehelper.websockets.JobNotificationsEventListener}
     *
     * @param jobNotifEvent {@link JobEventPayload}
     */
    public void broadcastJobNotificationEvent(JobEventPayload jobNotifEvent) {
        events.publishEvent(jobNotifEvent);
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