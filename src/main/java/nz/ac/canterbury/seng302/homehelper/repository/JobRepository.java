package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JobRepository accessor using Spring's @link{CrudRepository}.
 * These (basic) methods are provided for us without the need to write our own implementations
 */
@Repository
public interface JobRepository extends CrudRepository<Job, Long> {
    /**
     * Gets all Jobs from persistence
     *
     * @return all Jobs currently saved in persistence
     */
    List<Job> findAll();

    /**
     * Gets all jobs by their associated renovation
     *
     * @param renovationId Long renovation_id to uniquely identify a renovation
     * @return all Jobs currently saved in persistence
     */
    @Query("SELECT f FROM Job f WHERE f.renovationRecord.renovationId = :renovationId")
    Optional<List<Job>> findAllJobsByRecord(@Param("renovationId") Long renovationId);

    /**
     * Gets a job for a renovation record
     *
     * @param jobId Long job_id to uniquely identify a job
     * @return all Jobs currently saved in persistence
     */
    @Query("SELECT f FROM Job f WHERE f.jobId = :job_id")
    Optional<Job> findJobByJobId(@Param("job_id") Long jobId);

    /**
     * Fetches a list of jobs associated with notifications for a specific user.
     *
     * @param userId the unique ID of the user for whom the jobs with notifications are to be retrieved
     * @return a list of jobs that have notifications associated with the specified user
     */
    @Query("SELECT DISTINCT j FROM Notification n JOIN n.jobPosting jp JOIN jp.associatedJob j WHERE n.recipient.uid = :userId")
    List<Job> findAllJobsWithNotificationsForUser(@Param("userId") Long userId);

    /**
     * Gets job by name and renovation id
     *
     * @param jobName      name of job
     * @param renovationId uniquely identifies renovation
     * @return job with associated name and renovation
     */
    @Query("SELECT f FROM Job f WHERE f.name = :jobName AND f.renovationRecord.renovationId = :renovationId")
    Optional<Job> findJobByJobNameAndRenovationId(@Param("jobName") String jobName,
                                                  @Param("renovationId") Long renovationId);

    /**
     * Gets all jobs for a renovation to paginate
     *
     * @param pageable allows jobs from specific page to be obtained instead of entire matching search
     * @return all jobs that are like the renovation
     */
    @Query("SELECT f FROM Job f WHERE f.renovationRecord.renovationId = :renovationId")
    Page<Job> findAllJobPagesByRecord(@Param("renovationId") Long renovationId,
                                      Pageable pageable);

    /**
     * Finds the job posting belonging to a certain job that has a specified ID if one exists
     *
     * @param jobPostingId The ID of the specified job
     * @return The job posting associated with the job, otherwise an empty Optional
     */
    @Query("SELECT f.associatedJob FROM JobPosting f WHERE f.jobPostingId = :job_posting_id")
    Optional<Job> findJobByJobPostingId(@Param("job_posting_id") Long jobPostingId);

    /**
     * Finds the posted jobs related to a specified renovation record
     *
     * @param renovationId The ID of the specified record
     * @return Posted jobs associated to the renovation record, otherwise an empty Optional
     */
    @Query("SELECT f.associatedJob FROM JobPosting f WHERE f.associatedJob.renovationRecord.renovationId = :renovationId")
    Page<Job> findPostedJobs(@Param("renovationId") Long renovationId, Pageable pageable);
}