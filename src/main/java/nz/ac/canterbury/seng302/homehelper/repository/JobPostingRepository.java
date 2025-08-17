package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JobRepository accessor using Spring's @link{CrudRepository}.
 * These (basic) methods are provided for us without the need to write our own implementations
 */
@Repository
public interface JobPostingRepository extends JpaRepository<JobPosting, Long> {
    /**
     * Gets all job postings from persistence
     *
     * @return Every job posting currently saved in persistence
     */
    List<JobPosting> findAll();

    /**
     * Gets all the job postings associated with the specified renovation record
     *
     * @param renovationId The ID of a specific renovation record
     * @return Every job posting belonging to the renovation record that is currently saved in persistence
     */
    @Query("SELECT f FROM JobPosting f WHERE f.associatedJob.renovationRecord.renovationId = :renovationId")
    Optional<List<JobPosting>> findAllJobPostingsByRecord(@Param("renovationId") Long renovationId);

    /**
     * Finds the job posting belonging to the specified ID if it exists
     *
     * @param jobPostingId The supposed ID of the requested job posting
     * @return The job posting that has the specified ID, otherwise an empty Optional
     */
    @Query("SELECT f FROM JobPosting f WHERE f.jobPostingId = :job_posting_id")
    Optional<JobPosting> findJobPostingByPostingId(@Param("job_posting_id") Long jobPostingId);

    /**
     * Finds the job posting belonging to a certain job that has a specified ID if one exists
     *
     * @param jobId The ID of the specified job
     * @return The job posting associated with the job, otherwise an empty Optional
     */
    @Query("SELECT f FROM JobPosting f WHERE f.associatedJob.jobId = :job_id")
    Optional<JobPosting> findJobPostingByJobId(@Param("job_id") Long jobId);

    /**
     * Retrieves all job postings in a paginated format, optionally filtered by a search term.
     * <p>
     * The search is case-insensitive and matches against the job name or description.
     * Only jobs that have no due date or a due date on or after today, and or not completed are included.
     * </p>
     *
     * @param pageable Pagination information including page number, size, and sort order
     * @param search   Optional search keyword to filter by job name or description (case-insensitive)
     * @return A paginated list of job postings matching the criteria
     */
    @Query("""
                SELECT jp FROM JobPosting jp
                WHERE (:search IS NULL OR LOWER(jp.associatedJob.name) LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(jp.associatedJob.description) LIKE LOWER(CONCAT('%', :search, '%')))
                  AND (jp.associatedJob.dueDate IS NULL OR jp.associatedJob.dueDate >= CURRENT_DATE)
                  AND jp.associatedJob.isCompleted = false
                ORDER BY jp.jobPostingId DESC
            """)
    Page<JobPosting> findAllPagedJobPostings(Pageable pageable, @Param("search") String search);

    /**
     * Checks if user has already applied or been accepted for a job
     *
     * @param jobPostingId job posting ID of the specified job
     * @param userId       the user's ID
     * @return True if the user has already applied else False
     */
    @Query("""
                SELECT CASE WHEN COUNT(DISTINCT jp) > 0 THEN true ELSE false END
                    FROM JobPosting jp
                    LEFT JOIN jp.jobApplications ja
                    LEFT JOIN jp.jobWorkers jw
                    WHERE jp.jobPostingId = :jobPostingId
                      AND (ja.user.uid = :userId OR jw.uid = :userId)
            """)
    Boolean hasUserAppliedOrAcceptedForPostedJob(@Param("jobPostingId") Long jobPostingId, @Param("userId") Long userId);
}