package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    @Query("SELECT s FROM Subscription s WHERE s.jobPosting = :jobPostingId")
    List<Subscription> findByJobPostingId(@Param("jobPostingId")Long jobPostingId);

    @Query("SELECT s FROM Subscription s WHERE s.userProfile.uid = :subscriberId AND s.jobPosting.jobPostingId = :jobPostingId")
    Subscription findBySubscriberAndJobPosting(@Param("subscriberId") Long subscriberId, @Param("jobPostingId") Long jobPostingId);

    @Query("SELECT s FROM Subscription s WHERE s.jobPosting = :jobPostingId AND s.type = :role")
    List<Subscription> findByJobAndRole(@Param("jobPostingId") Long jobPostingId, @Param("role") String role);

    @Query("SELECT s FROM Subscription s WHERE s.userProfile.uid  = :userId")
    List<Subscription> findByUserId(@Param("userId") Long userId);


}
