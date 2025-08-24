package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.dto.JobApplicationDTO;
import nz.ac.canterbury.seng302.homehelper.dto.UserDTO;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.JobApplication;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class JobPostingService {
    private final JobPostingRepository jobPostingRepository;
    private final JobService jobService;
    private final JobRepository jobRepository;
    private final UserService userService;

    @Autowired
    public JobPostingService(JobPostingRepository jobPostingRepository, JobService jobService,
                             JobRepository jobRepository,UserService userService) {
        this.jobPostingRepository = jobPostingRepository;
        this.jobService = jobService;
        this.jobRepository = jobRepository;
        this.userService = userService;
    }

    /**
     * Creates a JobPosting with its relevant associated attributes
     *
     * @param job    The associated job that is being posted
     * @param people The requested number of people for the job
     * @param value  The assigned point value for the job
     */
    public JobPosting createJobPosting(Job job, int people, int value) {
        JobPosting jobPosting = new JobPosting(job, people, value);
        jobPostingRepository.save(jobPosting);
        job.setJobPosting(jobPosting);
        jobRepository.save(job);

        return jobPosting;
    }

    /**
     * Finds the job posting with the specified ID
     *
     * @param jobPostingId The supposed ID of the requested job posting.
     * @return The job posting with this ID if it exists, otherwise an empty Optional.
     */
    public Optional<JobPosting> getJobPostingById(Long jobPostingId) {
        return jobPostingRepository.findJobPostingByPostingId(jobPostingId);
    }

    /**
     * Finds a job posting connected to a Job with a specified ID
     *
     * @param jobId The ID of the job
     * @return The job posting connected to this Job if it exists, otherwise an empty Optional.
     */
    public Optional<JobPosting> getJobPostingByJobId(Long jobId) {
        return jobPostingRepository.findJobPostingByJobId(jobId);
    }

    /**
     * Updates the information of the job posting in the repository
     *
     * @param jobPosting The job posting being updated
     */
    public JobPosting updateJobPosting(JobPosting jobPosting) throws IllegalArgumentException {
        return jobPostingRepository.save(jobPosting);
    }

    /**
     * Finds all the job postings belonging to the renovation with the specified id.
     *
     * @param renovationId The renovation ID to search for
     * @return List of job postings, which will be empty if there are none for this renovation record
     */
    public List<JobPosting> getRenovationJob(Long renovationId) {
        return jobPostingRepository.findAllJobPostingsByRecord(renovationId).orElse(new ArrayList<>());
    }

    /**
     * check if a given job is posted
     *
     * @param jobId the identifier of the job
     * @return true if the job is posted
     */
    public boolean isJobPosted(Long jobId) {
        return jobPostingRepository.findJobPostingByJobId(jobId).isPresent();
    }

    /**
     * Delete a posted job by job posting id
     *
     * @param jobPostingId the id of the posting to remove
     */
    public void deleteJobPosting(Long jobPostingId) {
        jobPostingRepository.deleteById(jobPostingId);
    }

    /**
     * Retrieves all active job postings in a paginated format, optionally filtered by a search keyword.
     * <p>
     * A job posting is considered active if its associated job has no due date
     * or the due date has not yet passed. The search term is escaped to prevent
     * special-character issues and performs a case-insensitive match against
     * the job name or description.
     * </p>
     *
     * @param pageNo   Zero-based page index for pagination
     * @param pageSize Number of job postings per page
     * @param search   Optional search keyword to filter job postings by name or description
     * @return A {@link Page} containing the filtered and paginated job postings,
     * or an empty page if none are found
     */
    public Page<JobPosting> getAllJobPostings(int pageNo, int pageSize, String search) {
        search = jobService.escapeSpecialCharacters(search);
        Pageable pageable = PageRequest.of(pageNo, pageSize);
        return jobPostingRepository.findAllPagedJobPostings(pageable, search);
    }

    /**
     * Converts a page of job postings into a page of associated jobs.
     *
     * @param jobPostings A paginated collection of JobPosting objects from which associated jobs will be extracted.
     * @return A paginated collection of Job objects corresponding to the associated jobs in the provided job postings.
     */
    public Page<Job> getAllPostedJobs(Page<JobPosting> jobPostings) {
        List<Job> jobs = jobPostings
                .stream()
                .map(JobPosting::getAssociatedJob)
                .toList();
        return new PageImpl<>(jobs, jobPostings.getPageable(), jobPostings.getTotalElements());
    }

    /**
     * Checks if a user has already applied to a job
     *
     * @param jobId  the ID of the specified job
     * @param userId the ID of the user applying for the job
     * @return True if the user has already applied else False
     */
    public boolean hasUserAppliedOrAcceptedForPostedJob(Long jobId, long userId) {
        Optional<JobPosting> postedJob = jobPostingRepository.findJobPostingByJobId(jobId);
        if (postedJob.isPresent()) {
            Long postedJobId = postedJob.get().getJobPostingId();
            return jobPostingRepository.hasUserAppliedOrAcceptedForPostedJob(postedJobId, userId);
        }
        return false;
    }

    /**
     * Converts the jobApplicationDTOs list into a list of their user IDs
     *
     * @param jobApplicationDTOs List of applicants for the posted job
     * @param jobPosting         The posted job
     * @return jobApplicationDTOs as a list of their IDs
     */

    public List<JobApplicationDTO> convertJobApplicationDTOsToIds(List<JobApplicationDTO> jobApplicationDTOs, JobPosting jobPosting) {
        boolean workersFull = jobPosting.getJobWorkers().size() >= jobPosting.getRequestedPeople();
        if (workersFull) {
            Set<Long> workerIds = jobPosting.getJobWorkers().stream()
                    .map(UserProfile::getUid)
                    .collect(Collectors.toSet());

            jobApplicationDTOs = jobApplicationDTOs.stream()
                    .filter(dto -> workerIds.contains(dto.getApplicant().getUid()))
                    .toList();
        }
        return jobApplicationDTOs;
    }


    /**
     * Returns the owner for a posted job, to streamline what would otherwise be a very complex call
     * While not implemented at time of creation, this will be a very useful utility moving forwards
     * for the tasks directly following this one, and into the future.
     * @param jobPostingId The ID for the job posting in question
     * @return The UserProfile of the posting's owner, if it exists.
     */
    public UserProfile getOwnerOfPostedJob(Long jobPostingId) {
        Optional<JobPosting> postedJob = getJobPostingById(jobPostingId);
        if (postedJob.isPresent()) {
            return postedJob.get().getAssociatedJob().getRenovationRecord().getUserProfile();
        }
        return null;
    }

    /**
     * Converts a list of job workers into a list of {@link UserDTO} objects
     * containing only the necessary information for display in the HTML view.
     * <p>
     * This helps avoid overfetching by including only essential fields
     * such as the user's name, ID, and profile image path.
     *
     * @param jobWorkers the list of {@link UserProfile} instances representing the workers for a posted job
     * @return a list of {@link UserDTO} objects with the display-ready worker information
     */
    public List<UserDTO> getJobWorkersDTO(List<UserProfile> jobWorkers) {
       return jobWorkers.stream()
                .map(worker -> new UserDTO(worker,
                        userService.getUserProfilePicPath(worker)))
                .toList();
    }
}