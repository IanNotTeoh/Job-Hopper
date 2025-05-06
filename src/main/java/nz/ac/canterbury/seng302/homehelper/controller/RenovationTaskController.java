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
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static nz.ac.canterbury.seng302.homehelper.utility.AddAttributes.*;

@Controller
public class RenovationTaskController {
    private final SessionValidator sessionValidator;
    private final RenovationValidator renovationValidator;
    private final RenovationService renovationService;
    private final UserService userService;
    Logger logger = LoggerFactory.getLogger(RenovationRecordController.class);

    @Autowired
    RenovationTaskController(SessionValidator sessionValidator,
                             RenovationValidator renovationValidator,
                             RenovationService renovationService,
                             UserService userService) {
        this.sessionValidator = sessionValidator;
        this.renovationValidator = renovationValidator;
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
            rePopulateExistingRenovationFormFields(model, record, userId.intValue());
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
                                @RequestParam(name = "rooms", required = false) List<String> rooms,
                                @RequestParam(name = "taskRooms", required = false) List<String> taskRooms,
                                @RequestParam(name = "taskRoomIndicesList", required = false) List<String> taskRoomIndicesList,
                                @RequestParam(value = "date", required = false)
                                    @DateTimeFormat(pattern = "dd/MM/yyyy") String date,
                                Model model) {
        logger.info("POST /renovation/{id}/task/new/{recordId}");

        //todo: below loggers were used during manual testing and can be removed after we create task entity
        logger.info("Received Task Name: " + taskName);
        logger.info("Received Task Description: " + taskDescription);
        logger.info("Received Task Rooms: " + taskRooms);
        logger.info("Received Reno Rooms: " + rooms);
        logger.info("Received Task Rooms Indices: " + taskRoomIndicesList);
        logger.info("Received Date: " + date);

        if (!sessionValidator.isUserLoggedIn(userId)) {
            return "redirect:/login";
        }
        if (!sessionValidator.doesUserOwnThisRecord(userId, recordId)) {
            return "redirect:/redirect-all-renovations";
        }
        UserProfile user = userService.getUserById(userId).get();
        Optional<RenovationRecord> recordToUpdate = this.renovationService.getOneRenovationRecord(recordId.intValue());
        if (recordToUpdate.isPresent()) {
            RenovationRecord record = recordToUpdate.get();

            // Validation
            taskName = taskName.trim();
            taskDescription = taskDescription.trim();
            HashMap<String, String> errors = renovationValidator.validateTask(taskName, taskDescription, taskRooms, date);
            if (errors.isEmpty()) {
                // todo: create task object and assign it to renovation

                return "redirect:/renovation/" + userId + "/view/" + record.getRenovationId();
            }
            else {
                addErrorFields(model, errors);
            }
        }
        List<String> uniqueTaskRooms = taskRoomIndicesList.stream()
                .distinct()
                .collect(Collectors.toList());
        // Re populate model attributes
        rePopulateExistingRenovationFormFields(model, recordToUpdate.get(), userId.intValue());
        addTaskModelAttributes(model, taskName, taskDescription, rooms, taskRooms, uniqueTaskRooms, date);
        addNavBarAttributes(userId, model, user.getFirstName(), renovationService.getAllRenovationRecords(userId.intValue()), userService.getUserProfilePicPath(user));
        return "addTask.html";
    }
}