package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * SubscriptionRepository accessor using Spring's @link{CrudRepository}.
 */

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    /**
     * Retrieves a Subscription for a given user and job posting.
     *
     * @param subscriberId the unique ID of the subscriber (user)
     * @param jobPostingId the unique ID of the job posting
     * @return the Subscription matching the user and job posting, or null if none found
     */
    @Query("SELECT s FROM Subscription s WHERE s.userProfile.uid = :subscriberId AND s.jobPosting.jobPostingId = :jobPostingId")
    Optional<Subscription> findByUserIdAndJobPostingId(@Param("subscriberId") Long subscriberId, @Param("jobPostingId") Long jobPostingId);


    /**
     * Retrieves all Subscriptions for a given user.
     *
     * @param userId the unique ID of the user
     * @return a list of Subscriptions associated with the specified user
     */
    @Query("SELECT s FROM Subscription s WHERE s.userProfile.uid  = :userId")
    List<Subscription> findByUserId(@Param("userId") Long userId);
}
