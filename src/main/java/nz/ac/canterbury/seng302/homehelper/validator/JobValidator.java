package nz.ac.canterbury.seng302.homehelper.validator;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.exceptions.RateLimitExceededException;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.ProfanityService;
import nz.ac.canterbury.seng302.homehelper.utility.InputNormalisation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;

@Service
public class JobValidator {
    /**
     * Regex for job name, reno name and room name
     */
    private static final String REGEX_PATTERN_FOR_NAME = "^[\\p{L}\\p{M}\\p{Lo}\\p{N}\\s'’་།\\-–་,.]+$";
    /**
     * Defines the max number of tags a job can have
     */
    private static final int MAX_TAG_PER_JOB = 5;
    /**
     * Defines the min number of points and workers a posted job can have
     */
    private static final int MIN_NUMBER_POINT_AND_WORKERS = 1;
    /**
     * Defines the max number of points and workers a posted job can have
     */
    private static final int MAX_NUMBER_POINT_AND_WORKERS = 100;
    /**
     * Defines the max length of tag name character limit
     */
    private static final int MAX_TAG_NAME_LENGTH = 35;
    private static final int MAX_MESSAGE_LENGTH = 150;
    private final ProfanityService profanityService;
    private final JobService jobService;
    private final JobPostingService jobPostingService;
    private final LocationValidator locationValidator;

    @Autowired
    public JobValidator(JobService jobService, ProfanityService profanityService, JobPostingService jobPostingService) {
        this.jobService = jobService;
        this.profanityService = profanityService;
        this.jobPostingService = jobPostingService;
        this.locationValidator = new LocationValidator();
    }

    /**
     * adds errorAttribute: errorMessage entries to the map of errors
     * if an entry for an errorAttribute already exist, add the new error message as a newline
     * to the entry
     *
     * @param errors         map of errors
     * @param errorAttribute the errorAttribute
     * @param errorMessage   the errorMessage to be added
     */

    private static void addErrorsToMap(Map<String, String> errors, String errorAttribute, String errorMessage) {
        if (errors.containsKey(errorAttribute)) {
            errors.put(errorAttribute, errors.get(errorAttribute) + "<br>" + errorMessage);
        } else {
            errors.put(errorAttribute, errorMessage);
        }
    }

    /**
     * Validates the job input fields: name, description, and date.
     * Adds appropriate error messages to the returned HashMap if any validation fails.
     *
     * @param jobName        the renovation job name to validate
     * @param jobDescription the renovation description to validate
     * @param date           the job date to validate; must be in the future and correctly formatted
     * @return HashMap<String, String> of errors; if there are no errors, returns an empty HashMap
     */
    public Map<String, String> validateJob(String jobName, String jobDescription, String date) {
        HashMap<String, String> errors = new HashMap<>();
        validateJobName(jobName, errors);

        checkJobDescription(jobDescription, errors);
        if (date != null && !date.isBlank()) {
            validateDate(date, errors);
        }
        return errors;
    }

    /**
     * Checks that the input date is valid, in the correct format, and in the future
     *
     * @param dateInput the date input from the user on the job add or edit form
     * @param errors    Map<String, String> of errors
     */
    public void validateDate(String dateInput, Map<String, String> errors) {
        LocalDate validatedLocalDate = jobService.returnFormattedLocalDate(dateInput);
        if (validatedLocalDate == null) {
            addErrorsToMap(errors, RENOVATION_JOB_DATE_ERROR_ATTRIBUTE, INVALID_DATE_FORMAT);
        } else if (validatedLocalDate.isBefore(LocalDate.now())) {
            addErrorsToMap(errors, RENOVATION_JOB_DATE_ERROR_ATTRIBUTE, DATE_IN_PAST_ERROR);
        }
    }

    /**
     * Checks that the input date is valid for job posting, in the correct format, and in the future
     *
     * @param dateInput the date input from the user on the job post form
     * @param errors    Map<String, String> of errors
     */
    public void validateJobPostDate(String dateInput, Map<String, String> errors) {
        if(dateInput == null || dateInput.isBlank()) {
            return;
        }
        LocalDate validatedLocalDate = jobService.returnFormattedLocalDate(dateInput);
        if(validatedLocalDate == null) {
            addErrorsToMap(errors, RENOVATION_JOB_DATE_ERROR_ATTRIBUTE, INVALID_DATE_FORMAT);
        }
        else if (validatedLocalDate.isBefore(LocalDate.now())) {
            addErrorsToMap(errors, RENOVATION_JOB_DATE_ERROR_ATTRIBUTE, DATE_IN_PAST_ERROR);
        }
    }

    /**
     * Validates that the provided renovation job description does not exceed the length limit of 512 characters.
     * This method delegates the actual validation to a helper method that checks the character count using grapheme clusters
     * and adds an error to the map if the description is too long.
     *
     * @param renovationJobDescription the text description of the renovation job to validate
     * @param errors                   the map to which a validation message will be added if the description exceeds the length limit
     */
    public void checkJobDescription(String renovationJobDescription, Map<String, String> errors) {
        validateJobDescription(renovationJobDescription, errors);
        InputNormalisation.checkTextLengthLimit(renovationJobDescription, errors, JOB_DESCRIPTION_ERROR_ATTRIBUTE, INVALID_JOB_DESCRIPTION_LENGTH, 512);
    }

    /**
     * validates job name string to make sure no empty white space, and no non--alphanumeric characters
     *
     * @param jobName the given string to run validation on
     * @param errors  Map<String, String> of errors
     */
    public void validateJobName(String jobName, Map<String, String> errors) {
        if (!Pattern.compile(REGEX_PATTERN_FOR_NAME).matcher(jobName).matches() || jobName.trim().isEmpty()) {
            addErrorsToMap(errors, JOB_NAME_ERROR_ATTRIBUTE, INVALID_JOB_NAME_FORMAT);
        }
        InputNormalisation.checkTextLengthLimit(jobName, errors, JOB_NAME_ERROR_ATTRIBUTE, INVALID_JOB_NAME_LENGTH, 55);
    }

    /**
     * Validates job description to make sure it isn't empty
     *
     * @param jobDescription the given string to run validation on
     * @param errors         Map<String, String> of errors
     */
    public void validateJobDescription(String jobDescription, Map<String, String> errors) {
        if (jobDescription.trim().isEmpty()) {
            addErrorsToMap(errors, JOB_DESCRIPTION_ERROR_ATTRIBUTE, JOB_DESCRIPTION_EMPTY);
        }
    }

    /**
     * Validates tag name by making sure it contains a letter
     * and validates if exceeding 5 tags per job
     * and validates length of tag name <= 35 characters
     *
     * @param tag the tag being validated
     * @param job the job of the tag to validate
     */
    public Map<String, String> validateTag(Tag tag, Job job) {
        Map<String, String> errors = new HashMap<>();
        if (!tag.getName().matches(".*\\p{L}.*")) {
            addErrorsToMap(errors, TAG_ERROR_ATTRIBUTE, NO_CHARACTERS_ERROR);
        }
        if (job.getTags().size() >= MAX_TAG_PER_JOB) {
            addErrorsToMap(errors, TAG_ERROR_ATTRIBUTE, MAX_ASSIGNED_TAGS_EXCEEDED);
        }
        InputNormalisation.checkTextLengthLimit(tag.getName(), errors, TAG_ERROR_ATTRIBUTE, INVALID_TAG_NAME_LENGTH, MAX_TAG_NAME_LENGTH);

        if (errors.isEmpty()) {
            try {
                if (profanityService.containsProfanity(tag.getName())) {
                    addErrorsToMap(errors, TAG_ERROR_ATTRIBUTE, CONTAINS_PROFANITY);
                }
            } catch (RateLimitExceededException e) {
                addErrorsToMap(errors,
                        TAG_ERROR_ATTRIBUTE,
                        "Profanity-check rate limit reached; please try again in a moment.");
            }
        }
        return errors;
    }

    /**
     * Validates a job application message to ensure it meets the required constraints.
     * <p>
     * This method checks if the provided application message complies with the maximum
     * length defined for job applications. If the validation fails, an error entry is added
     * to the returned map, where the key is a descriptive field identifier and the value
     * is the corresponding error message.
     *
     * <p>Validation performed:
     * <ul>
     *     <li>Checks the message length against {@code MAX_MESSAGE_LENGTH}</li>
     * </ul>
     *
     * @param messageApplication the application message submitted by the user (may be empty or null)
     * @return a map of validation errors; empty if no errors are found
     */
    public Map<String, String> validateApplication(String messageApplication) {
        HashMap<String, String> errors = new HashMap<>();
        InputNormalisation.checkTextLengthLimit(messageApplication, errors, JOB_APPLICATION_MESSAGE_ERROR, INVALID_JOB_APPLICATION_MESSAGE_LENGTH, MAX_MESSAGE_LENGTH);
        return errors;
    }


    /**
     * Validates if the number of accepted applicants for a job posting exceeds the requested limit.
     *
     * @param jobPostingId the ID of the job posting.
     * @return a map of error messages if the limit is met or exceeded. It's empty otherwise.
     */
    public Map<String, String> validateNumApplicantsAccepted(Long jobPostingId) {
        HashMap<String, String> errors = new HashMap<>();
        Optional<JobPosting> posting = jobPostingService.getJobPostingById(jobPostingId);
        if (posting.isPresent() && posting.get().getJobWorkers().size() >= posting.get().getRequestedPeople()) {
            addErrorsToMap(errors, PEOPLE_ACCEPTED_ERROR_ATTRIBUTE, MAX_NUM_PEOPLE_FOR_JOB_MET_ERROR);
        }
        return errors;
    }

    /**
     * Just a helper method to allow the controller to access the addErrorsToMap
     *
     * @param errors         map of errors
     * @param errorAttribute the errorAttribute
     * @param errorMessage   the errorMessage to be added
     */
    public void addGenericErrorsToMap(Map<String, String> errors, String errorAttribute, String errorMessage) {
        addErrorsToMap(errors, errorAttribute, errorMessage);
    }

    /**
     * Validates a job posting form: location, points per worker, number of workers, date
     * and whether the user has enough points. Returns a map of validation errors.
     *
     * @param jobPoints  points to pay per worker (string)
     * @param numWorkers number of workers requested (string)
     * @param suburb     job suburb
     * @param city       job city
     * @param userPoint  user's available points balance
     * @param date       due date of job
     * @return a map of field keys to error messages (empty if valid)
     */
    public Map<String, String> validateJobPost(String jobPoints,
                                               String numWorkers,
                                               String suburb, String city,
                                               BigDecimal userPoint, String date) {
        HashMap<String, String> errors = new HashMap<>();
        locationValidator.validFormatJobLocation(suburb, city, errors);
        validateJobPoints(jobPoints, errors);
        validateNumWorkers(numWorkers, errors);
        validateUserHasEnoughPoints(jobPoints, numWorkers, errors, userPoint);
        validateJobPostDate(date, errors);
        return errors;
    }

    /**
     * Validates the points-per-worker value.
     * Adds an error if the value is empty, non-numeric, or not in [1, 100].
     *
     * @param pointsStr points per worker (string)
     * @param errors    map to collect validation errors
     */
    private void validateJobPoints(String pointsStr, Map<String, String> errors) {
        if (pointsStr == null || pointsStr.isEmpty()) {
            addErrorsToMap(errors, JOB_POINTS_ERROR_ATTRIBUTE, POINTS_EMPTY_ERROR);
            return;
        }

        if (!pointsStr.matches("\\d+")) {
            addErrorsToMap(errors, JOB_POINTS_ERROR_ATTRIBUTE, INVALID_POINTS_FORMAT);
            return;
        }
        try {
            int points = Integer.parseInt(pointsStr);
            if (points < MIN_NUMBER_POINT_AND_WORKERS || points > MAX_NUMBER_POINT_AND_WORKERS) {
                addErrorsToMap(errors, JOB_POINTS_ERROR_ATTRIBUTE, POINTS_OUT_OF_BOUNDS);
            }
        } catch (NumberFormatException e) {
            addErrorsToMap(errors, JOB_POINTS_ERROR_ATTRIBUTE, POINTS_OUT_OF_BOUNDS);
        }
    }

    /**
     * Helper method to check if the user has enough point to pay the workers
     * <p>This check is only performed if {@code jobPoints} and {@code numWorkers}
     * have already passed their own validations (i.e., no entries exist in
     * {@code errors} for {@code JOB_POINTS_ERROR_ATTRIBUTE} or
     * {@code JOB_NUM_WORKERS_ERROR_ATTRIBUTE}).</p>
     *
     * <p>If the computed total cost {@code (jobPoints × numWorkers)} exceeds
     * {@code userPoints}, an error is added to {@code errors} under
     * {@code JOB_POINTS_ERROR_ATTRIBUTE} with the message
     * {@code INSUFFICIENT_POINTS_ERROR}.
     * If and error is present on the error list related
     * </p>
     *
     * @param jobPoints  points to pay per worker, as a numeric string (e.g. {@code "10"})
     * @param numWorkers number of workers requested, as a numeric string (e.g. {@code "3"})
     * @param errors     mutable map to collect validation errors; this method may add entries
     * @param userPoints the user's available points balance (must be non-null)
     */
    public void validateUserHasEnoughPoints(String jobPoints,
                                            String numWorkers,
                                            Map<String, String> errors,
                                            BigDecimal userPoints) {
        if (!errors.containsKey(JOB_POINTS_ERROR_ATTRIBUTE)
                && !errors.containsKey(JOB_NUM_WORKERS_ERROR_ATTRIBUTE)) {

            BigDecimal pointsPerWorker = new BigDecimal(jobPoints).setScale(2, RoundingMode.FLOOR);
            BigDecimal workers = new BigDecimal(numWorkers);
            BigDecimal totalSpendForJob = pointsPerWorker.multiply(workers);
            if (totalSpendForJob.compareTo(userPoints) > 0) {
                addErrorsToMap(errors, JOB_POINTS_ERROR_ATTRIBUTE, INSUFFICIENT_POINTS_ERROR);
            }
        }
    }

    /**
     * Validates the number of workers.
     * Adds an error if the value is empty, non-numeric, or not in [1, 100].
     *
     * @param numWorkersStr number of workers (string)
     * @param errors        map to collect validation errors
     */
    private void validateNumWorkers(String numWorkersStr, Map<String, String> errors) {
        if (numWorkersStr == null || numWorkersStr.isEmpty()) {
            addErrorsToMap(errors, JOB_NUM_WORKERS_ERROR_ATTRIBUTE, NUM_WORKERS_EMPTY_ERROR);
            return;
        }

        if (!numWorkersStr.matches("\\d+")) {
            addErrorsToMap(errors, JOB_NUM_WORKERS_ERROR_ATTRIBUTE, INVALID_NUM_PEOPLE_FORMAT);
            return;
        }
        try {
            int numberWorkers = Integer.parseInt(numWorkersStr);
            if (numberWorkers < MIN_NUMBER_POINT_AND_WORKERS || numberWorkers > MAX_NUMBER_POINT_AND_WORKERS) {
                addErrorsToMap(errors, JOB_NUM_WORKERS_ERROR_ATTRIBUTE, NUM_WORKERS_OUT_OF_BOUNDS);
            }
        } catch (NumberFormatException e) {
            addErrorsToMap(errors, JOB_NUM_WORKERS_ERROR_ATTRIBUTE, NUM_WORKERS_OUT_OF_BOUNDS);
        }
    }
}
