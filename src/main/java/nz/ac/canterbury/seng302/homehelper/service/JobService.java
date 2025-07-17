package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.persistence.EntityNotFoundException;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.LocalDate;
import java.util.*;


@Service
public class JobService {
    private final JobRepository jobRepository;
    private final RenovationService renovationService;

    @Autowired
    public JobService(JobRepository jobRepository, RenovationService renovationService) {
        this.jobRepository = jobRepository;
        this.renovationService = renovationService;
    }

    /**
     * Creates a Job  with the provided details and associated rooms.
     *
     * <p>If a non-empty due date string is provided, it is parsed into a {@link Date} object using the format "dd/MM/yyyy".</p>
     *
     * @param jobName          The name of the job to be created.
     * @param jobDescription   A short description of the job.
     * @param jobRooms         A list of {@link Room} entities that this job is associated with.
     * @param dueDate          A string representing the due date in "dd/MM/yyyy" format; if empty or blank, no date is set.
     * @param renovationRecord The {@link RenovationRecord} that this job is linked to.
     * @throws ParseException If the dueDate string is provided but cannot be parsed into a valid date.
     */

    public Job createJob(String jobName, String jobDescription, List<Room> jobRooms, String dueDate, RenovationRecord renovationRecord) throws ParseException {
        LocalDate dateWithoutTime = renovationService.returnFormattedLocalDate(dueDate);
        Job job = new Job(jobName, jobDescription, dateWithoutTime, renovationRecord);
        job.setRoomsList(jobRooms);
        return jobRepository.save(job);
    }

    /**
     * Finds the job that has the specified job ID.
     *
     * @param jobId the ID of the job that is to be searched.
     * @return the corresponding job, or null if it does not exist.
     */
    public Optional<Job> getOneJob(Long jobId) {
        return jobRepository.findById(jobId);
    }

    /**
     * Gets job by name and renovation id
     *
     * @param name         name of job
     * @param renovationId uniquely identifies renovation
     * @return job with associated name and renovation
     */
    public Optional<Job> getJobByJobNameAndRenovationId(String name, Long renovationId) {
        return jobRepository.findJobByJobNameAndRenovationId(name, renovationId);
    }

    /**
     * Updates the information of the job in the repository
     *
     * @param job the job being updated
     */
    public Job updateJob(Job job) throws IllegalArgumentException {
        return jobRepository.save(job);
    }

    /**
     * Finds all the job belonging to the renovation id.
     *
     * @param renovationId the renovation id to search for
     * @return List of Jobs, empty list if none found.
     */
    public List<Job> getRenovationJob(Long renovationId) {
        return jobRepository.findAllJobsByRecord(renovationId).orElse(new ArrayList<>());
    }

    /**
     * Updates the job with a new icon class in the database
     *
     * @param jobId     unique identifier of the job
     * @param iconClass job gets updated with this new icon class to define which image will show
     * @throws EntityNotFoundException if no job with the given ID is found
     */
    public void updateIcon(Long jobId, String iconClass) throws EntityNotFoundException {
        Optional<Job> job = jobRepository.findJobByJobAndRenovationIds(jobId);
        if (job.isPresent()) {
            job.get().setIcon(iconClass);
            jobRepository.save(job.get());
        } else {
            throw new EntityNotFoundException("Job not found");
        }
    }

    /**
     * Gets a list of jobs to paginate
     *
     * @param recordId unique identifier of the renovation record
     * @param pageNo   page number
     * @param pageSize the amount of records on each page
     * @return a list of similarly named records
     */
    public Page<Job> getAllJobsPaged(Long recordId, int pageNo, int pageSize) {
        Pageable pageable = PageRequest.of(pageNo, pageSize);
        return jobRepository.findAllJobPagesByRecord(recordId, pageable);
    }

    /**
     * Maps each job with a list of formatted image names for html templates to use
     * @param allJobs all the jobs belonging to a renovation
     * @return the map of jobs and job path names
     */
    public Map<Long, List<String>> getAllJobPicPaths(Page<Job> allJobs) {
        Map<Long, List<String>> jobPicPaths = new HashMap<>();
        for (Job job : allJobs) {
            jobPicPaths.put(job.getJobId(), formatPicturePaths(job));
        }
        return jobPicPaths;
    }

    /**
     * Determines which file path to fetch the job picture from.
     * Used by controllers that need to display the nav bar in order to add the
     * file path to the model attribute
     *
     * @param job the job
     * @return list of string paths of the job pictures
     */
    private List<String> formatPicturePaths(Job job) {
        if (job == null) {
            return List.of("/css/images/default_job.png");
        }
        List<String> jobFilePaths = job.getImageFilenames();
        List<String> formattedFilePaths = new ArrayList<>();

        if (jobFilePaths != null && !jobFilePaths.isEmpty()) {
            for (String jobFilePath : jobFilePaths) {
                formattedFilePaths.add("/jobPic/" + getJobPicFileName(jobFilePath));
            }
            return formattedFilePaths;
        }
        return List.of("/css/images/default_job.png");
    }

    /**
     * Retrieves the Job picture name from a filepath
     * the replace method overrides windows storage method of \ forward slashes
     * rather than / forward slashes on linux
     *
     * @param filePath containing the profile pic name
     * @return string of the profile pic name
     */
    private String getJobPicFileName(String filePath) {
        filePath = filePath.replace("\\", "/"); // normalise to /, e.g on linux rather than on \ windows
        return filePath.substring(filePath.lastIndexOf("/") + 1);
    }
}