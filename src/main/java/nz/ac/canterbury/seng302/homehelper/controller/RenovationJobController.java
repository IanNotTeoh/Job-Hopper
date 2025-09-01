package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.persistence.EntityNotFoundException;
import nz.ac.canterbury.seng302.homehelper.dto.JobApplicationDTO;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.service.*;
import nz.ac.canterbury.seng302.homehelper.validator.FileUploadValidator;
import nz.ac.canterbury.seng302.homehelper.validator.JobValidator;
import nz.ac.canterbury.seng302.homehelper.validator.LocationValidator;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static nz.ac.canterbury.seng302.homehelper.controller.RenovationRecordController.*;
import static nz.ac.canterbury.seng302.homehelper.utility.AddAttributes.*;
import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;

@Controller
public class RenovationJobController {
    public static final String REDIRECT_LOGIN = "redirect:/login";
    public static final String GET_LOGIN = "GET /login";
    public static final String REDIRECT_RENOVATION = "redirect:/renovation/";
    public static final String HAS_LOCATION_ERROR = "hasLocationError";
    public static final String USER_OWNS_JOB = "userOwnsJob";
    private static final String REDIRECT_REDIRECT_ALL_RENOVATIONS = "redirect:/redirect-all-renovations";
    private static final String REDIRECT_HOME = "redirect:/";
    private static final String REDIRECT_MAIN = "redirect:/main";
    private final SessionValidator sessionValidator;
    private final FileUploadService fileUploadService;
    private final FileUploadValidator fileUploadValidator;
    private final RenovationService renovationService;
    private final JobService jobService;
    private final LocationService locationService;
    private final LocationValidator locationValidator;
    private final JobValidator jobValidator;
    private final UserService userService;
    private final JobPostingService jobPostingService;
    private final JobApplicationService jobApplicationService;
    private final SubscriptionService subscriptionService;
    private final NotificationService notificationService;
    private final PointsService pointsService;
    private final SendEmailService sendEmailService;
    Logger logger = LoggerFactory.getLogger(RenovationJobController.class);

    @Autowired
    RenovationJobController(SessionValidator sessionValidator,
                            RenovationService renovationService,
                            JobService jobService,
                            FileUploadService fileUploadService,
                            FileUploadValidator fileUploadValidator,
                            UserService userService,
                            JobValidator jobValidator,
                            LocationService locationService,
                            LocationValidator locationValidator,
                            JobPostingService jobPostingService,
                            JobApplicationService jobApplicationService,
                            NotificationService notificationService,
                            SubscriptionService subscriptionService,
                            PointsService pointsService, SendEmailService sendEmailService) {
        this.sessionValidator = sessionValidator;
        this.renovationService = renovationService;
        this.jobService = jobService;
        this.fileUploadService = fileUploadService;
        this.fileUploadValidator = fileUploadValidator;
        this.userService = userService;
        this.locationService = locationService;
        this.locationValidator = locationValidator;
        this.jobPostingService = jobPostingService;
        this.jobValidator = jobValidator;
        this.jobApplicationService = jobApplicationService;
        this.notificationService = notificationService;
        this.subscriptionService = subscriptionService;
        this.pointsService = pointsService;
        this.sendEmailService = sendEmailService;
    }

    private static boolean isJobImagesUploaded(List<MultipartFile> jobImages) {
        return jobImages != null && jobImages.stream().anyMatch(image -> !image.isEmpty());
    }

    private static boolean keepPreExistingFiles(String keptFileName, String existingPath, List<String> finalImages) {
        String existingFileName = Paths.get(existingPath).getFileName().toString();
        if (existingFileName.equals(keptFileName)) {
            finalImages.add(existingPath);
            return true;
        }
        return false;
    }

    /**
     * Used in the job posting form. It will lock the form for location if the job already has one and date if in the future.
     *
     * @param model the Model object for post job
     * @param job   The job currently being posted
     */
    private static void prepopulateAndLockJobPostLocationAndDateForm(Model model, Job job) {
        if (job.getLocation() != null) {
            model.addAttribute("suburb", job.getLocation().getSuburb());
            model.addAttribute("city", job.getLocation().getCity());
            model.addAttribute("editable", false);
        } else {
            model.addAttribute("editable", true);
        }

        boolean editableDate = (job.getDueDate() == null || !job.getDueDate().isAfter(LocalDate.now()));
        model.addAttribute("editableDate", editableDate);

        if (job.getDueDate() != null) {
            model.addAttribute("jobDate", job.getDueDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }
    }

    /**
     * Adds the model attributes needed for "back to search result" logic.
     * This helper function is reused from the RenovationRecordController.
     *
     * @param browsePageNo   page number of the search result to return to
     * @param browsePageSize page size of the search result size
     * @param model          model
     * @param fromSearchPage boolean to determine if the record is from a search on the main page
     * @param searchString   the search string to re-enter to the main page posting search
     */
    private static void addFromSearchPageAttributes(Integer browsePageNo, Integer browsePageSize, Model model, boolean fromSearchPage, String searchString) {
        model.addAttribute("fromSearch", fromSearchPage);
        model.addAttribute("browsePageNo", browsePageNo);
        model.addAttribute("browsePageSize", browsePageSize);
        model.addAttribute("searchString", searchString);
    }

    /**
     * Displays and populates data for adding renovation job page
     *
     * @param userId   the id of the logged-in user
     * @param recordId the record id of the renovation record
     * @param model    (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the next HTML page to load
     */
    @GetMapping("/renovation/{id}/job/new/{recordId}")
    public String displayNewJob(@PathVariable("id") Long userId,
                                @PathVariable("recordId") Long recordId,
                                @RequestParam(value = "jobRooms", required
                                        = false) List<Room> selectedRoomIds,
                                Model model) {
        logger.info("GET /renovation/{id}/job/new/{recordId}");

        String redirect = checkAuthenticatedUserWithRecordId(userId, recordId);
        if (redirect != null) return redirect;
        Optional<RenovationRecord> displayRecord = renovationService.getOneRenovationRecord(recordId.intValue());
        if (displayRecord.isPresent()) {
            RenovationRecord renovationRecord = displayRecord.get();
            Location renoRecordLocation = renovationRecord.getLocation();
            if (renoRecordLocation != null) {
                addJobLocationAttributes(renoRecordLocation.getSuburb(), renoRecordLocation.getCity(), model);
            }
            rePopulateExistingRenovationFormFields(model, renovationRecord, userId.intValue());
            if (selectedRoomIds != null) {
                model.addAttribute("jobRooms", selectedRoomIds);
            }
            return "addJob";
        }
        return REDIRECT_REDIRECT_ALL_RENOVATIONS;
    }

    /**
     * Handles the submission of the "Add Renovation Job" form. It processes and displays
     * relevant data for creating a new job related to a specific renovation record.
     *
     * @param userId         the ID of the logged-in user
     * @param recordId       the ID of the renovation record to which the job is being added
     * @param jobName        the name of the new job
     * @param jobDescription a textual description of the job
     * @param jobRooms       the list of selected room names for this job (optional)
     * @param date           the date of the job, formatted as "dd/MM/yyyy" (optional)
     * @param model          the model used to pass attributes to the Thymeleaf view
     * @return the name of the HTML template (view) to render next
     */
    @PostMapping("/renovation/{id}/job/new/{recordId}")
    public String createNewJob(@PathVariable("id") Long userId,
                               @PathVariable("recordId") Long recordId,
                               @RequestParam String jobName,
                               @RequestParam String jobDescription,
                               @RequestParam(name = "jobRooms", required = false) List<Long> jobRooms,
                               @RequestParam(value = "jobDate", required = false)
                               @DateTimeFormat(pattern = "dd/MM/yyyy") String date,
                               @RequestParam(name = "suburb", required = false, defaultValue = "") String suburb,
                               @RequestParam(name = "city", required = false) String city,
                               @RequestParam(value = "jobImages", required = false) List<MultipartFile> jobImages,
                               Model model) {

        String redirect = checkAuthenticatedUserWithRecordId(userId, recordId);
        if (redirect != null) return redirect;
        Optional<RenovationRecord> recordToUpdate = this.renovationService.getOneRenovationRecord(recordId.intValue());

        if (recordToUpdate.isPresent()) {
            RenovationRecord renovationRecord = recordToUpdate.get();
            List<Room> allRooms = renovationService.getRoomsByRenovationId(renovationRecord.getRenovationId()).get();
            List<Room> selectedRooms = renovationService.getSelectedRooms(recordId, jobRooms);
            jobName = jobName.trim();
            jobDescription = jobDescription.trim();
            Map<String, String> errors = jobValidator.validateJob(jobName, jobDescription, date);
            boolean jobImagesUploaded = isJobImagesUploaded(jobImages);
            if (jobImagesUploaded) {
                fileUploadValidator.validateJobImage(jobImages, errors);
            }
            boolean shouldCheckJobLocation = locationValidator.shouldCheckJobLocation(suburb, city);
            if (shouldCheckJobLocation) {
                locationValidator.validFormatJobLocation(suburb, city, errors);
            }
            if (errors.isEmpty()) {
                try {
                    Job createdJob = jobService.createJob(jobName, jobDescription, selectedRooms, date, renovationRecord);
                    if (jobImagesUploaded) {
                        uploadAndAddJobImagesToCreatedJob(jobImages, createdJob);
                    }
                    updateJobLocation(createdJob, suburb, city, shouldCheckJobLocation, renovationRecord);
                    jobService.updateJob(createdJob);
                } catch (Exception e) {
                    logger.error(e.getMessage());
                }
                return REDIRECT_RENOVATION + userId + "/view/" + renovationRecord.getRenovationId();
            } else {
                addLocationErrorIfNeeded(model, errors);
                addJobLocationAttributes(suburb, city, model);
                addErrorFields(model, errors);
                rePopulateExistingRenovationFormFields(model, recordToUpdate.get(), userId.intValue());
                addJobModelAttributes(model, jobName, jobDescription, allRooms, jobRooms, date);
            }
        }
        return "addJob";
    }

    /**
     * Helper method to upload job images when creating a job.
     *
     * @param jobImages  List of image files to upload
     * @param createdJob the job to add the image to
     * @throws IOException when image uploading fails
     */
    private void uploadAndAddJobImagesToCreatedJob(List<MultipartFile> jobImages, Job createdJob) throws IOException {
        List<String> jobImagesFileNames = new ArrayList<>();
        for (MultipartFile image : jobImages) {
            jobImagesFileNames.add(fileUploadService.uploadJobImage(image, createdJob.getJobId()));
        }
        createdJob.setImageFilenames(jobImagesFileNames);
        jobService.updateJob(createdJob);
    }

    /**
     * Displays and populates data for the edit job page.
     *
     * @param recordId the id of the renovation record
     * @param userId   the id of the logged-in user
     * @param jobId    the id of the job for this renovation record
     * @param model    (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the next HTML page to load
     */
    @GetMapping("/renovation/{id}/job/edit/{recordId}/{jobId}")
    public String displayEditJob(@PathVariable int recordId,
                                 @PathVariable("id") Long userId,
                                 @PathVariable int jobId,
                                 Model model) {
        String redirect = checkAuthenticatedUserWithRecordId(userId, (long) recordId);
        if (redirect != null) return redirect;
        Optional<Job> displayJob = jobService.getOneJob((long) jobId);
        Optional<RenovationRecord> owningRecord = renovationService.getOneRenovationRecord(recordId);

        if (displayJob.isPresent() && owningRecord.isPresent()) {
            Job editJob = displayJob.get();
            RenovationRecord thisRecord = owningRecord.get();
            List<Room> allRooms = renovationService.getRoomsByRenovationId(thisRecord.getRenovationId()).get();
            List<Long> jobRooms = renovationService.getRoomIds((long) recordId, editJob.getRooms());
            Location jobLocation = editJob.getLocation();
            String localDate = null;

            if (editJob.getDueDate() != null) {
                localDate = editJob.getDueDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            }
            if (jobLocation != null) {
                addJobLocationAttributes(jobLocation.getSuburb(), jobLocation.getCity(), model);
            }
            addJobModelAttributes(model, editJob.getName(), editJob.getDescription(), allRooms, jobRooms, localDate);
            model.addAttribute("name", thisRecord.getName());
            return "editJob.html";
        }
        model.addAttribute("loggedIn", false);
        return REDIRECT_REDIRECT_ALL_RENOVATIONS;
    }

    /**
     * Handles the submission of the "Edit Renovation Job" form, processing and displaying
     * relevant data for editing an existing job specified by an ID.
     *
     * @param userId         The ID of the logged-in user
     * @param recordId       The ID of the renovation record to which the job belongs
     * @param jobId          The ID of the job that is being edited
     * @param jobName        The updated name of the job
     * @param jobDescription The updated textual description of the job
     * @param jobRooms       The updated list of selected room names for this job (optional)
     * @param date           The updated date of the job, formatted as "dd/MM/yyyy" (optional)
     * @param model          The model used to pass attributes to the Thymeleaf view
     * @return the name of the HTML template (view) to render next, either editJob.html if the submitted information was
     * invalid, or the view page for the job's associated renovation record.
     */
    @PostMapping("/renovation/{id}/job/edit/{recordId}/{jobId}")
    public String editJob(@PathVariable("id") Long userId,
                          @PathVariable("recordId") Long recordId,
                          @PathVariable Long jobId,
                          @RequestParam String jobName,
                          @RequestParam String jobDescription,
                          @RequestParam(name = "jobRooms", required = false) List<Long> jobRooms,
                          @RequestParam(value = "jobDate", required = false)
                          @DateTimeFormat(pattern = "dd/MM/yyyy") String date,
                          @RequestParam(name = "suburb", required = false, defaultValue = "") String suburb,
                          @RequestParam(name = "city", required = false) String city,
                          @RequestParam(value = "existingImages",
                                  required = false) List<String> existingImages,
                          @RequestParam(value = "jobImages", required = false) List<MultipartFile> jobImages,
                          Model model) {
        String redirect = checkAuthenticatedUserWithRecordId(userId, recordId);
        if (redirect != null) return redirect;

        Optional<RenovationRecord> recordToUpdate = this.renovationService.getOneRenovationRecord(recordId.intValue());
        Optional<Job> displayJob = jobService.getOneJob(jobId);

        boolean validIds = displayJob.isPresent() && recordToUpdate.isPresent();
        if (validIds) {
            Job editJob = displayJob.get();
            RenovationRecord renovationRecord = recordToUpdate.get();

            List<Room> allRooms = renovationService.getRoomsByRenovationId(renovationRecord.getRenovationId()).get();
            List<Room> selectedRooms = renovationService.getSelectedRooms(recordId, jobRooms);
            Map<String, String> errors = jobValidator.validateJob(jobName, jobDescription, date);
            if (editJob.getCompleted()) {
                jobValidator.addGenericErrorsToMap(errors, EDIT_JOB_GENERIC_ERROR_ATTRIBUTE, JOB_ALREADY_COMPLETED);
            }
            boolean shouldCheckJobLocation = locationValidator.shouldCheckJobLocation(suburb, city);
            if (shouldCheckJobLocation) {
                locationValidator.validFormatJobLocation(suburb, city, errors);
            } else {
                // here suburb and city are both null/empty, could be interpreted as deleting a location
                if (editJob.getJobPosting() != null) {
                    jobValidator.addGenericErrorsToMap(errors, EDIT_JOB_GENERIC_ERROR_ATTRIBUTE, JOB_POSTING_NEEDS_LOCATION);
                }
            }
            boolean jobImagesUploaded = isJobImagesUploaded(jobImages);
            existingImages = getExistingImagesAndValidate(existingImages, jobImages, jobImagesUploaded, errors);

            if (errors.isEmpty()) {
                try {
                    updateJobLocation(editJob, suburb, city, shouldCheckJobLocation, renovationRecord);
                    updateJobEntity(editJob, jobName.trim(), jobDescription.trim(), selectedRooms, date);
                    updateImages(existingImages, jobImages, editJob, jobImagesUploaded);
                    jobService.updateJob(editJob);
                } catch (Exception e) {
                    logger.error(e.getMessage());
                }
                return REDIRECT_RENOVATION + userId + "/job/" + jobId;
            } else {
                if (locationValidator.hasLocationErrors(errors.keySet())) {
                    model.addAttribute(HAS_LOCATION_ERROR, true);
                }
                addLocationErrorIfNeeded(model, errors);
                addJobLocationAttributes(suburb, city, model);
                addErrorFields(model, errors);
                rePopulateExistingRenovationFormFields(model, recordToUpdate.get(), userId.intValue());
                addJobModelAttributes(model, jobName.trim(), jobDescription.trim(), allRooms, jobRooms, date);
                model.addAttribute("jobId", jobId);
            }
        }
        return "editJob";
    }

    /**
     * Returns the existing images and validates job image edit
     *
     * @param existingImages    the job's pre-existing images
     * @param jobImages         the newly uploaded images for the job
     * @param jobImagesUploaded a boolean to see if jobImages is present
     * @param errors            error hashmap
     * @return existing images filenames
     */
    private List<String> getExistingImagesAndValidate(List<String> existingImages, List<MultipartFile> jobImages, boolean jobImagesUploaded, Map<String, String> errors) {
        if (jobImagesUploaded) {
            existingImages = checkExistingFile(existingImages);
            fileUploadValidator.validateJobImageEdit(jobImages, errors,
                    existingImages.size());
        }
        return existingImages;
    }

    /**
     * Checks to see if there is a location error to display, if so, adds the boolean to the model so that
     * the location dropdown is opened on reload
     *
     * @param model  Model, the Spring MVC model for pages that has the location dropdown
     * @param errors Map of errors to display on page refresh
     */
    private void addLocationErrorIfNeeded(Model model, Map<String, String> errors) {
        if (locationValidator.hasLocationErrors(errors.keySet())) {
            model.addAttribute(HAS_LOCATION_ERROR, true);
        }
    }

    /**
     * Redirect the user if they are not logged in or are not allowed to view this renovation
     *
     * @param userId   user id of the logged-in user
     * @param recordId renovation record id of the renovation in question
     * @return string of the redirect path, null if the user is authenticated
     */
    private String checkAuthenticatedUserWithRecordId(Long userId, Long recordId) {
        String redirect = checkUserIsLoggedIn(userId);
        if (redirect != null) {
            return redirect;
        }
        if (!sessionValidator.doesUserOwnThisRecord(userId, recordId)) {
            logger.info("GET /redirect-all-renovations");
            return REDIRECT_REDIRECT_ALL_RENOVATIONS;
        }
        return null;
    }

    /**
     * Checks to see if the user viewing the job is allowed to view in.
     * This checks to see if the user is logged in or not, as well if the user owns the job or not.
     * <p>
     * If the user isn't logged in, they are redirected to the login page. Else, they are redirected to home.
     *
     * @param userId userId
     * @param jobId  the id of the job
     * @return login/main page depending on the failed checks.
     */
    private String checkAuthenticatedUserWithJobId(Long userId, Long jobId, Model model) {
        String redirect = checkUserIsLoggedIn(userId);
        if (redirect != null) {
            return redirect;
        }
        boolean isPosted = isJobPosted(jobId);
        if (sessionValidator.doesUserOwnThisJob(userId, jobId)) {
            model.addAttribute(USER_OWNS_JOB, true);
            model.addAttribute("isPosted", isPosted);
        } else {
            model.addAttribute(USER_OWNS_JOB, false);
            if (!isPosted) {
                return REDIRECT_MAIN;
            }
        }
        return null;
    }

    /**
     * Checks to see if the user trying to post the job is allowed to post it.
     * This checks to see if the user is logged in or not, as well if the user owns the job or not.
     * <p>
     * If the user isn't logged in, they are redirected to the login page. Else, they are redirected to home.
     *
     * @param userId userId
     * @param jobId  the id of the job
     * @return login/main page depending on the failed checks.
     */
    private String checkAuthenticatedUserWithJobIdForPosting(Long userId, Long jobId) {
        if (!sessionValidator.isUserLoggedIn(userId)) {
            logger.info(GET_LOGIN);
            return REDIRECT_LOGIN;
        }
        if (!sessionValidator.doesUserOwnThisJob(userId, jobId)) {
            logger.info("GET /");
            return REDIRECT_HOME;
        }
        return null;
    }

    /**
     * Updates the icon of a renovation's job.
     *
     * @param jobId     the ID of the job
     * @param iconClass the CSS class representing the new icon for the job
     * @param recordId  the ID of the renovation record
     * @return ResponseEntity containing a status code and message:
     * 200 OK if the update is successful
     * 404 Not Found if the job is not found
     * 500 Internal Server Error for other unexpected errors
     */
    @PostMapping("/renovation/{id}/job/icon/update/{recordId}")
    @ResponseBody // this is used to return a plain text not a view
    public ResponseEntity<String> updateJobIcon(@RequestParam Long jobId,
                                                @RequestParam String iconClass,
                                                @PathVariable("id") Long id,
                                                @PathVariable("recordId") Long recordId) {
        try {
            jobService.updateIcon(jobId, iconClass);
            logger.info("POST /renovation/{id}/job/icon/update/{recordId}");
            return ResponseEntity.ok().body("OK");
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Job not found");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal server error");
        }
    }

    /**
     * Retrieves the image files associated with a given job ID, converts them into base64-encoded
     * data URLs, and returns them as a list of filename-dataUrl pairs.
     * This endpoint is typically used by the frontend to preview existing images for a job.
     *
     * @param jobId the ID of the job whose images are to be retrieved
     * @return a 200 OK response containing a list of maps with "filename" and "dataUrl" keys
     * @throws IOException if an I/O error occurs while reading image files
     */
    @GetMapping("/get-job-images")
    public ResponseEntity<List<Map<String, String>>> getJobImages(@RequestParam("jobId") Long jobId) throws IOException {

        List<File> imageFiles = jobService.getJobImageFiles(jobId);
        List<Map<String, String>> images = new ArrayList<>();

        for (File file : imageFiles) {
            byte[] fileBytes = Files.readAllBytes(file.toPath());
            String mimeType = Files.probeContentType(file.toPath());
            String base64 = Base64.getEncoder().encodeToString(fileBytes);
            String dataUrl = "data:" + mimeType + ";base64," + base64;
            images.add(Map.of(
                    "filename", file.getName(),
                    "dataUrl", dataUrl
            ));
        }
        return ResponseEntity.ok(images);
    }

    /**
     * Updates a Job entity in the database with the supplied information. Helper function.
     *
     * @param job         Job, The job to be updated.
     * @param name        String, The new name of the job.
     * @param description String, The new description of the job.
     * @param rooms       List<Room>, The jobs' new list of rooms.
     * @param date        String, The new date for the job.
     */
    private void updateJobEntity(Job job, String name, String description,
                                 List<Room> rooms, String date) {
        job.setName(name);
        job.setDescription(description);
        job.setRoomsList(rooms);
        job.setDate(jobService.returnFormattedLocalDate(date));

        jobService.updateJob(job);
    }

    /**
     * Retrieves and displays details for a specific renovation job
     *
     * @param userId          Long, the ID of the user attempting to view the job.
     * @param jobId           Long, the ID of the job to display.
     * @param selectedRoomIds List<Long>, optional list of room IDs selected in the UI (e.g., filters).
     * @param model           Model, the Spring MVC model to which attributes are added for rendering.
     * @return jobDetails page
     */
    @GetMapping("/renovation/{userId}/job/{jobId}")
    public String displayJobDetails(@PathVariable Long userId,
                                    @PathVariable Long jobId,
                                    @RequestParam(required = false) Integer browsePageNo,
                                    @RequestParam(required = false) Integer browsePageSize,
                                    @RequestParam(required = false, defaultValue = "") String searchString,
                                    @RequestParam(value = "jobRooms", required = false) List<Long> selectedRoomIds,
                                    @RequestParam(required = false) Long notificationId,
                                    Model model) {
        logger.info("GET /renovation/{}/job/{}", userId, jobId);
        String redirect = checkAuthenticatedUserWithJobId(userId, jobId, model);
        updateModelIfAuthUserIsApplicant(userId, jobId, model);
        if (redirect != null) return redirect;

        Optional<Job> displayJob = jobService.getOneJob((long) jobId.intValue());
        JobPosting jobPosting = jobPostingService.getJobPostingByJobId((long) jobId.intValue()).orElse(null);
        if (notificationId != null) {
            Optional<Notification> notification = notificationService.getNotificationById(notificationId);
            if (notification.isPresent()) {
                notification.get().setIsRead(true);
                notificationService.saveNotification(notification.get());
                model.addAttribute("notificationCount", notificationService.getUnreadNotificationCountByUserId(userId));
            }
        }
        if (jobPosting != null) {
            model.addAttribute("jobPoints", jobPosting.getPointValue());
            model.addAttribute("jobWorkers", jobPostingService.getJobWorkersDTO(jobPosting.getJobWorkers()));
            model.addAttribute("jobPostingId", jobPosting.getJobPostingId());
            if (sessionValidator.doesUserOwnThisJob(userId, jobId)) {
                List<JobApplicationDTO> jobApplicationDTOS = jobApplicationService.getJobApplicationDTOs(jobPosting.getJobApplications());
                jobApplicationDTOS = jobPostingService.convertJobApplicationDTOsToIds(jobApplicationDTOS, jobPosting);
                model.addAttribute("jobPostingApplicants", jobApplicationDTOS);
            }
        }
        boolean fromSearchPage = browsePageSize != null;

        if (displayJob.isPresent()) {
            Job job = displayJob.get();
            List<Room> allRooms = job.getRooms();
            String dueDate = (job.getDueDate() != null) ? job.getDueDate().format(DateTimeFormatter.ofPattern("d MMM uuuu", Locale.ENGLISH)) : "No Due Date";
            if (job.getLocation() != null) {
                Location jobLocation = job.getLocation();
                addJobLocationAttributes(jobLocation.getSuburb(), jobLocation.getCity(), model);
            }
            addJobModelAttributes(model, job.getName(), job.getDescription(), allRooms, selectedRoomIds, dueDate);
            addJobDetailsAttributes(model, jobService, userService, jobPostingService, job, jobId, userId);
            addFromSearchPageAttributes(browsePageNo, browsePageSize, model, fromSearchPage, searchString);
            return "jobDetails";
        }
        return REDIRECT_HOME;
    }

    /**
     * Updates the image list of the given job by combining the kept existing images and newly uploaded images.
     * <p>
     * This method performs two main tasks:
     * <li>It matches the filenames from keptImageFileNames with the full
     * paths stored in the job's existing image filenames. Matching images
     * are retained.</li>
     * <li>If includeNewImages is true, it uploads the new images using the
     * fileUploadService and appends the uploaded file paths to the final
     * image list.</li>
     * </ul>
     * The final result is saved into the job entity via job.setImageFilenames(...).
     *
     * @param keptImageFileNames List of filenames the user chose to keep (without full paths), submitted from the form.
     * @param newJobImages       List of newly uploaded image files from the form input.
     * @param job                The Job entity being updated.
     * @param includeNewImages   Flag indicating whether new images should be processed and added.
     * @throws IOException if an error occurs while uploading the new images.
     */

    private void updateImages(List<String> keptImageFileNames,
                              List<MultipartFile> newJobImages,
                              Job job,
                              boolean includeNewImages) throws IOException {

        List<String> finalImages = new ArrayList<>();
        boolean imagesAreKept = keptImageFileNames != null && !keptImageFileNames.isEmpty();
        if (imagesAreKept) {
            for (String keptFileName : keptImageFileNames) {
                for (String existingPath : job.getImageFilenames()) {
                    if (keepPreExistingFiles(keptFileName, existingPath, finalImages)) break;
                }
            }
        }
        boolean newImagesAdded = includeNewImages && newJobImages != null;
        if (newImagesAdded) {
            uploadAndAddNewImages(newJobImages, job, finalImages);
        }
        job.setImageFilenames(finalImages);
    }

    /**
     * Takes in a list of files and uploads them. After uploaded, adds the stored path to the list of paths
     * to be set for the job
     *
     * @param newJobImages list of files to upload
     * @param job          the job to upload the files to
     * @param finalImages  a list of file paths for files belonging to the job
     * @throws IOException when file upload fails
     */
    private void uploadAndAddNewImages(List<MultipartFile> newJobImages, Job job, List<String> finalImages) throws IOException {
        for (MultipartFile image : newJobImages) {
            if (!image.isEmpty()) {
                String storedPath = fileUploadService.uploadJobImage(image, job.getJobId());
                finalImages.add(storedPath);
            }
        }
    }

    /**
     * Checks if the provided list of existing image filenames is non-null and not empty.
     * If the list is valid, it is returned as-is. Otherwise, an empty list is returned.
     * This method ensures safe handling of potentially null or empty lists when processing
     * existing images submitted from the client side (e.g., in form submissions).
     *
     * @param existingImages the list of existing image filenames submitted from the form;
     *                       may be null or empty
     * @return the original list if non-null and non-empty, otherwise a new empty list
     */
    private List<String> checkExistingFile(List<String> existingImages) {
        if (existingImages != null && !existingImages.isEmpty()) {
            return existingImages;
        } else {
            return new ArrayList<>();
        }
    }

    /**
     * Checks whether the location fields on the form are empty - if not, then updates the relevant location
     * object and links it to that Job.
     *
     * @param job                 The job that is being added or edited with the current form
     * @param suburb              The input for the 'suburb' field on the form
     * @param city                The input for the 'city' field on the same form
     * @param shouldCheckLocation A boolean check for whether both suburb and city fields are empty - if so, this is true
     */
    private void updateJobLocation(Job job, String suburb, String city, boolean shouldCheckLocation,
                                   RenovationRecord renoRecord) {
        if (shouldCheckLocation) {
            Location location = locationService.updateOrAddJobLocationById(suburb, city, job.getJobId());
            job.setLocation(location);
            jobService.updateJob(job);
        } else {
            Location renoLocation = renoRecord.getLocation();
            if (renoLocation != null) {
                Location jobLocation = locationService.updateOrAddJobLocationById(
                        renoLocation.getSuburb(),
                        renoLocation.getCity(),
                        job.getJobId());
                job.setLocation(jobLocation);
                jobService.updateJob(job);
            } else {
                if (job.getLocation() != null) {
                    locationService.deleteLocationByLocationId(job.getLocation().getId());
                    job.setLocation(null);
                    jobService.updateJob(job);
                }
            }
        }
    }

    @GetMapping("/job/post/{userId}/{jobId}")
    public String getPostJobForm(@PathVariable Long userId, @PathVariable Long jobId, Model model) {
        logger.info("GET /job/post/{}/{}", userId, jobId);
        String redirect = checkAuthenticatedUserWithJobIdForPosting(userId, jobId);
        if (redirect != null) return redirect;

        Optional<Job> potentialJob = jobService.getOneJob(jobId);
        if (potentialJob.isEmpty() || jobPostingService.isJobPosted(jobId)) {
            return REDIRECT_HOME;
        }
        Job job = potentialJob.get();
        prepopulateAndLockJobPostLocationAndDateForm(model, job);
        model.addAttribute("job", job);
        List<String> images = jobService.getJobImagePaths(jobId);
        if (images == null || images.isEmpty()) {
            images = List.of("/images/default_job.png");
        }
        model.addAttribute("images", images);
        return "postJob"; // contains the job location form fragment
    }

    /**
     * Handles the HTTP POST request for posting a job associated with a specific user, record, and job ID.
     * Specifically, this method performs validation and prepares the model attributes, before passing them to
     * the confirmation modal in the following request.
     *
     * @param userId          the ID of the user posting the job
     * @param jobId           the ID of the job being posted
     * @param jobPoints       the points associated with the job
     * @param numWorkers      the number of workers required for the job
     * @param selectedRoomIds an optional list of room IDs included in the job
     * @param suburb          the optional suburb where the job is located, default value is an empty string
     * @param city            the city where the job is located
     * @param jobDate         the due date of the job
     * @param model           the Model object used to pass attributes to the view
     * @return the logical view name string
     */
    @PostMapping("/job/post/{userId}/{jobId}")
    public String checkJobPostingValidity(@PathVariable Long userId,
                                          @PathVariable Long jobId,
                                          @RequestParam(name = "jobPoints", required = false) String jobPoints,
                                          @RequestParam(name = "numWorkers", required = false) String numWorkers,
                                          @RequestParam(name = "jobRooms", required = false) List<Long> selectedRoomIds,
                                          @RequestParam(name = "suburb", required = false, defaultValue = "") String suburb,
                                          @RequestParam(name = "city", required = false) String city,
                                          @RequestParam(name = "jobDate", required = false) String jobDate,
                                          Model model) {

        logger.info("POST /job/post/{}/{}", userId, jobId);

        String redirect = checkAuthenticatedUserWithJobIdForPosting(userId, jobId);
        if (redirect != null) return redirect;

        Optional<Job> displayJob = jobService.getOneJob(jobId);
        if (displayJob.isEmpty() || jobPostingService.isJobPosted(jobId)) {
            return REDIRECT_HOME;
        }
        model.addAttribute(USER_OWNS_JOB, true);
        Job job = displayJob.get();

        Optional<UserProfile> jobOwner = userService.getUserById(userId);
        if (!jobOwner.isPresent()) {
            return REDIRECT_LOGIN;
        }
        Map<String, String> errors = jobValidator.validateJobPost(jobPoints, numWorkers,
                suburb, city, jobOwner.get().getPoints(), jobDate);
        if (errors.isEmpty()) {
            postJobActionShowConfirmation(true, model); //Show confirmation modal
        } else {
            if (locationValidator.hasLocationErrors(errors.keySet())) {
                model.addAttribute(HAS_LOCATION_ERROR, true);
            }
            addErrorFields(model, errors);
            postJobActionShowConfirmation(false, model);
        }
        prepopulateAndLockJobPostLocationAndDateForm(model, job);
        addJobPostingFormAttributes(numWorkers, jobPoints, suburb, city, model);
        addJobModelAttributes(model, job.getName(), job.getDescription(), job.getRooms(), selectedRoomIds, jobDate);
        addJobDetailsAttributes(model, jobService, userService, jobPostingService, job, jobId, null);

        return "postJob";
    }

    /**
     * Handles the second HTTP POST request for posting a job, taking in the attributes from the initial form and
     * creating a jobPosting when the user presses 'confirm' on the confirmation popup.
     * This method silently re-performs validation as a stopgap measure against curling attempts,
     * prepares the model attributes, and returns the appropriate view after the posting is created.
     *
     * @param userId          the ID of the user posting the job
     * @param jobId           the ID of the job being posted
     * @param jobPoints       the points associated with the job
     * @param numWorkers      the number of workers required for the job
     * @param selectedRoomIds an optional list of room IDs included in the job
     * @param suburb          the optional suburb where the job is located, default value is an empty string
     * @param city            the city where the job is located
     * @param jobDate         the due date of the job
     * @param model           the Model object used to pass attributes to the view
     * @return the logical view name string
     */
    @PostMapping("/job/post/{userId}/{jobId}/confirm")
    public String postJobPosting(@PathVariable Long userId,
                                 @PathVariable Long jobId,
                                 @RequestParam(name = "jobPoints", required = false) String jobPoints,
                                 @RequestParam(name = "numWorkers", required = false) String numWorkers,
                                 @RequestParam(name = "jobRooms", required = false) List<Long> selectedRoomIds,
                                 @RequestParam(name = "suburb", required = false, defaultValue = "") String suburb,
                                 @RequestParam(name = "city", required = false) String city,
                                 @RequestParam(name = "jobDate", required = false) String jobDate,
                                 Model model) {
        logger.info("POST /job/post/{}/{}/confirm", userId, jobId);

        String redirect = checkAuthenticatedUserWithJobIdForPosting(userId, jobId);
        if (redirect != null) return redirect;

        Optional<Job> displayJob = jobService.getOneJob(jobId);
        if (displayJob.isEmpty()) {
            return REDIRECT_HOME;
        }

        model.addAttribute(USER_OWNS_JOB, true);
        Job job = displayJob.get();
        Optional<UserProfile> jobOwner = userService.getUserById(userId);
        if (!jobOwner.isPresent()) {
            return REDIRECT_LOGIN;
        }

        Map<String, String> errors = jobValidator.validateJobPost(jobPoints, numWorkers,
                suburb, city, jobOwner.get().getPoints(), jobDate);
        if (errors.isEmpty() && !jobPostingService.isJobPosted(jobId)) {
            try {
                JobPosting jobPosting = createJobPostingObject(job, numWorkers, jobPoints);
                Location location = new Location(null, suburb, city, null, null);
                job.setLocation(location);
                job.setDate(jobService.returnFormattedLocalDate(jobDate));
                jobService.updateJob(job);

                Subscription jobOwnerSubscription = new Subscription("owner", jobPosting, userService.getUserById(userId).get());
                subscriptionService.subscribe(jobOwnerSubscription);

                int deductedPoints = -1 * jobPosting.getRequestedPeople() * jobPosting.getPointValue();
                pointsService.changeUserPoints(userId, (long) deductedPoints);

            } catch (Exception e) {
                logger.error(e.getMessage());
            }
            addJobModelAttributes(model, job.getName(), job.getDescription(), job.getRooms(), selectedRoomIds, jobDate);
            addJobDetailsAttributes(model, jobService, userService, jobPostingService, job, jobId, null);
            return REDIRECT_RENOVATION + userId + "/job/" + jobId;
        } else {
            model.addAttribute(ERROR_TITLE, NOT_FOUND_404);
            model.addAttribute(ERROR_PAGE_ERROR_MESSAGE, ERROR_DIRECTION_MESSAGE);
            return LOGGED_IN_ERROR;
        }
    }

    /**
     * Helper function for handling the creation of the job posting object
     *
     * @param job        The job that is being posted
     * @param numWorkers The number of requested workers for the job, verified to be in integral format through
     *                   previous validation despite being a String object
     * @param jobPoints  The number of points set for the job, verified to be integral as above
     */
    private JobPosting createJobPostingObject(Job job, String numWorkers, String jobPoints) {
        int jobWorkers = Integer.parseInt(numWorkers.trim());
        int pointValue = Integer.parseInt(jobPoints.trim());
        return jobPostingService.createJobPosting(job, jobWorkers, pointValue);
    }

    /**
     * Helper function for setting model attributes determining whether the post job form is reloaded, or if the
     * confirmation modal is shown.
     *
     * @param showConfirmation Whether the confirmation modal should be shown - if true, the element is prompted in the
     *                         HTML, and if false, the fields of the input form are instead repopulated
     * @param model            The model for which the attributes are set
     */
    private void postJobActionShowConfirmation(boolean showConfirmation, Model model) {
        model.addAttribute("displayConfirmation", showConfirmation);
        model.addAttribute("displayConfirmation", showConfirmation);
    }

    /**
     * Basic helper function for repopulating the fields of the job posting forms. This includes the form itself and
     * the confirmation modal. NOT the job details page itself
     *
     * @param numWorkers The number of requested workers for the job
     * @param jobPoints  The number of points set for the job, verified to be integral as above
     * @param suburb     The suburb of the job's location
     * @param city       The city of the job's location
     * @param model      The model for which the attributes are set
     */
    private void addJobPostingFormAttributes(String numWorkers, String jobPoints, String suburb, String city, Model model) {
        model.addAttribute("jobPoints", jobPoints);
        model.addAttribute("numWorkers", numWorkers);
        model.addAttribute("suburb", suburb);
        model.addAttribute("city", city);
    }

    /**
     * delete a job posting (doesn't delete the real job) and redirects to job details page
     * returns error page when user is not authenticated or is not the owner of the job.
     *
     * @param userId id of the user
     * @param jobId  id of the job
     * @param model  (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the redirect path to job details page
     */
    @PostMapping("/job/post/delete/{userId}/{jobId}")
    public String deleteJobPosting(@PathVariable Long userId,
                                   @PathVariable Long jobId,
                                   Model model) {
        logger.info("/job/post/delete/{}/{}", userId, jobId);
        try {
            if (!sessionValidator.isUserLoggedIn(userId) || !sessionValidator.doesUserOwnThisJob(userId, jobId)) {
                model.addAttribute(ERROR_PAGE_ERROR_MESSAGE, RECORD_NOT_FOUND);
                model.addAttribute(ERROR_TITLE, NOT_FOUND_404);
                return LOGGED_IN_ERROR;
            }
            Optional<JobPosting> jobPosting = jobPostingService.getJobPostingByJobId(jobId);
            jobPosting.ifPresent(posting -> jobPostingService.deleteJobPosting(posting.getJobPostingId()));
        } catch (Exception e) {
            logger.error(e.getMessage());
            model.addAttribute(ERROR_TITLE, NOT_FOUND_404);
            model.addAttribute(ERROR_PAGE_ERROR_MESSAGE, ERROR_DIRECTION_MESSAGE);
            return LOGGED_IN_ERROR;
        }
        logger.info("redirect:/renovation/{userId}/job/{jobId}");
        return REDIRECT_RENOVATION + userId + "/job/" + jobId;
    }

    /**
     * Handles a POST request to submit a job application for a specific job posting and user.
     * <p>
     * This method:
     * <ul>
     *   <li>Checks if the user is logged in; if not, returns a redirect to the login page.</li>
     *   <li>Checks if the job posting exists; if not, returns a redirect to the home page.</li>
     *   <li>Validates the application message using {@code JobValidator}; returns errors if validation fails.</li>
     *   <li>If valid, creates a new {@code JobApplication} and associates it with the job posting.</li>
     *   <li>Creates a notification to send to the applicant and user notifying of application</li>
     *   <li>Returns a JSON response containing either a success flag, validation errors, or a redirect path.</li>
     * </ul>
     *
     * @param userId             the ID of the user submitting the application
     * @param jobId              the ID of the job posting being applied to
     * @param messageApplication the optional application message; may be null or blank
     * @return a map representing the JSON response:
     * <ul>
     *   <li>{@code {"redirect": "/login"}} if the user is not logged in</li>
     *   <li>{@code {"redirect": "/home"}} if the job posting does not exist</li>
     *   <li>{@code {"errors": {...}}} if validation errors are found</li>
     *   <li>{@code {"success": true}} if the application was successfully submitted</li>
     * </ul>
     */
    @PostMapping("/job/{jobId}/application/{userId}")
    @ResponseBody
    public Map<String, Object> postJobApplication(@PathVariable Long userId,
                                                  @PathVariable Long jobId,
                                                  @RequestParam(name = "messageApplication",
                                                          required = false) String messageApplication) {
        Map<String, Object> response = new HashMap<>();
        String userLoggedIn = checkUserIsLoggedIn(userId);
        if (userLoggedIn != null) {
            response.put("redirect", userLoggedIn);
            return response;
        }
        if (!isJobPosted(jobId)) {
            response.put("redirect", REDIRECT_MAIN);
            return response;
        }
        if (isJobCompleted(jobId)) {
            response.put("errors", Map.of(JOB_APPLICATION_MESSAGE_ERROR, JOB_ALREADY_COMPLETED));
            return response;
        }
        if (jobPostingService.hasUserAppliedOrAcceptedForPostedJob(jobId, userId)) {
            response.put("errors", Map.of(JOB_APPLICATION_MESSAGE_ERROR, JOB_ALREADY_APPLIED));
            return response;
        }
        JobPosting jobPosting = jobPostingService.getJobPostingByJobId(jobId).get();
        boolean workersFull = jobPosting.getJobWorkers().size() >= jobPosting.getRequestedPeople();
        if (workersFull) {
            response.put("errors", Map.of(JOB_APPLICATION_MESSAGE_ERROR, MAX_NUM_PEOPLE_FOR_JOB_MET_ERROR));
            return response;
        }
        messageApplication = messageApplication == null ? "" : messageApplication.trim();
        Map<String, String> error = jobValidator.validateApplication(messageApplication);
        if (!error.isEmpty()) {
            response.put("errors", error);
            return response;
        }
        try {
            jobApplicationService.createApplication(jobId, messageApplication, userId);
            response.put("success", true);

            UserProfile applicant = userService.getUserById(userId).get();
            Job job = jobService.getOneJob(jobId).get();
            jobApplicationService.sendEmailApplicantConfirmation(applicant.getEmail(), jobId, job.getName(), applicant.getFirstName(), job.getDescription(), messageApplication);

            RenovationRecord appliedRecord = job.getRenovationRecord();
            UserProfile owner = appliedRecord.getUserProfile();
            jobApplicationService.sendEmailOwnerConfirmation(owner.getEmail(), jobId, job.getName(), owner.getFirstName(), applicant.getFirstName(), messageApplication);

            notifyOwnerAndSubscribeApplicant(jobId, applicant, owner);
            notificationService.saveNotification(notificationService.createNotificationObject(jobPosting, owner, applicant, messageApplication, Notification.NotificationType.APPLIED));
        } catch (RuntimeException e) {
            logger.error(e.getMessage());
            response.put("errors", Map.of(JOB_APPLICATION_MESSAGE_ERROR, e.getMessage()));
        }
        return response;
    }

    /**
     * Checks if the specified job posting exists.
     * <p>
     * This method queries the {@code JobPostingService} for a job posting by its job ID.
     * If the posting does not exist, it indicates that the user should be redirected
     * to the home page.
     *
     * @param jobId the ID of the job to verify
     * @return {@code REDIRECT_HOME} if the job posting does not exist, otherwise {@code null}
     */
    public boolean isJobPosted(long jobId) {
        return jobPostingService.getJobPostingByJobId(jobId).orElse(null) != null;
    }

    /**
     * Checks if the specified job is completed.
     * This is a simple method based off of the logic of the above helper function, to retrieve the completed
     * attribute of the job in a null-safe way.
     *
     * @param jobId the ID of the job to check
     * @return {@code REDIRECT_HOME} if the job posting does not exist, otherwise {@code null}
     */
    public boolean isJobCompleted(long jobId) {
        return jobService.getOneJob(jobId).get().getCompleted();
    }

    /**
     * Checks if a user is currently logged in.
     * <p>
     * This method uses the {@code SessionValidator} to determine if the given user
     * ID corresponds to an active logged-in session. If not, it indicates that the user
     * should be redirected to the login page.
     *
     * @param userId the ID of the user to check
     * @return {@code REDIRECT_LOGIN} if the user is not logged in, otherwise {@code null}
     */
    public String checkUserIsLoggedIn(Long userId) {
        if (!sessionValidator.isUserLoggedIn(userId)) {
            return REDIRECT_LOGIN;
        }
        return null;
    }

    /**
     * Updates the model with an attribute indicating whether the authenticated user is ab applicant
     * for a specific job posting.
     *
     * @param applicantId the ID of the applicant (authenticated user)
     * @param jobId       the ID of the job posting
     * @param model       the model to be updated with the attribute
     */
    public void updateModelIfAuthUserIsApplicant(Long applicantId, Long jobId, Model model) {
        model.addAttribute("userHasApplied", jobPostingService.hasUserAppliedOrAcceptedForPostedJob(jobId, applicantId));
    }


    /**
     * Accepts an applicant for a specific job posting.  Notifies applicant of acceptance.
     * Emails users when job is filled letting them know if accepted or rejected
     * <p>
     * If the number of workers required is not exceeded,
     * the applicant will be added to the job posting when accepted.
     * <p>
     *
     * @param ownerId       the ID of the user who owns the job posting
     * @param jobPostingId  the ID of the job posting
     * @param applicantId   the ID of the applicant to accept
     * @param applicationId the ID of the specific job application
     * @param model         the Spring MVC model to pass attributes to the view
     * @return redirect URL to the job details page on success or error view on failure
     */
    @PostMapping("/job/{jobPostingId}/{ownerId}/accept/applicant/{applicantId}/{applicationId}")
    public String acceptApplicant(@PathVariable Long ownerId,
                                  @PathVariable Long jobPostingId,
                                  @PathVariable Long applicantId,
                                  @PathVariable Long applicationId,
                                  Model model, RedirectAttributes redirectAttributes) {
        if (!sessionValidator.isUserLoggedIn(ownerId)) {
            model.addAttribute(ERROR_TITLE, NOT_FOUND_404);
            return LOGGED_IN_ERROR;
        }

        Map<String, String> errors = jobValidator.validateNumApplicantsAccepted(jobPostingId);
        JobPosting posting = jobPostingService.getJobPostingById(jobPostingId).orElse(null);

        if (posting != null) {
            if (errors == null || errors.isEmpty()) {
                List<UserProfile> assignedWorkers = new ArrayList<>(posting.getJobWorkers());
                UserProfile applicant = userService.getUserById(applicantId).orElse(null);
                assignedWorkers.add(applicant);
                posting.setJobWorkers(assignedWorkers);

                List<JobApplication> applications = posting.getJobApplications();
                JobApplication application = jobApplicationService.getJobApplicationById(applicationId);
                boolean workersFull = posting.getJobWorkers().size() >= posting.getRequestedPeople();

                Job job = jobService.getJobByJobPostingId(jobPostingId).get();
                UserProfile acceptedUser = application.getUser();
                UserProfile owner = userService.getUserById(ownerId).get();
                jobApplicationService.sendEmailApplicantAcceptedRejected(acceptedUser.getEmail(), job.getName(), acceptedUser.getFirstName(), job.getDescription(), owner.getFirstName(), true);
                applications.remove(application);

                posting.setJobApplications(applications);
                jobPostingService.updateJobPosting(posting);
                notifyApplicant(jobPostingId, ownerId, acceptedUser, Notification.NotificationType.ACCEPTED);

                if (workersFull) {
                    List<JobApplication> remaining =
                            rejectRemainingApplications(posting.getJobApplications(), job, owner, posting.getJobPostingId());
                    posting.setJobApplications(remaining);
                    jobPostingService.updateJobPosting(posting);
                }
            } else {
                addErrorFields(model, errors);
                errors.forEach(redirectAttributes::addFlashAttribute);
            }
            return REDIRECT_RENOVATION + ownerId + "/job/" + posting.getAssociatedJob().getJobId() + "#viewApplicants";
        } else {
            return "error";
        }
    }


    /**
     * Rejects an applicant for a specific job posting.  Notifies applicant of rejection and removes
     * applicants subscription to that job.
     * Emails rejected user a rejection email
     * <p>
     * Note: The actual deletion of the job application entity is handled by
     * orphan removal configured in the persistence layer.
     * <p>
     *
     * @param ownerId       the ID of the user who owns the job posting
     * @param jobPostingId  the ID of the job posting
     * @param applicationId the ID of the job application to reject/remove
     * @param model         the Spring MVC model to pass attributes to the view
     * @return redirect URL to the job details page on success or error view on failure
     */
    @PostMapping("/job/{jobPostingId}/{ownerId}/reject/applicant/{applicationId}")
    public String rejectApplicant(@PathVariable Long ownerId,
                                  @PathVariable Long jobPostingId,
                                  @PathVariable Long applicationId,
                                  Model model) {
        if (!sessionValidator.isUserLoggedIn(ownerId)) {
            model.addAttribute(ERROR_TITLE, NOT_FOUND_404);
            return LOGGED_IN_ERROR;
        }

        JobPosting posting = jobPostingService.getJobPostingById(jobPostingId).orElse(null);
        if (posting != null) {
            List<JobApplication> applications = posting.getJobApplications();
            JobApplication application = jobApplicationService.getJobApplicationById(applicationId);
            UserProfile applicant = application.getUser();

            UserProfile rejectedUser = application.getUser();
            UserProfile owner = userService.getUserById(ownerId).get();
            Job job = jobService.getJobByJobPostingId(jobPostingId).get();
            jobApplicationService.sendEmailApplicantAcceptedRejected(rejectedUser.getEmail(), job.getName(), rejectedUser.getFirstName(), job.getDescription(), owner.getFirstName(), false);
            applications.remove(application);
            posting.setJobApplications(applications);
            jobPostingService.updateJobPosting(posting);

            notifyApplicant(jobPostingId, ownerId, applicant, Notification.NotificationType.REJECTED);

            return REDIRECT_RENOVATION + ownerId + "/job/" + posting.getAssociatedJob().getJobId() + "#viewApplicants";
        } else {
            return "error";
        }
    }

    /**
     * Helper function creates a subscription for the applicant and sends an in-app notification to the job owner.
     * Registers the applicant under the "applicant" topic for the given job.
     * Sends a notification to the owner indicating that the applicant has applied.
     *
     * @param jobId     the ID of the job posting
     * @param applicant the profile of the user who applied
     * @param owner     the profile of the job owner to notify
     */
    private void notifyOwnerAndSubscribeApplicant(Long jobId, UserProfile applicant, UserProfile owner) {
        JobPosting jobPosting = jobPostingService.getJobPostingByJobId(jobId).get();

        Subscription newApplicantSubscription = new Subscription("applicant", jobPosting, applicant);
        subscriptionService.subscribe(newApplicantSubscription);

        Optional<Subscription> ownerSub = subscriptionService
                .getSubscriptionByUserIdAndJobPostingId(
                        owner.getUid(),
                        jobPosting.getJobPostingId()
                );
        ownerSub.ifPresent(subscription -> subscriptionService.sendJobNotification(
                subscription,
                applicant.getFirstName() + " has applied to your job!"
        ));
    }

    /**
     * Sends a notification to the applicant indicating job status - accepted or rejected
     * If application rejected, applicant is unsubscribed to no longer receive notifications about that job
     *
     * @param jobPostingId      the ID of the job posting
     * @param ownerId           the ID of the owner of the job posting
     * @param applicant         the user that applied to the job posting
     * @param applicationStatus status of whether applicant is accepted or rejected
     */
    private void notifyApplicant(Long jobPostingId, Long ownerId, UserProfile applicant, Notification.NotificationType applicationStatus) {
        JobPosting jobPosting = jobPostingService.getJobPostingById(jobPostingId).orElse(null);
        if (jobPosting == null) {
            return;
        }
        UserProfile owner = userService.getUserById(ownerId).orElse(null);
        Optional<Subscription> applicantSubscription = subscriptionService.getSubscriptionByUserIdAndJobPostingId(applicant.getUid(), jobPostingId);

        if (applicantSubscription.isPresent()) {
            String jobStatusMessage = "Your application for " + jobPosting.getAssociatedJob().getName() +
                    " has been " + applicationStatus.name().toLowerCase();
            subscriptionService.sendJobNotification(
                    applicantSubscription.get(),
                    jobStatusMessage
            );
            notificationService.saveNotification(notificationService.createNotificationObject(jobPosting, applicant, owner, jobStatusMessage, applicationStatus));

            if (Objects.equals(applicationStatus, Notification.NotificationType.REJECTED)) {
                subscriptionService.unsubscribe(applicantSubscription.get().getSubscriptionId());
            }
        }
    }


    /**
     * Notifies a worker that a job has been marked as complete.
     * <p>
     * This method:
     * <ul>
     *     <li>Builds and sends a thank-you email to the applicant for helping the owner complete the job.</li>
     *     <li>Looks up the applicant's subscription for the job posting.</li>
     *     <li>If the subscription exists, saves a corresponding in-app notification and broadcasts it
     *     via the subscription service.</li>
     * </ul>
     *
     * @param worker the {@link UserProfile} of the applicant who helped complete the job
     * @param owner  the {@link UserProfile} of the job owner who posted the job
     * @param job    the {@link Job} that has been completed
     */
    private void notifyApplicantsOfJobCompletion(UserProfile worker, UserProfile owner, Job job) {
        String message = "Hi " + worker.getFirstName() + ",\n\nThanks for helping " +
                owner.getFirstName() + " complete " + job.getName() +
                ".\nYour point balance has been updated and a ticket added to your account." +
                "\n\n– The HomeHelper Team";

        sendEmailService.sendEmail(worker.getEmail(),
                "Home Helper - Job Complete", message);

        Subscription subscription = subscriptionService.getSubscriptionByUserIdAndJobPostingId(
                worker.getUid(), job.getJobPosting().getJobPostingId()).orElse(null);
        if (subscription != null) {
            notificationService.saveNotification(notificationService.createNotificationObject(
                    job.getJobPosting(), worker, owner, message,
                    Notification.NotificationType.JOB_COMPLETE));

            subscriptionService.sendJobNotification(subscription, message);
        }
    }


    /**
     * Handles the HTTP POST request for marking a job as complete.
     * Though the 'isComplete' attribute is always present for a job, this can only be done when the job is posted
     * for the sake of good design.
     * This method also checks for whether the user is logged in, if they own the job, and that it has not already been
     * completed - as marking a job as complete is a permanent operation, a job should never be completable more than
     * once.
     * If the user navigates to the job page from the search page and completes the job, then the user is
     * given the option to return to the page they navigated from.
     * <br>
     * Notification and email are sent to all workers saying the job has been completed and that their points and
     * tickets have been updated.
     *
     * @param userId          The ID of the user attempting to mark the job as complete
     * @param jobId           The ID of the job that is to be marked as completed
     * @param selectedRoomIds Optional list of Room IDs for the job in question, passed to the job details page as necessary
     * @param model           The model that we are setting the attributes of
     * @return The string representation of the HTML page that this method leads to - if the operation is valid and
     * the job is correctly marked as completed, then this will be the job details page.
     */
    @PostMapping("/job/complete/{userId}/{jobId}")
    public String markJobComplete(@PathVariable("userId") Long userId,
                                  @PathVariable("jobId") Long jobId,
                                  @RequestParam(value = "jobRooms", required = false) List<Long> selectedRoomIds,
                                  @RequestParam(required = false) Integer browsePageNo,
                                  @RequestParam(required = false) Integer browsePageSize,
                                  @RequestParam(required = false) String searchString,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        logger.info("POST /job/complete/{}/{}", userId, jobId);

        String redirect = checkAuthenticatedUserWithJobIdForPosting(userId, jobId);
        if (redirect != null) return redirect;

        Optional<Job> displayJob = jobService.getOneJob(jobId);
        if (displayJob.isEmpty()) {
            return REDIRECT_HOME;
        }

        UserProfile owner = userService.getUserById(userId).orElse(null);

        model.addAttribute(USER_OWNS_JOB, true);
        Job job = displayJob.get();

        if (jobPostingService.isJobPosted(jobId) && !job.getCompleted()) {
            try {
                if (owner != null) {
                    for (UserProfile worker : job.getJobPosting().getJobWorkers()) {
                        notifyApplicantsOfJobCompletion(worker, owner, job);
                    }
                }
                job.setCompleted(true);
                jobService.updateJob(job);
                JobPosting jobPosting = job.getJobPosting();
                pointsService.distributePointsAndTicketOnJobCompletion(jobPosting.getJobPostingId());

                List<JobApplication> applications = jobPosting.getJobApplications();
                List<JobApplication> remainingApplications = rejectRemainingApplications(applications, job, owner, jobPosting.getJobPostingId());
                jobPosting.setJobApplications(remainingApplications);
                jobPostingService.updateJobPosting(jobPosting);
            } catch (Exception e) {
                logger.error(e.getMessage());
            }
            addJobModelAttributes(model, job.getName(), job.getDescription(), job.getRooms(), selectedRoomIds,
                    job.getDueDate() != null ? job.getDueDate().toString() : "");
            addJobDetailsAttributes(model, jobService, userService, jobPostingService, job, jobId, null);
            if (browsePageSize != null) {
                redirectAttributes.addAttribute("browsePageNo", browsePageNo);
                redirectAttributes.addAttribute("browsePageSize", browsePageSize);
                if (searchString != null && !searchString.isBlank())
                    redirectAttributes.addAttribute("searchString", searchString);
            }
            return REDIRECT_RENOVATION + userId + "/job/" + jobId;
        } else {
            model.addAttribute(ERROR_TITLE, NOT_FOUND_404);
            model.addAttribute(ERROR_PAGE_ERROR_MESSAGE, ERROR_DIRECTION_MESSAGE);
            return LOGGED_IN_ERROR;
        }
    }

    /**
     * Reject the remaining applicants on a job. Notifies them by system notifs and also email
     *
     * @param remainingApplications remaining applications on a job
     * @param job                   the job we are removing applicants from
     * @param owner                 of the job
     * @param jobPostingId          posted job Id
     * @return list of empty applications
     */
    private List<JobApplication> rejectRemainingApplications(List<JobApplication> remainingApplications, Job job, UserProfile owner, Long jobPostingId) {
        Long ownerId = owner.getUid();
        for (JobApplication rejectedApplication : remainingApplications) {
            UserProfile worker = rejectedApplication.getUser();
            jobApplicationService.sendEmailApplicantAcceptedRejected(worker.getEmail(),
                    job.getName(), worker.getFirstName(), job.getDescription(), owner.getFirstName(), false);
            notifyApplicant(jobPostingId, ownerId, worker, Notification.NotificationType.REJECTED);
        }
        remainingApplications.clear();
        return remainingApplications;
    }
}