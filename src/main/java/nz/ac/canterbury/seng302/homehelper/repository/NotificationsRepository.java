package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * NotificationsRepository accessor using Spring's @link{CrudRepository}.
 */
@Repository
public interface NotificationsRepository extends JpaRepository<Notification, Long> {

    /**
     * Fetches a list of subscriptions associated with the specified user ID.
     * This method retrieves notifications by filtering based on the corresponding user profile ID.
     *
     * @param userId the unique identifier of the user whose notifications are to be retrieved
     * @return a list of subscriptions corresponding to the specified user ID
     */
    @Query("SELECT n FROM Notification n WHERE n.recipient.uid = :userId")
    List<Notification> findAllByUserId(@Param("userId") Long userId);

    /**
     * Counts unread notifications for a given user.
     *
     * @param userId the unique identifier of the user whose unread notifications are to be counted
     * @return the number of unread notifications
     */
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.recipient.uid = :userId AND n.isRead = false")
    int countUnreadNotificationByUserId(@Param("userId") Long userId);
}