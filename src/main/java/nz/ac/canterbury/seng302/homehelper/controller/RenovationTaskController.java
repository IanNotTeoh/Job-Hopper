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
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static nz.ac.canterbury.seng302.homehelper.utility.AddAttributes.addNavBarAttributes;

@Controller
public class RenovationTaskController {

    private final SessionValidator sessionValidator;
    private final RenovationService renovationService;
    private final UserService userService;
    Logger logger = LoggerFactory.getLogger(RenovationRecordController.class);

    @Autowired
    RenovationTaskController(SessionValidator sessionValidator,
                             RenovationService renovationService,
                             UserService userService) {
        this.sessionValidator = sessionValidator;
        this.renovationService = renovationService;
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
                                @RequestParam String taskName,
                                @RequestParam String taskDescription,
                                @RequestParam(name = "rooms", required = false) List<String> taskRooms,
                                @RequestParam(value = "date", required = false)
                                    @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate date,
                                Model model) {
        logger.info("POST /renovation/{id}/task/new/{recordId}");

        //todo: below loggers were used during manual testing and can be removed after we create task entity
        logger.info("Received Task Name: " + taskName);
        logger.info("Received Task Description: " + taskDescription);
        logger.info("Received Rooms: " + taskRooms);
        logger.info("Received Date: " + date);

        if (!sessionValidator.isUserLoggedIn(userId)) {
            return "redirect:/login";
        }
        if (!sessionValidator.doesUserOwnThisRecord(userId, recordId)) {
            return "redirect:/redirect-all-renovations";
        }
        // todo: 1. validate task data - remember to trim the input first
        // todo: 2. create task object
        // todo: 3. assign task to below record
        UserProfile user = userService.getUserById(userId).get();
        Optional<RenovationRecord> recordToUpdate = this.renovationService.getOneRenovationRecord(recordId.intValue());
        if (recordToUpdate.isPresent()) {
            RenovationRecord record = recordToUpdate.get();
            return "redirect:/renovation/" + userId + "/view/" + record.getRenovationId();
        }

        // Re populate model attributes, error has occurred
        addRecordModelAttributes(model, recordToUpdate.get(), userId.intValue());
        addTaskModelAttributes(model, taskName, taskDescription, taskRooms, date);
        addNavBarAttributes(userId, model, user.getFirstName(), renovationService.getAllRenovationRecords(userId.intValue()), userService.getUserProfilePicPath(user));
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

    /**
     * Populates the model with the user’s input so that form fields retain their values
     * after validation errors.
     *
     * @param model            the Spring MVC Model to which attributes are added
     * @param taskName         the name of the task entered by the user
     * @param taskDescription  the description of the task entered by the user
     * @param rooms            the list of room names selected for this task
     * @param date             the date chosen by the user for the renovation task
     */
    public void addTaskModelAttributes(Model model, String taskName, String taskDescription, List<String> rooms, LocalDate date) {
        model.addAttribute("taskName", taskName);
        model.addAttribute("taskDescription", taskDescription);
        model.addAttribute("rooms", rooms);
        model.addAttribute("date", date);
    }
}