package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.Notification;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.NotificationsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {
    private final NotificationsRepository notificationsRepository;

    @Autowired
    public NotificationService(NotificationsRepository notificationsRepository) {
        this.notificationsRepository = notificationsRepository;
    }

    /**
     * Creates a new notification object with the specified details.
     *
     * @param jobPosting the job posting associated with the notification
     * @param recipient the user profile of the notification recipient
     * @param sender the user profile of the notification sender
     * @param message the message content of the notification
     * @return a new Notification object containing the provided parameters
     */
    public Notification createNotificationObject(JobPosting jobPosting, UserProfile recipient, UserProfile sender, String message) {
        return new Notification(message, java.time.LocalDateTime.now(), jobPosting, recipient, sender);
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
     * Takes a user id and marks all notification to read related to that user
     *
     * @param userId the unique identifier of the user whose notifications are to be retrieved
     */
    public void markAllNotificationAsRead (Long userId) {
        List<Notification> notifications = getAllNotificationsByUserId(userId);
        for (Notification notification : notifications) {
            if (!notification.getIsRead()) {
                notification.setIsRead(true);
                notificationsRepository.save(notification);
            }
        }
    }

}