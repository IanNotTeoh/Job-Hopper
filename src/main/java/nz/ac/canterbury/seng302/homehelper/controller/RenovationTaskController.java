package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.persistence.EntityNotFoundException;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import nz.ac.canterbury.seng302.homehelper.validator.RenovationValidator;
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

import java.text.ParseException;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import static nz.ac.canterbury.seng302.homehelper.utility.AddAttributes.*;

@Controller
public class RenovationTaskController {
    public static final String REDIRECT_LOGIN = "redirect:/login";
    private static final String REDIRECT_REDIRECT_ALL_RENOVATIONS = "redirect:/redirect-all-renovations";
    private final SessionValidator sessionValidator;
    private final RenovationValidator renovationValidator;
    private final RenovationService renovationService;
    private final TaskService taskService;
    Logger logger = LoggerFactory.getLogger(RenovationTaskController.class);

    @Autowired
    RenovationTaskController(SessionValidator sessionValidator,
                             RenovationValidator renovationValidator,
                             RenovationService renovationService,
                             TaskService taskService) {
        this.sessionValidator = sessionValidator;
        this.renovationValidator = renovationValidator;
        this.renovationService = renovationService;
        this.taskService = taskService;
    }

    /**
     * Displays and populates data for adding renovation task page
     *
     * @param userId   the id of the logged-in user
     * @param recordId the record id of the renovation record
     * @param model    (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the next html page to load
     */
    @GetMapping("/renovation/{id}/task/new/{recordId}")
    public String displayNewTask(@PathVariable("id") Long userId,
                                 @PathVariable("recordId") Long recordId,
                                 @RequestParam(value = "taskRooms", required
                                         = false) List<Room> selectedRoomIds,
                                 Model model) {
        logger.info("GET /renovation/{id}/task/new/{recordId}");

        String redirect = checkAuthenticatedUser(userId, recordId);
        if (redirect != null) return redirect;
        Optional<RenovationRecord> displayRecord = renovationService.getOneRenovationRecord(recordId.intValue());
        if (displayRecord.isPresent()) {
            RenovationRecord renovationRecord = displayRecord.get();
            rePopulateExistingRenovationFormFields(model, renovationRecord, userId.intValue());
            if (selectedRoomIds != null) {
                model.addAttribute("taskRooms", selectedRoomIds);
            }
            return "addTask.html";
        }
        return REDIRECT_REDIRECT_ALL_RENOVATIONS;
    }

    /**
     * Handles the submission of the "Add Renovation Task" form. It processes and displays
     * relevant data for creating a new task related to a specific renovation record.
     *
     * @param userId          the ID of the logged-in user
     * @param recordId        the ID of the renovation record to which the task is being added
     * @param taskName        the name of the new task
     * @param taskDescription a textual description of the task
     * @param taskRooms       the list of selected room names for this task (optional)
     * @param date            the date of the task, formatted as "dd/MM/yyyy" (optional)
     * @param model           the model used to pass attributes to the Thymeleaf view
     * @return the name of the HTML template (view) to render next
     */
    @PostMapping("/renovation/{id}/task/new/{recordId}")
    public String createNewTask(@PathVariable("id") Long userId,
                                @PathVariable("recordId") Long recordId,
                                @RequestParam String taskName,
                                @RequestParam String taskDescription,
                                @RequestParam(name = "taskRooms", required = false) List<Long> taskRooms,
                                @RequestParam(value = "date", required = false)
                                @DateTimeFormat(pattern = "dd/MM/yyyy") String date,
                                Model model) {

        String redirect = checkAuthenticatedUser(userId, recordId);
        if (redirect != null) return redirect;
        Optional<RenovationRecord> recordToUpdate = this.renovationService.getOneRenovationRecord(recordId.intValue());
        if (recordToUpdate.isPresent()) {
            RenovationRecord renovationRecord = recordToUpdate.get();
            List<Room> allRooms = renovationService.getRoomsByRenovationId(renovationRecord.getRenovationId()).get();
            List<Room> selectedRooms = renovationService.getSelectedRooms(recordId, taskRooms);
            taskName = taskName.trim();
            taskDescription = taskDescription.trim();
            HashMap<String, String> errors = renovationValidator.validateTask(taskName, taskDescription, date);
            if (errors.isEmpty()) {
                try {
                    taskService.createTask(taskName, taskDescription, selectedRooms,
                            date, renovationRecord);
                } catch (Exception e) {
                    logger.error(e.getMessage());
                }
                return "redirect:/renovation/" + userId + "/view/" + renovationRecord.getRenovationId();
            } else {
                // Re populate model attributes
                addErrorFields(model, errors);
                rePopulateExistingRenovationFormFields(model, recordToUpdate.get(), userId.intValue());
                addTaskModelAttributes(model, taskName, taskDescription, allRooms, taskRooms, date);
            }
        }
        return "addTask.html";
    }

    /**
     * Displays and populates data for the edit task page.
     *
     * @param recordId the id of the renovation record
     * @param userId   the id of the logged-in user
     * @param taskId   the id of the task for this renovation record
     * @param model    (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the next html page to load
     */
    @GetMapping("/renovation/{id}/task/edit/{recordId}/{taskId}")
    public String displayEditRecord(@PathVariable int recordId,
                                    @PathVariable("id") Long userId,
                                    @PathVariable int taskId,
                                    Model model) {
        String redirect = checkAuthenticatedUser(userId, (long) recordId);
        if (redirect != null) return redirect;
        Optional<Task> displayTask = taskService.getOneTask((long) taskId);
        Optional<RenovationRecord> owningRecord = renovationService.getOneRenovationRecord(recordId);
        if (displayTask.isPresent() && owningRecord.isPresent()) {
            Task editTask = displayTask.get();
            RenovationRecord thisRecord = owningRecord.get();
            List<Room> allRooms = renovationService.getRoomsByRenovationId(thisRecord.getRenovationId()).get();
            List<Long> taskRooms = renovationService.getRoomIds((long) recordId, editTask.getRooms());
            String localDate = null;
            if (editTask.getDueDate() != null) {
                localDate = editTask.getDueDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            }
            addTaskModelAttributes(model, editTask.getName(), editTask.getDescription(), allRooms, taskRooms, localDate);
            model.addAttribute("name", thisRecord.getName());
            return "editTask.html";
        }
        model.addAttribute("loggedIn", false);
        return REDIRECT_REDIRECT_ALL_RENOVATIONS;
    }

    /**
     * Handles the submission of the "Edit Renovation Task" form, processing and displaying
     * relevant data for editing an existing task specified by an ID.
     *
     * @param userId          The ID of the logged-in user
     * @param recordId        The ID of the renovation record to which the task belongs
     * @param taskId          The ID of the task that is being edited
     * @param taskName        The updated name of the task
     * @param taskDescription The updated textual description of the task
     * @param taskRooms       The updated list of selected room names for this task (optional)
     * @param date            The updated date of the task, formatted as "dd/MM/yyyy" (optional)
     * @param model           The model used to pass attributes to the Thymeleaf view
     * @return the name of the HTML template (view) to render next, either editTask.html if the submitted information was
     *         invalid, or the view page for the task's associated renovation record.
     */
    @PostMapping("/renovation/{id}/task/edit/{recordId}/{taskId}")
    public String editTask(@PathVariable("id") Long userId,
                           @PathVariable("recordId") Long recordId,
                           @PathVariable Long taskId,
                           @RequestParam String taskName,
                           @RequestParam String taskDescription,
                           @RequestParam(name = "taskRooms", required = false) List<Long> taskRooms,
                           @RequestParam(value = "date", required = false)
                           @DateTimeFormat(pattern = "dd/MM/yyyy") String date,
                           Model model) {

        String redirect = checkAuthenticatedUser(userId, recordId);
        if (redirect != null) return redirect;
        Optional<RenovationRecord> recordToUpdate = this.renovationService.getOneRenovationRecord(recordId.intValue());
        Optional<Task> displayTask = taskService.getOneTask(taskId);
        if (displayTask.isPresent() && recordToUpdate.isPresent()) {
            Task editTask = displayTask.get();
            RenovationRecord renovationRecord = recordToUpdate.get();
            List<Room> allRooms = renovationService.getRoomsByRenovationId(renovationRecord.getRenovationId()).get();
            List<Room> selectedRooms = renovationService.getSelectedRooms(recordId, taskRooms);
            taskName = taskName.trim();
            taskDescription = taskDescription.trim();
            HashMap<String, String> errors = renovationValidator.validateTask(taskName, taskDescription, date);
            if (errors.isEmpty()) {
                try {
                    updateTaskEntity(editTask, taskName, taskDescription, selectedRooms, date);
                } catch (Exception e) {
                    logger.error(e.getMessage());
                }
                return "redirect:/renovation/" + userId + "/view/" + renovationRecord.getRenovationId();
            } else {
                addErrorFields(model, errors);
                rePopulateExistingRenovationFormFields(model, recordToUpdate.get(), userId.intValue());
                addTaskModelAttributes(model, taskName, taskDescription, allRooms, taskRooms, date);
            }
        }
        return "editTask.html";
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
     * Updates the icon of a renovation's task.
     *
     * @param taskId    the ID of the task
     * @param iconClass the CSS class representing the new icon for the task
     * @param recordId  the ID of the renovation record
     * @return ResponseEntity containing a status code and message:
     *      200 OK if the update is successful
     *      404 Not Found if the task is not found
     *      500 Internal Server Error for other unexpected errors
     */
    @PostMapping("/renovation/{id}/task/icon/update/{recordId}")
    @ResponseBody // this is used to return a plain text not a view
    public ResponseEntity<String> updateTaskIcon(@RequestParam Long taskId,
                                                 @RequestParam String iconClass,
                                                 @PathVariable("recordId") Long recordId) {
       try {
            taskService.updateIcon(taskId, iconClass);
            logger.info("POST /renovation/{id}/task/icon/update/{recordId}");
            return ResponseEntity.ok().body("OK"); //HTTP 200 OK
       } catch (EntityNotFoundException e) {
           return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Task not found"); //404
       } catch (Exception e) {
           return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal server error"); //500
       }
    }

    /**
     * Handles AJAX autocomplete requests for tag names associated with a renovation task.
     * This endpoint is triggered via jQuery UI autocomplete and returns a list of tag names
     * that partially match the query string provided by the user.
     *
     * @param userId   the ID of the authenticated user
     * @param recordId the ID of the renovation record being edited
     * @param query    the partial input from the user used to filter tag names
     * @return a list of matching tag names, or an empty list if the user is not authorized
     */
    @GetMapping("/renovation/{id}/task/edit/{recordId}/tags")
    @ResponseBody
    public List<String> getAutocompleteTags(@PathVariable("id") Long userId,
                                            @PathVariable("recordId") Long recordId,
                                            @RequestParam("q") String query) {
        logger.info("GET /renovation/{id}/task/edit/{recordId}/tags");
        String redirect = checkAuthenticatedUser(userId, recordId);
        if (redirect != null) return Collections.emptyList(); // Don't return a String!

        return renovationService.getTagFromQuery(query); // should return List<String>
    }


    /**
     * Updates a Task entity in the database with the supplied information. Helper function.
     *
     * @param task          Task, The task to be updated.
     * @param name          String, The new name of the task.
     * @param description   String, The new description of the task.
     * @param rooms         List<Room>, The tasks's new list of rooms.
     * @param date          String, The new date for the task.
     * @throws ParseException   Thrown when the date parameter cannot be parsed properly to be turned into a LocalDate.
     *                          This is passed up to the method's invoker, to be handled there.
     */
    private void updateTaskEntity(Task task, String name, String description, List<Room> rooms, String date) throws ParseException {
        task.setName(name);
        task.setDescription(description);
        task.setRoomsList(rooms);
        task.setDate(renovationService.returnFormattedLocalDate(date));
        taskService.updateTask(task);
    }
}