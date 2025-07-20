package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.validator.JobValidator;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
public class TagController {
    public static final String REDIRECT_LOGIN = "redirect:/login";
    public static final String RESPONSE_ERROR_MESSAGE = "error";
    public static final String RESPONSE_MESSAGE = "message";
    private static final String REDIRECT_REDIRECT_ALL_RENOVATIONS = "redirect:/redirect-all-renovations";
    private final SessionValidator sessionValidator;
    private final JobService jobService;
    private final JobValidator jobValidator;
    Logger logger = LoggerFactory.getLogger(TagController.class);

    @Autowired
    public TagController(SessionValidator sessionValidator, JobService jobService, JobValidator jobValidator) {
        this.sessionValidator = sessionValidator;
        this.jobService = jobService;
        this.jobValidator = jobValidator;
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

    /**
     * Handles AJAX autocomplete requests for tag names associated with a renovation job.
     * This endpoint is triggered via jQuery UI autocomplete and returns a list of tag names
     * that partially match the query string provided by the user.
     * Adapted from renovation record tags
     *
     * @param userId the ID of the authenticated user
     * @param jobId  the ID of the job being edited
     * @param query  the partial input from the user used to filter tag names
     * @return a list of matching tag names, or an empty list if the user is not authorized
     */
    @GetMapping("/job/{id}/{jobId}/tags")
    public List<String> getAutocompleteTags(@PathVariable("id") Long userId,
                                            @PathVariable("jobId") Long jobId,
                                            @RequestParam("q") String query) {
        String redirect = checkAuthenticatedUser(userId, jobId);
        if (redirect != null) return Collections.emptyList(); // Don't return a String!

        return jobService.getTagFromQuery(query); // should return List<String>
    }

    /**
     * Adds a tag to a job on add tag button click
     * Adapted from renovation record tags
     *
     * @param userId uniquely identifies the user
     * @param jobId  uniquely identifies a job
     * @param name   the name of the tag
     * @return a message regarding if the action was completed
     */
    @PostMapping("/job/add-tag/{id}/{jobId}")
    public ResponseEntity<?> addTag(@PathVariable("id") Long userId,
                                    @PathVariable("jobId") Long jobId,
                                    @RequestParam String name,
                                    Model model) {

        String redirect = checkAuthenticatedUser(userId, jobId);
        if (redirect != null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(RESPONSE_ERROR_MESSAGE, "Unauthorized access."));

        Optional<Job> jobOpt = jobService.getOneJob(jobId);
        if (jobOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(RESPONSE_ERROR_MESSAGE, "Job not found."));
        }
        Job job = jobOpt.get();
        Tag tag = jobService.getTagByName(name.toLowerCase());

        if (tag != null) {
            // Tag already exists in DB
            if (!jobService.isAlreadyAssignedTo(job, tag)) {
                Map<String, String> errors = jobValidator.validateTag(tag, job);

                if (errors.isEmpty()) {
                    jobService.addTagToJob(tag, job);
                    return ResponseEntity.ok(Map.of(
                            RESPONSE_MESSAGE, "Tag added successfully.",
                            "tag", Map.of("id", tag.getTagId(), "name", tag.getName())
                    ));
                } else {
                    return ResponseEntity.badRequest().body(errors);
                }
            } else {
                return ResponseEntity.badRequest().body(Map.of(RESPONSE_ERROR_MESSAGE, "Tag already assigned to job."));
            }
        } else {
            // Tag doesn't exist in DB
            tag = jobService.createTag(name);
            System.out.println("here" + job.getTags());
            Map<String, String> errors = jobValidator.validateTag(tag, job);

            if (errors.isEmpty()) {
                Tag newlyAddedTag = jobService.saveTag(tag);
                jobService.addTagToJob(newlyAddedTag, job);
                return ResponseEntity.ok(Map.of(
                        RESPONSE_MESSAGE, "Tag added successfully.",
                        "tag", Map.of("id", tag.getTagId(), "name", tag.getName())
                ));
            } else {
                return ResponseEntity.badRequest().body(errors);
            }
        }
    }

    /**
     * Handles the deletion of a tag association from a job.
     * Adapted from renovation record tags
     *
     * @param jobId  The ID of the job.
     * @param userId The ID of the user
     * @param tagId  The ID of the tag to be disassociated.
     * @param model  Spring's Model object (not used in this method but injected by framework).
     * @return A ResponseEntity containing a success message if the operation was successful,
     * a 404 NOT FOUND if no association was deleted,
     * or a 500 INTERNAL SERVER ERROR for unexpected issues.
     */
    @PostMapping("/job/delete-tag/{id}/{jobId}")
    public ResponseEntity<?> deleteTagJobAssociation(@PathVariable("jobId") Long jobId,
                                                     @PathVariable("id") Long userId,
                                                     @RequestParam Long tagId,
                                                     Model model) {

        String redirect = checkAuthenticatedUser(userId, jobId);
        if (redirect != null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(RESPONSE_ERROR_MESSAGE, "Unauthorized access."));

        try {
            jobService.deleteTagJobAssociation(jobId, tagId);
            return ResponseEntity.ok(Map.of(RESPONSE_MESSAGE, "Tag association deleted successfully."));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(RESPONSE_ERROR_MESSAGE, e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(RESPONSE_ERROR_MESSAGE, "Failed to delete tag association. Please try again later."));
        }
    }

}
