package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.RenovationValidator;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.Optional;

import static nz.ac.canterbury.seng302.homehelper.utility.AddAttributes.addNavBarAttributes;

@Controller
public class RenovationTaskController {

    private final SessionValidator sessionValidator;
    private final RenovationService renovationService;
    private final RenovationValidator renovationValidator;
    private final UserService userService;
    Logger logger = LoggerFactory.getLogger(RenovationRecordController.class);

    @Autowired
    RenovationTaskController(SessionValidator sessionValidator,
                             RenovationService renovationService,
                             RenovationValidator renovationValidator,
                             UserService userService) {
        this.sessionValidator = sessionValidator;
        this.renovationService = renovationService;
        this.renovationValidator = renovationValidator;
        this.userService = userService;
    }

    /**
     * Displays and populates data for adding renovation task page
     *
     * @param userId the id of the logged-in user
     * @param model  (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the next html page to load
     */
    @GetMapping("/renovation/{id}/task/new/{recordId}")
    public String displayNewTask(@PathVariable("id") Long userId,
                                   @PathVariable("recordId") Long recordId,
                                   Model model) {
        logger.info("GET /renovation/{id}/task/new/{recordId}");
        if (!sessionValidator.isUserLoggedIn(userId)) {
            return "redirect:/login";
        }
        if (!sessionValidator.doesUserOwnThisRecord(userId, recordId)) {
            return "redirect:/redirect-all-renovations";
        }

        UserProfile user = userService.getUserById(userId).get();
        Optional<RenovationRecord> displayRecord = renovationService.getOneRenovationRecord(recordId.intValue());

        if (displayRecord.isPresent()) {
            RenovationRecord record = displayRecord.get();
            addRecordModelAttributes(model, record, userId.intValue());
            addNavBarAttributes(userId, model, user.getFirstName(), renovationService.getAllRenovationRecords(userId.intValue()), userService.getUserProfilePicPath(user));
            return "addTask.html";
        }
        model.addAttribute("loggedIn", false);
        return "redirect:/redirect-all-renovations";
    }

    /**
     * Displays and populates data for adding renovation task page
     * @param userId the id of the logged-in user
     * @param recordId the id of the renovation being updated
     * @param date the date of the task for renovation
     * @param model  (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the next html page to load
     */
    @PostMapping("/renovation/{id}/task/new/{recordId}")
    public String createNewTask(@PathVariable("id") Long userId,
                                @PathVariable("recordId") Long recordId,
                                @RequestParam("date") @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate date,
                                Model model) {
        logger.info("POST /renovation/{id}/task/new/{recordId}");
        logger.info("Date received: " + date);
        if (!sessionValidator.isUserLoggedIn(userId)) {
            return "redirect:/login";
        }
        if (!sessionValidator.doesUserOwnThisRecord(userId, recordId)) {
            return "redirect:/redirect-all-renovations";
        }

        Optional<RenovationRecord> recordToUpdate = this.renovationService.getOneRenovationRecord(recordId.intValue());
        if (recordToUpdate.isPresent()) {
            RenovationRecord record = recordToUpdate.get();
            return "redirect:/renovation/" + userId + "/view/" + record.getRenovationId();
        }
        return "addTask.html";
    }

    /**
     * Adds renovation attributes to the given html model
     *
     * @param model            (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @param renovationRecord to display on the html page
     * @param userId           the id if the signed-in user
     */
    private void addRecordModelAttributes(Model model, RenovationRecord renovationRecord, Integer userId) {
        model.addAttribute("name", renovationRecord.getName());
        model.addAttribute("description", renovationRecord.getDescription());
        model.addAttribute("rooms", renovationRecord.getRooms());
        model.addAttribute("userId", userId);
        model.addAttribute("recordId", renovationRecord.getRenovationId());
    }
}