package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * NotificationsRepository accessor using Spring's @link{CrudRepository}.
 */

@Repository
public interface NotificationsRepository extends JpaRepository<Notification, Long> {
}
