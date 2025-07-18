package nz.ac.canterbury.seng302.homehelper.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.service.FileUploadService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.LocationService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.FileUploadValidator;
import nz.ac.canterbury.seng302.homehelper.validator.RenovationValidator;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.h2.engine.User;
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

import java.io.IOException;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static nz.ac.canterbury.seng302.homehelper.controller.RenovationRecordController.*;
import static nz.ac.canterbury.seng302.homehelper.utility.AddAttributes.*;
import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.RECORD_NOT_FOUND;

@Controller
public class RenovationJobController {
    private final ObjectMapper objectMapper;
    public static final String REDIRECT_LOGIN = "redirect:/login";
    private static final String REDIRECT_REDIRECT_ALL_RENOVATIONS = "redirect:/redirect-all-renovations";
    private static final String REDIRECT_HOME = "redirect:/";
    private final SessionValidator sessionValidator;
    private final RenovationValidator renovationValidator;
    private final FileUploadService fileUploadService;
    private final FileUploadValidator fileUploadValidator;
    private final RenovationService renovationService;
    private final JobService jobService;
    private final LocationService locationService;
    private final UserService userService;
    Logger logger = LoggerFactory.getLogger(RenovationJobController.class);

    @Autowired
    RenovationJobController(SessionValidator sessionValidator,
                            RenovationValidator renovationValidator,
                            RenovationService renovationService,
                            JobService jobService,
                            FileUploadService fileUploadService,
                            FileUploadValidator fileUploadValidator,
            UserService userService, LocationService locationService, ObjectMapper objectMapper) {
        this.sessionValidator = sessionValidator;
        this.renovationValidator = renovationValidator;
        this.renovationService = renovationService;
        this.jobService = jobService;
        this.fileUploadService = fileUploadService;
        this.fileUploadValidator = fileUploadValidator;
        this.objectMapper = objectMapper;
        this.userService = userService;
        this.locationService = locationService;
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
            Map<String, String> errors = renovationValidator.validateJob(jobName, jobDescription, date);
            boolean jobImagesUploaded = jobImages != null && jobImages.stream().anyMatch(image -> !image.isEmpty());
            if (jobImagesUploaded) {
                fileUploadValidator.validateJobImage(jobImages, errors);
            }
            if (errors.isEmpty()) {
                try {
                    Job createdJob = jobService.createJob(jobName, jobDescription, selectedRooms, date, renovationRecord);
                    if (jobImagesUploaded) {
                        uploadAndAddJobImagesToCreatedJob(jobImages, createdJob);
                    }
                    Location location = locationService.updateOrAddJobLocationById(suburb, city, createdJob.getJobId());
                    createdJob.setLocation(location);
                    jobService.updateJob(createdJob);
                } catch (Exception e) {
                    logger.error(e.getMessage());
                }
                return "redirect:/renovation/" + userId + "/view/" + renovationRecord.getRenovationId();
            } else {
                // Repopulate model attributes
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
        String redirect = checkAuthenticatedUser(userId, (long) recordId);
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
            try {
                addJobImagesToModel(jobId,model);
            } catch (Exception e) {
                return REDIRECT_REDIRECT_ALL_RENOVATIONS;
            }
            return "editJob.html";
        }
        model.addAttribute("loggedIn", false);
        return REDIRECT_REDIRECT_ALL_RENOVATIONS;
    }

    /**
     * Adds the list of image paths for a given job to the model as a JSON string.
     * This method fetches the stored image paths associated with the given job ID,
     * converts the list to a JSON-formatted string, and adds it to the model under the
     * attribute name jobImages for use in the Thymeleaf view.
     *
     * @param jobId The ID of the job whose images are being fetched.
     * @param model The Model object used to pass attributes to the view.
     * @throws JsonProcessingException if an error occurs while converting the list of image paths to JSON.
     */
    private void addJobImagesToModel(long jobId, Model model) throws JsonProcessingException {
        List<String> imagePaths = jobService.getJobImagePaths(jobId);
        String jobImagesJson = objectMapper.writeValueAsString(imagePaths);
        model.addAttribute("jobImages", jobImagesJson);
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
                          @RequestParam(value = "allImagesData",
                                  required = false) String previousImagesJson,
                          @RequestParam(value = "jobImages", required = false) List<MultipartFile> jobImages,
                          Model model)  {

        String redirect = checkAuthenticatedUserWithRecordId(userId, recordId);
        if (redirect != null) return redirect;
        Optional<RenovationRecord> recordToUpdate = this.renovationService.getOneRenovationRecord(recordId.intValue());
        Optional<Job> displayJob = jobService.getOneJob(jobId);

        if (displayJob.isPresent() && recordToUpdate.isPresent()) {

            Job editJob = displayJob.get();
            RenovationRecord renovationRecord = recordToUpdate.get();
            List<Room> allRooms = renovationService.getRoomsByRenovationId(renovationRecord.getRenovationId()).get();
            List<Room> selectedRooms = renovationService.getSelectedRooms(recordId, jobRooms);
            jobName = jobName.trim();
            jobDescription = jobDescription.trim();
            Map<String, String> errors = renovationValidator.validateJob(jobName, jobDescription, date);

            // Log allImagesData
            logger.info("Received allImagesData (existing image paths) JSON: {}", previousImagesJson);
            boolean jobImagesUploaded = jobImages != null && jobImages.stream().anyMatch(image -> !image.isEmpty());
            if (jobImages != null) {
                logger.info("Received {} uploaded jobImages:", jobImages.size());
                for (MultipartFile file : jobImages) {
                    logger.info(" - {} (size: {} bytes, type: {})", file.getOriginalFilename(), file.getSize(), file.getContentType());
                }
            } else {
                logger.info("No new jobImages uploaded.");
            }
            List<String> images = new ArrayList<>();
                try {
                    images= transformJsonStringToListOfString(previousImagesJson);
                    if (jobImagesUploaded) {
                        int numberOfImages = images.size();
                        fileUploadValidator.validateJobImageEdit(jobImages, errors,
                                numberOfImages);
                    }
                } catch (Exception e) {
                    logger.error(e.getMessage());
                }
            if (errors.isEmpty()) {
                try {
                    Location location = locationService.updateOrAddJobLocationById(suburb, city, editJob.getJobId());
                    editJob.setLocation(location);
                    jobService.updateJob(editJob);
                    logger.info("Updating job images" + String.join(",", images));
                    updateJobEntity(editJob, jobName, jobDescription,
                            selectedRooms, date,jobImages ,images,jobImagesUploaded);

                } catch (Exception e) {
                    logger.error(e.getMessage());
                }
                return "redirect:/renovation/" + userId + "/view/" + renovationRecord.getRenovationId();
            } else {
                addErrorFields(model, errors);
                rePopulateExistingRenovationFormFields(model, recordToUpdate.get(), userId.intValue());
                addJobModelAttributes(model, jobName, jobDescription, allRooms, jobRooms, date);
                try {
                    addJobImagesToModel(jobId, model);
                } catch (Exception e) {
                    return REDIRECT_REDIRECT_ALL_RENOVATIONS;
                }
            }
        }
        return "editJob";
    }

    /**
     * Redirect the user if they are not logged in or are not allowed to view this renovation
     *
     * @param userId   user id of the logged-in user
     * @param recordId renovation record id of the renovation in question
     * @return string of the redirect path, null if the user is authenticated
     */
    private String checkAuthenticatedUserWithRecordId(Long userId, Long recordId) {
        if (!sessionValidator.isUserLoggedIn(userId)) {
            logger.info("GET /login");
            return REDIRECT_LOGIN;
        }
        if (!sessionValidator.doesUserOwnThisRecord(userId, recordId)) {
            logger.info("GET /redirect-all-renovations");
            return REDIRECT_REDIRECT_ALL_RENOVATIONS;
        }
        return null;
    }

    private String checkAuthenticatedUserWithJobId(Long userId, Long jobId) {
        if (!sessionValidator.isUserLoggedIn(userId)) {
            logger.info("GET /login");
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
            return ResponseEntity.ok().body("OK"); //HTTP 200 OK
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Job not found"); //404
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal server error"); //500
        }
    }

    /**
     * Updates a Job entity in the database with the supplied information. Helper function.
     *
     * @param job         Job, The job to be updated.
     * @param name        String, The new name of the job.
     * @param description String, The new description of the job.
     * @param rooms       List<Room>, The jobs' new list of rooms.
     * @param date        String, The new date for the job.
     * @param newImages                A list of  MultipartFile objects representing new images to be added.
     * @param previousImagesRemaining A list of image file paths (as strings) that should remain after editing.
     * @param areNewImages             true if new images were added; otherwise false.
     *
     * @throws IOException if an error occurs while processing the image files.
     */
    private void updateJobEntity(Job job, String name, String description,
                                 List<Room> rooms, String date,
                                 List<MultipartFile> newImages,
                                 List<String> previousImagesRemaining,
                                 boolean areNewImages) throws IOException {
        job.setName(name);
        job.setDescription(description);
        job.setRoomsList(rooms);
        job.setDate(renovationService.returnFormattedLocalDate(date));
        updateImages(previousImagesRemaining,newImages,job,areNewImages);
        jobService.updateJob(job);
    }

    @GetMapping("/renovationjob/{userId}/{jobId}")
    public String displayJobDetails(@PathVariable Long userId,
                                    @PathVariable Long jobId,
                                    @RequestParam(value = "jobRooms", required = false) List<Long> selectedRoomIds,
                                    Model model) {
        logger.info("GET /renovationjob/{userId}/{jobId}");
        String redirect = checkAuthenticatedUserWithJobId(userId, jobId);
        if (redirect != null) return redirect;

        Optional<Job> displayJob = jobService.getOneJob((long) jobId.intValue());

        if (displayJob.isPresent()) {
            Job job = displayJob.get();
            List<Room> allRooms = job.getRooms();
            String dueDate = (job.getDueDate() != null) ? job.getDueDate().toString() : "";

            List<String> images = jobService.getJobImagePaths(jobId);
            if (images == null || images.isEmpty()) {
                images = List.of("/css/images/default_job.png");
            }

            addJobModelAttributes(model, job.getName(), job.getDescription(), allRooms, selectedRoomIds, dueDate);
            model.addAttribute("images", images);
            model.addAttribute("recordId", displayJob.get().getRenovationRecord().getRenovationId());
            model.addAttribute("ownerFirstName", displayJob.get().getRenovationRecord().getUserProfile().getFirstName());
            model.addAttribute("ownerLastName", displayJob.get().getRenovationRecord().getUserProfile().getLastName());
            model.addAttribute("iconClass", displayJob.get().getIconClass());
            model.addAttribute("job", displayJob.get());
            model.addAttribute("ownerProfileImage", userService.getUserProfilePicPath(displayJob.get().getRenovationRecord().getUserProfile()));
            model.addAttribute("jobLocation", ""); // TODO: integrate actual location

            boolean userOwnsThisJob = sessionValidator.doesUserOwnThisJob(userId, jobId);
            if (!userOwnsThisJob) {
                model.addAttribute(ERROR_PAGE_ERROR_MESSAGE, RECORD_NOT_FOUND);
                model.addAttribute(ERROR_TITLE, NOT_FOUND_404);
                return LOGGED_IN_ERROR;
            } else {
                model.addAttribute("userOwnsJob", true);
            }

            return "jobDetails";
        }
        return REDIRECT_HOME;
    }


    /**
     * Updates the list of image file paths associated with a job.
     * This method retains only the images that were not removed during editing,
     * and optionally adds any newly uploaded images.
     *
     * @param jobImagesFileNames  A list of filenames (as strings) representing images the user chose to keep.
     * @param jobImages           A list of MultipartFile objects representing newly uploaded images.
     * @param job                 The Job entity whose image list is being updated.
     * @param areNewImages        true if new images have been uploaded and need to be added; otherwise false.
     *
     * @throws IOException if an error occurs while saving new image files to storage.
     */
    private void updateImages(List<String> jobImagesFileNames,
                              List<MultipartFile> jobImages,
                              Job job,
                              boolean areNewImages) throws IOException {
        List<String> newImages = new ArrayList<>();
        for (String imageKept : jobImagesFileNames) {
            for (String imageJob : job.getImageFilenames()) {
                String imageKeptFileName =
                        Paths.get(imageKept).getFileName().toString();
                String imageJobFileName =
                        Paths.get(imageJob).getFileName().toString();
                if (imageJobFileName.equals(imageKeptFileName)) {
                    newImages.add(imageJob);
                }
            }
        }
        if (areNewImages) {
            for (MultipartFile image : jobImages) {
                newImages.add(fileUploadService.uploadJobImage(image, job.getJobId()));
            }
        }

        job.setImageFilenames(newImages);
    }

    /**
     * Converts a JSON-formatted string into a List of Strings.
     * <p>
     * This method uses Jackson's ObjectMapper to deserialize the input
     * JSON string (e.g., '["image1.png", "image2.jpg"]') into a List<String>.
     *
     * @param jsonString the JSON string representing a list of strings
     * @return a List of strings parsed from the input JSON
     * @throws JsonProcessingException if the input JSON is malformed or cannot be parsed
     */
    private List<String> transformJsonStringToListOfString (String jsonString) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        JavaType listType = mapper.getTypeFactory().constructCollectionType(List.class, String.class);
        return mapper.readValue(jsonString, listType);

    }

    /**
     * Redirect the user if they are not logged in or are not allowed to view this renovation
     *
     * @param userId   user id of the logged-in user
     * @param recordId renovation record id of the renovation in question
     * @return string of the redirect path, null if the user is authenticated
     */
    private String checkAuthenticatedUser(Long userId, Long recordId) {
        if (!sessionValidator.isUserLoggedIn(userId)) {
            logger.info("GET /login");
            return REDIRECT_LOGIN;
        }
        if (!sessionValidator.doesUserOwnThisRecord(userId, recordId)) {
            logger.info("GET /redirect-all-renovations");
            return REDIRECT_REDIRECT_ALL_RENOVATIONS;
        }
        return null;
    }
}