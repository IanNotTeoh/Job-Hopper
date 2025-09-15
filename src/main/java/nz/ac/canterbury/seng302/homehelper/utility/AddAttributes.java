package nz.ac.canterbury.seng302.homehelper.utility;

import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.NotificationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class AddAttributes {

    public static final String JOB_DATE = "jobDate";
    public static final String ROOMS = "rooms";

    /**
     * Empty constructor to prevent the compiler from creating one
     */
    private AddAttributes() {

    }

    /**
     * Sets the firstName, lastName, email
     *
     * @param firstName the first name
     * @param lastName  the entered last name
     * @param email     the entered email
     * @param model     representation of relevant registration values set to parameters
     */
    public static void addUserFields(Model model, String firstName, String lastName, String email) {
        model.addAttribute("firstName", firstName);
        model.addAttribute("lastName", lastName);
        model.addAttribute("email", email);
    }

    /**
     * Sets password and retype password
     *
     * @param password   the password
     * @param rePassword the retype password
     * @param model      representation of relevant registration values set to parameters
     */
    public static void addPasswordAndRePasswordAttribute(String password, String rePassword, Model model) {
        model.addAttribute("password", password);
        model.addAttribute("rePassword", rePassword);
    }

    /**
     * @param streetAddress the street address
     * @param suburb        the suburb
     * @param city          the city
     * @param postcode      the postcode
     * @param country       the country
     * @param model         representation of relevant registration values set to parameters
     */
    public static void addLocationAttributes(String streetAddress, String suburb, String city, String postcode, String country, Model model) {
        model.addAttribute("streetAddress", streetAddress);
        model.addAttribute("suburb", suburb);
        model.addAttribute("city", city);
        model.addAttribute("postcode", postcode);
        model.addAttribute("country", country);
    }

    /**
     * Add attributes to the model for the location of a job
     *
     * @param suburb the suburb
     * @param city   the city
     * @param model  representation of relevant registration values set to parameters
     */
    public static void addJobLocationAttributes(String suburb, String city, Model model) {
        model.addAttribute("suburb", suburb);
        model.addAttribute("city", city);
    }

    /**
     * Adds error messages as attributes to the provided model.
     *
     * @param model  the Spring MVC Model to which error attributes are added
     * @param errors a map containing field names as keys and their respective error messages as values
     */
    public static void addErrorFields(Model model, Map<String, String> errors) {
        for (Map.Entry<String, String> entry : errors.entrySet()) {
            String errorAttribute = entry.getKey();
            String errorMessage = entry.getValue();
            model.addAttribute(errorAttribute, errorMessage);
        }
    }

    /**
     * Adds error messages to the provided RedirectAttributes as flash attributes, allowing them
     * to be displayed during redirection of a web request.
     *
     * @param redirectAttributes the RedirectAttributes object to which error messages are added
     * @param errors             a map containing error attributes as keys and their corresponding
     *                           error messages as values
     */
    public static void addErrorFields(RedirectAttributes redirectAttributes, Map<String, String> errors) {
        for (Map.Entry<String, String> entry : errors.entrySet()) {
            redirectAttributes.addFlashAttribute(entry.getKey(), entry.getValue());
        }
    }


    /**
     * Sets the error message from e, and adds user input to html to retain input fields
     *
     * @param model       (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @param userId      int user id
     * @param name        string name of the renovation record
     * @param description string description of the renovation record
     * @param rooms       List of string room names
     */
    public static void rePopulateRenovationFormFields(Model model,
                                                      Integer userId,
                                                      String name,
                                                      String description,
                                                      List<Object> rooms) {
        model.addAttribute("name", name.trim());
        model.addAttribute("description", description.trim());
        model.addAttribute("userId", userId);
        model.addAttribute(ROOMS, rooms);
    }

    /**
     * Adds renovation attributes to the given html model, for already existing renovations
     *
     * @param model            (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @param renovationRecord to display on the html page
     * @param userId           the id if the signed-in user
     */
    public static void rePopulateExistingRenovationFormFields(Model model, RenovationRecord renovationRecord, Integer userId) {
        model.addAttribute("name", renovationRecord.getName());
        model.addAttribute("description", renovationRecord.getDescription());
        model.addAttribute(ROOMS, renovationRecord.getRooms());
        model.addAttribute("userId", userId);
        model.addAttribute("recordId", renovationRecord.getRenovationId());
    }

    /**
     * Populates the model with the user’s input so that form fields retain their values
     * after validation errors.
     *
     * @param model               the Spring MVC Model to which attributes are added
     * @param jobName             the name of the job entered by the user
     * @param jobDescription      the description of the job entered by the user
     * @param allRooms            all rooms in the renovation
     * @param selectedJobRoomsIds the list of room names selected for this job
     * @param date                the date chosen by the user for the renovation job
     */
    public static void addJobModelAttributes(Model model, String jobName,
                                             String jobDescription, List<Room> allRooms,
                                             List<Long> selectedJobRoomsIds, String date) {
        model.addAttribute("jobName", jobName);
        model.addAttribute("jobDescription", jobDescription);
        model.addAttribute(ROOMS, allRooms);

        if (selectedJobRoomsIds == null) {
            selectedJobRoomsIds = new ArrayList<>();
        }
        model.addAttribute("jobRoomsIds", selectedJobRoomsIds);

        if (date == null) {
            date = "";
        }
        model.addAttribute(JOB_DATE, date);
    }

    /**
     * Populates the Spring MVC model with attributes required for displaying the job details page.
     *
     * @param model       the Spring MVC {@link Model} to which attributes are added
     * @param jobService  the {@link JobService} used to retrieve job-related data such as image paths
     * @param userService the {@link UserService} used to fetch the owner's profile image path
     * @param displayJob  an {@link Optional} containing the {@link Job} to be displayed
     * @param jobId       the ID of the job being displayed, used for fetching associated data
     */
    public static void addJobDetailsAttributes(Model model, JobService jobService, UserService userService,
                                               JobPostingService jobPostingService, Job displayJob, Long jobId,
                                               Long userId) {
        List<String> images = jobService.getJobImagePaths(jobId);
        if (images == null || images.isEmpty()) {
            images = List.of("/images/default_job.png");
        }
        UserProfile displayUser = displayJob.getRenovationRecord().getUserProfile();
        JobPosting potentialJobPosting = jobPostingService.getJobPostingByJobId(jobId).orElse(null);
        if (potentialJobPosting != null) {
            boolean workersFull = potentialJobPosting.getJobWorkers().size() >= potentialJobPosting.getRequestedPeople();
            model.addAttribute("jobPoints", potentialJobPosting.getPointValue());
            model.addAttribute("workersNeeded", potentialJobPosting.getRequestedPeople() - potentialJobPosting.getJobWorkers().size());
            model.addAttribute("workersFull", workersFull);
            if (userId != null) {
                boolean userAccepted = potentialJobPosting.getJobWorkers().stream()
                        .anyMatch(worker -> worker.getUid().equals(userId));
                model.addAttribute("userAccepted", userAccepted);
            }
        }
        model.addAttribute("isPosted", jobPostingService.isJobPosted(jobId));
        model.addAttribute("images", images);
        model.addAttribute("recordId", displayJob.getRenovationRecord().getRenovationId());
        model.addAttribute("ownerFirstName", displayUser.getFirstName());
        model.addAttribute("ownerLastName", displayUser.getLastName());
        model.addAttribute("ownerId", displayUser.getUid());
        model.addAttribute("iconClass", displayJob.getIconClass());
        model.addAttribute("job", displayJob);
        model.addAttribute("ownerProfileImage", userService.getUserProfilePicPath(displayUser));
        model.addAttribute("tags", displayJob.getTags());
        model.addAttribute("isCompleted", displayJob.getCompleted());
    }

    /**
     * Add the model attributes for the jobs that are pageable on the browse page
     *
     * @param model       the Spring MVC {@link Model} to which attributes are added
     * @param allJobs     to display on the page
     * @param jobPicPaths the image file paths of the job images
     */
    public static void addBrowseJobsAttributes(Model model, Page<JobPosting> allJobs, Map<Long, List<String>> jobPicPaths, String searchString) {
        model.addAttribute("allJobPostings", allJobs);
        model.addAttribute("allJobPicPaths", jobPicPaths);
        model.addAttribute("pageNo", allJobs.getNumber());
        model.addAttribute("pageSize", allJobs.getSize());
        model.addAttribute("totalNumPages", allJobs.getTotalPages());
        model.addAttribute("maxPage", allJobs.getTotalPages() - 1);
        model.addAttribute("searchString", searchString);
    }

    /**
     * Adds attributes related to notifications and job picture paths to the given model.
     *
     * @param model               the Spring MVC Model to which attributes are added
     * @param userId              the ID of the user whose notifications are being retrieved
     * @param notificationService the NotificationService used to fetch notifications for the user
     * @param jobPicPaths         a map of job IDs to lists of image file paths, representing job pictures
     */
    public static void addNotificationPageAttributes(Model model, Long userId, NotificationService notificationService, Map<Long, List<String>> jobPicPaths) {
        model.addAttribute("userId", userId);
        model.addAttribute("allJobPicPaths", jobPicPaths);
        model.addAttribute("notificationsToday", notificationService.getTodayNotificationByUserId(userId));
        model.addAttribute("notificationsYesterday", notificationService.getYesterdayNotificationByUserId(userId));
        model.addAttribute("notificationsOlder", notificationService.getOlderNotificationByUserId(userId));
        model.addAttribute("notificationCount", notificationService.getUnreadNotificationCountByUserId(userId));
    }

    /**
     * Adds attributes related to a notification and associated job picture paths to the given model.
     *
     * @param model           the Spring MVC Model to which attributes are added
     * @param newNotification the Notification object containing data to populate the model
     * @param jobPicPaths     a map of job IDs to lists of image file paths, representing job pictures
     */
    public static void addNotificationComponentAttributes(Model model, Notification newNotification, Map<Long, List<String>> jobPicPaths) {
        model.addAttribute("allJobPicPaths", jobPicPaths);
        model.addAttribute("notification", newNotification);
        model.addAttribute("job", newNotification.getJobPosting().getAssociatedJob());
    }
}