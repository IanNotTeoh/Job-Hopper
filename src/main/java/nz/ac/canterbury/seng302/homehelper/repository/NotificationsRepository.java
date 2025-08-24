package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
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

    /**
     * Retrieves a list of notifications for a specific user within a specified date range.
     * The notifications are filtered by the user ID and the date range, sorted in descending order by date.
     *
     * @param userId the unique identifier of the user whose notifications are to be retrieved
     * @param from   the start date and time of the range (inclusive)
     * @param to     the end date and time of the range (exclusive)
     * @return a list of notifications for the specified user within the given date range
     */
    @Query("""
             SELECT n FROM Notification n
             WHERE n.recipient.uid = :userId
             AND n.date >= :from AND n.date < :to
             ORDER BY n.date DESC, n.notificationId DESC
            """)
    List<Notification> findAllByUserIdInRange(
            @Param("userId") Long userId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to);

    /**
     * Retrieves a list of notifications for a specific user that were created before a specified date and time.
     * The notifications are filtered by the user ID and the date, and they are sorted in descending order by date.
     *
     * @param userId the unique identifier of the user whose notifications are to be retrieved
     * @param before the date and time used as the upper limit (exclusive) to filter older notifications
     * @return a list of notifications for the specified user that were created before the given date and time
     */
    @Query("""
            SELECT n FROM Notification n
            WHERE n.recipient.uid = :userId
              AND n.date < :before
            ORDER BY n.date DESC
            """)
    List<Notification> findAllByUserIdOlderThan(
            @Param("userId") Long userId,
            @Param("before") LocalDateTime before);
}