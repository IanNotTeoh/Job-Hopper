package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;


/**
 * JobApplicationRepository accessor using Spring's @link{CrudRepository}.
 * These (basic) methods are provided for us without the need to write our
 * own implementations
 */
@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    List<JobApplication> findAll();

    @Query("SELECT f FROM JobApplication f WHERE f.jobApplicationId = :jobApplicationId")
    JobApplication findByJobApplicationId(@Param("jobApplicationId") Long jobApplicationId);

    @Query("""
    SELECT ja
    FROM JobPosting jp
    JOIN jp.jobApplications ja
    WHERE jp.jobPostingId = :jobPostingId
    AND ja.user.id = :userId
    """)
    JobApplication findByUserAndJobPostingId(@Param("jobPostingId") Long jobPostingId, @Param("userId") Long userId);
}
