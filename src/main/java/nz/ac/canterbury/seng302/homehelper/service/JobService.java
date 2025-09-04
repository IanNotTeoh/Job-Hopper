package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.persistence.EntityNotFoundException;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.File;
import java.text.ParseException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static nz.ac.canterbury.seng302.homehelper.validator.RenovationValidator.*;


@Service
public class JobService {
    public static final String JOB_NOT_FOUND_MESSAGE = "Job not found";
    private static final Pattern[] DATE_PATTERNS = new Pattern[]{dateRegexWithDash, dateRegexWithSlash, dateRegexWithDot};
    private final JobRepository jobRepository;
    private final RenovationService renovationService;
    private final TagRepository tagRepository;

    @Value("${app.image-path-directory}")
    private String imagePathDirectory;

    @Value("${app.job-image-path-directory}")
    private String jobImagePathDirectory;

    @Autowired
    public JobService(JobRepository jobRepository, RenovationService renovationService, TagRepository tagRepository) {
        this.jobRepository = jobRepository;
        this.renovationService = renovationService;
        this.tagRepository = tagRepository;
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
     * @return the saved Job Entity
     */

    public Job createJob(String jobName, String jobDescription, List<Room> jobRooms, String dueDate, RenovationRecord renovationRecord) {
        LocalDate dateWithoutTime = returnFormattedLocalDate(dueDate);
        Job job = new Job(jobName, jobDescription, dateWithoutTime, renovationRecord);
        job.getRooms().clear();
        job.getRooms().addAll(jobRooms);
        renovationService.updateRenovationRecord(renovationRecord);
        return jobRepository.save(job);
    }

    /**
     * Creates and saves a Job with the provided details and associated image
     * paths.
     * This method sets the job's name, description, due date, associated rooms, and image filenames,
     * and persists it to the database.
     *
     * <p><strong>Mostly used for:</strong></p>
     * Seeding data into the database during testing.
     * Programmatically adding jobs to the database in setup methods.
     *
     * @param jobName          the name of the job
     * @param jobDescription   the description of the job
     * @param jobRooms         the list of associated rooms
     * @param dueDate          the due date of the job as a string in "dd/MM/yyyy" format
     * @param renovationRecord the renovation record this job is associated with
     * @param imagePath        the list of image file paths to associate with the job
     * @return the saved Job entity
     * @throws ParseException if the date format is invalid
     */

    public Job createJobWithImages(String jobName, String jobDescription,
                                   List<Room> jobRooms, String dueDate,
                                   RenovationRecord renovationRecord,
                                   List<String> imagePath) throws ParseException {
        LocalDate dateWithoutTime = returnFormattedLocalDate(dueDate);
        Job job = new Job(jobName, jobDescription, dateWithoutTime, renovationRecord);
        job.setRoomsList(jobRooms);
        job.setImageFilenames(imagePath);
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
        Optional<Job> job = jobRepository.findJobByJobId(jobId);
        if (job.isPresent()) {
            job.get().setIcon(iconClass);
            jobRepository.save(job.get());
        } else {
            throw new EntityNotFoundException(JOB_NOT_FOUND_MESSAGE);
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
     * Retrieves a list of web-accessible image paths associated with a specific job,
     * formatted for display on the front end.
     *
     * @param jobId The ID of the job whose image paths are to be retrieved.
     * @return A list of web-accessible image paths (e.g., /jobImage/xyz.png)
     * @throws EntityNotFoundException if the job with the given ID does not exist.
     */
    public List<String> getJobImagePaths(Long jobId) {
        Job job = jobRepository.findJobByJobId(jobId)
                .orElseThrow(() -> new EntityNotFoundException(JOB_NOT_FOUND_MESSAGE));

        return job.getImageFilenames().stream()
                .map(fullPath -> {
                    String filename = new File(fullPath).getName();
                    return ("/jobImage/" + filename).replace("//", "/");
                })
                .toList();
    }

    /**
     * Retrieves all image files associated with a specific job.
     * Each image is verified for existence before being added to the result.
     *
     * @param jobId the ID of the job whose image files are being retrieved
     * @return a list of File objects representing the job's images
     * @throws EntityNotFoundException if no job exists with the given ID
     * @throws RuntimeException        if any image file does not exist or cannot be loaded
     */
    public List<File> getJobImageFiles(Long jobId) {
        Optional<Job> job = jobRepository.findJobByJobId(jobId);
        if (job.isPresent()) {
            List<File> imageFiles = new ArrayList<>();
            List<String> imageFilenames = job.get().getImageFilenames();
            for (String jobFilename : imageFilenames) {
                File image = getJobImage(jobFilename);
                imageFiles.add(image);
            }
            return imageFiles;
        } else {
            throw new EntityNotFoundException(JOB_NOT_FOUND_MESSAGE);
        }
    }

    /**
     * Retrieves an image file given its absolute path or full filename.
     * <p>
     * This method validates the file's existence and ensures it is a regular file
     * (not a directory). If the file is valid, it is returned for further processing.
     *
     * @param jobFilename the full path of the image file to retrieve
     * @return the File object pointing to the specified job image
     * @throws RuntimeException if the file does not exist or is not a regular file
     */
    public File getJobImage(String jobFilename) {
        File file = new File(jobFilename);
        if (!file.exists() || !file.isFile()) {
            throw new RuntimeException("Job image not found: " + jobFilename);
        }
        return file;
    }

    /**
     * Maps each job with a list of formatted image names for html templates to use
     *
     * @param allJobs all the jobs belonging to a renovation
     * @return the map of jobs and job path names
     */
    public Map<Long, List<String>> getAllJobPicPaths(Page<Job> allJobs) {
        Map<Long, List<String>> jobPicPaths = new HashMap<>();
        for (Job job : allJobs) {
            jobPicPaths.put(job.getJobId(), getJobImagePaths(job.getJobId()));
        }
        return jobPicPaths;
    }

    /**
     * Retrieves a mapping of job IDs to their associated image paths.
     *
     * @param allJobs a list of Job objects containing job details.
     * @return a map where the keys are job IDs (as Long) and the values are lists of image paths (as List<String>).
     */
    public Map<Long, List<String>> getAllJobPicPaths(List<Job> allJobs) {
        Map<Long, List<String>> jobPicPaths = new HashMap<>();
        for (Job job : allJobs) {
            jobPicPaths.put(job.getJobId(), getJobImagePaths(job.getJobId()));
        }
        return jobPicPaths;
    }

    /**
     * Gets a tag by id
     * Moved from renovationService
     *
     * @param tagId uniquely identifies a tag
     * @return the tag if id is valid
     */
    public Tag getTag(int tagId) {
        Optional<Tag> tag = tagRepository.findById(tagId);
        return tag.orElse(null);
    }

    /**
     * Gets a tag by it name
     * Moved from renovationService
     *
     * @param tagName uniquely identifies a tag name
     * @return the tag it exists
     */
    public Tag getTagByName(String tagName) {
        Optional<Tag> tag = tagRepository.findByName(tagName);
        return tag.orElse(null);
    }


    /**
     * Creates a tag object and saves it to the tag repository
     *
     * @param name name of the tag
     */
    public Tag createTag(String name) {
        return new Tag(name.toLowerCase());
    }

    /**
     * Saves/Updates a tag in the repository
     *
     * @param tag the tag being updated
     */
    public Tag saveTag(Tag tag) {
        return tagRepository.save(tag);
    }

    /**
     * gets all the tags that contain string q
     * returns a list of strings with the name of tags
     * Moved from renovationService
     *
     * @param q the string we want to match to tag name
     **/
    public List<String> getTagFromQuery(String q) {
        Pageable limitFive = PageRequest.of(0, 5);
        List<Tag> response = tagRepository.findTagsByQuery(escapeSpecialCharacters(q), limitFive);
        return response.stream().map(Tag::getName).distinct().toList();
    }

    /**
     * Adds a \\ in front of special sql characters like _ (match one case), % (match any case)
     * to sanitize input for the 'LIKE' queries done by tag
     *
     * @param input string input
     * @return escaped special characters string
     */
    String escapeSpecialCharacters(String input) {
        if (input == null) return null;
        return input
                .replace("\\", "\\\\")
                .replace("_", "\\_")
                .replace("%", "\\%");
    }

    /**
     * Deletes a job's tag association
     * Adapted to work with job instead of reno record
     *
     * @param jobId uniquely identifies a job
     * @param tagId uniquely identifies a tag
     * @throws IllegalStateException if no tag association was deleted or
     * @throws RuntimeException      if an unexpected error occurs during deletion.
     */
    public void deleteTagJobAssociation(Long jobId, Long tagId) {
        Tag tag = tagRepository.findById(tagId).orElse(null);
        Job job = jobRepository.findJobByJobId(jobId).orElse(null);
        if (job == null) {
            throw new IllegalArgumentException(JOB_NOT_FOUND_MESSAGE);
        }
        if (tag == null) {
            throw new IllegalStateException("No tag was found for " +
                    "deletion");
        }
        try {
            List<Tag> tags = job.getTags();
            tags.removeIf(jt -> jt.getName().equals(tag.getName()));
            job.setTags(tags);
            jobRepository.save(job);
        } catch (Exception e) {
            throw new RuntimeException("Error deleting tag", e);
        }
    }

    /**
     * Returns a list of tags that the job has
     *
     * @param jobId the Long job id
     * @return list of tags, if none are present, returns an empty list
     */
    public List<Tag> getAllTagFromJob(Long jobId) {
        Job job = jobRepository.findJobByJobId(jobId).orElse(null);
        if (job != null) {
            return job.getTags();
        } else {
            return new ArrayList<>();
        }
    }

    /**
     * Checks to see if the tag is already assigned to the job
     *
     * @param job Job entity to add the tag to
     * @return true if the tag already is assigned to the job
     */
    public boolean isAlreadyAssignedTo(Job job, Tag tag) {
        List<Tag> jobCurrentTags = getAllTagFromJob(job.getJobId());
        for (Tag currentTag : jobCurrentTags) {
            if (currentTag.getName().equals(tag.getName())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Attempts to match various little endian date formats such as DD.MM.YYYY, DD/MM/YYYY, DD-MM-YYYY
     * as well as converting double-digit years and treating them as four digits. Eg 2/2/25 == 2/2/2025
     * the leap year edge case is checked for by LocalDate.of(year, month, day)
     * Any errors in the format will result in a null being returned to be handled by the validate function
     *
     * @param dateInput raw string input of date string
     * @return valid LocalDate or null if not.
     */
    public LocalDate returnFormattedLocalDate(String dateInput) {
        if (dateInput == null || dateInput.isBlank()) {
            return null;
        }
        for (Pattern pattern : DATE_PATTERNS) {
            Matcher matcher = pattern.matcher(dateInput);
            if (!matcher.matches()) continue;

            return parseDateFromMatcher(matcher);
        }
        return null;
    }


    /**
     * Returns a locale date object for the given the Matcher for that date
     *
     * @param matcher The Matcher to extract the date format from
     * @return {@link LocalDate} object
     */
    private LocalDate parseDateFromMatcher(Matcher matcher) {
        try {
            int day = Integer.parseInt(matcher.group(1));
            int month = Integer.parseInt(matcher.group(2));
            int year = Integer.parseInt(matcher.group(3));

            if (!isValidYear(year)) return null;
            if (year < 100) year += 2000;

            return LocalDate.of(year, month, day);
        } catch (DateTimeException | IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Returns true if the year is a valid year
     *
     * @param year integer year to validate
     * @return true if the year is >= 1000
     */
    private boolean isValidYear(int year) {
        return !(year <= 0 || (year >= 100 && year < 1000));
    }

    /**
     * Adds tag already in the tag database to a job
     *
     * @param tag tag that is being added to job
     * @param job job that the tag is being added to
     */

    public void addTagToJob(Tag tag, Job job) {
        job.addTag(tag);
        jobRepository.save(job);
    }

    /**
     * Finds a job connected to a Job posting with a specified ID
     *
     * @param jobPostingId The ID of the job posting
     * @return The job posting connected to this Job if it exists, otherwise an empty Optional.
     */
    public Optional<Job> getJobByJobPostingId(Long jobPostingId) {
        return jobRepository.findJobByJobPostingId(jobPostingId);
    }

    /**
     * Finds and retrieves all jobs that have associated notifications for a specific user.
     *
     * @param userId the ID of the user for whom the jobs with notifications are to be retrieved
     * @return a list of jobs that have notifications for the given user
     */
    public List<Job> findAllJobsWithNotificationsForUser(Long userId) {
        return jobRepository.findAllJobsWithNotificationsForUser(userId);
    }

    /**
     * Finds and retrieves all posted jobs for that record
     *
     * @param recordId the ID of the record that we are finding the posted jobs for
     * @param pageNo   page number
     * @param pageSize the amount of records on each page
     * @return A page of posted jobs for that record
     */
    public Page<Job> getPostedJobsPaged(Long recordId, int pageNo, int pageSize) {
        Pageable pageable = PageRequest.of(pageNo, pageSize);
        return jobRepository.findPostedJobs(recordId, pageable);
    }
}
