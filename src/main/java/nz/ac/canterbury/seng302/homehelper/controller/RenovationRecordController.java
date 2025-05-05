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
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static nz.ac.canterbury.seng302.homehelper.utility.AddAttributes.*;

@Controller
public class RenovationRecordController {
    private final RenovationService renovationService;
    private final RenovationValidator renovationValidator;
    private final SessionValidator sessionValidator;
    private final UserService userService;
    Logger logger = LoggerFactory.getLogger(RenovationRecordController.class);

    @Autowired
    public RenovationRecordController(RenovationService renovationService,
                                      RenovationValidator renovationValidator,
                                      SessionValidator sessionValidator,
                                      UserService userService) {
        this.renovationService = renovationService;
        this.renovationValidator = renovationValidator;
        this.sessionValidator = sessionValidator;
        this.userService = userService;
    }

    /**
     * redirects user to either login page or all renovations
     *
     * @return the html page to redirect user
     */
    @GetMapping("/redirect-all-renovations")
    public String redirectToAllRenovations() {
        String userEmail;
        try {
            userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (NullPointerException e) {
            logger.error("Unable to obtain user email");
            return "redirect:/login";
        }
        if (userEmail.equals("anonymousUser")) {
            return "redirect:/login";
        }
        Long id = userService.getUserByEmail(userEmail).get().getUid();
        Optional<UserProfile> user = userService.getUserById(id);
        if (user.isEmpty()) {
            return "redirect:/login";
        }
        return "redirect:renovation/all/" + id;
    }

    /**
     * Populate html all records page with the renovation records in a grid
     *
     * @return the html for displaying all renovation records in a grid
     */
    @GetMapping("/renovation/all/{id}")
    public String viewAllRecords(@PathVariable("id") Long userId, Model model) {
        List<RenovationRecord> renovations;
        Optional<UserProfile> user = this.userService.getUserById(userId);
        if (sessionValidator.isUserLoggedIn(userId) && user.isPresent()) {
            renovations = renovationService.getAllRenovationRecords(Math.toIntExact(userId));
            model.addAttribute("hasRenovations", !renovations.isEmpty());
            model.addAttribute("renovationRecords", renovations);
            addNavBarAttributes(userId, model, user.get().getFirstName(), renovations, userService.getUserProfilePicPath(user.get()));
            return "allRenovations";
        }
        return "redirect:/login";
    }

    /**
     * Displays and populates data for the edit renovation page
     *
     * @param recordId the id of the renovation record
     * @param userId   the id of the logged-in user
     * @param model    (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the next html page to load
     */
    @GetMapping("/renovation/{id}/edit/{recordId}")
    public String displayEditRecord(@PathVariable int recordId,
                                    @PathVariable("id") Long userId,
                                    Model model) {
        if (!sessionValidator.isUserLoggedIn(userId)) {
            return "redirect:/login";
        }
        if (!sessionValidator.doesUserOwnThisRecord(userId, (long) recordId)) {
            return "redirect:/redirect-all-renovations";
        }
        Optional<RenovationRecord> displayRecord = renovationService.getOneRenovationRecord(recordId);
        int userIdAsInt = userId.intValue();
        if (displayRecord.isPresent()) {
            RenovationRecord record = displayRecord.get();
            addRecordModelAttributes(model, record, userIdAsInt);
            UserProfile userProfile = userService.getUserById(userId).get();
            addNavBarAttributes(userId, model, userProfile.getFirstName(), renovationService.getAllRenovationRecords(userIdAsInt), userService.getUserProfilePicPath(userProfile));
            return "editRenovation.html";
        }
        model.addAttribute("loggedIn", false);
        return "redirect:/redirect-all-renovations";
    }

    /**
     * Gets the renovation details from url parameters, runs validates and updates the record
     *
     * @param name        of renovation record
     * @param description of renovation record
     * @param model       (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the next html page to load
     */
    @PostMapping("/renovation/{id}/edit/{recordId}")
    public String updateRecord(@PathVariable("id") Long userId,
                               @PathVariable("recordId") Long recordId,
                               @RequestParam String name,
                               @RequestParam String description,
                               @RequestParam(name = "rooms", required = false) List<String> rooms,
                               Model model) {
        if (!sessionValidator.isUserLoggedIn(userId)) {
            return "redirect:/login";
        }
        if (!sessionValidator.doesUserOwnThisRecord(userId, recordId)) {
            return "redirect:/redirect-all-renovations";
        }
        int userIdAsInt = userId.intValue();
        int recordIdAsInt = recordId.intValue();
        Optional<UserProfile> user = this.userService.getUserById(userId);
        if (user.isEmpty()) {
            return "redirect:/login";
        }
        // Create and save updating renovation record
        Optional<RenovationRecord> recordToUpdate = this.renovationService.getOneRenovationRecord(recordIdAsInt);
        if (recordToUpdate.isPresent()) {
            RenovationRecord record = recordToUpdate.get();
            Map<String, String> errors = renovationValidator.validateRecord(name, description, userIdAsInt, rooms, !record.getName().equals(name));
            if (errors.isEmpty()) {
                record.setName(name);
                record.setDescription(description);
                record.setRoomsList(rooms);
                renovationService.newRenovationRecord(record);
                // Update html model attributes
                addRecordModelAttributes(model, record, userIdAsInt);
                return "redirect:/renovation/" + userId + "/view/" + record.getRenovationId();
            } else {
                addErrorFields(model, errors);
                rePopulateRenovationFormFields(model, userIdAsInt, name, description, rooms);
            }
        }
        addNavBarAttributes(userId, model, user.get().getFirstName(), renovationService.getAllRenovationRecords(Math.toIntExact(userId)), userService.getUserProfilePicPath(user.get()));
        return "editRenovation.html";
    }

    /**
     * Gets the information of the user's record to display
     *
     * @param userId   the user id
     * @param recordId the record id
     * @param model    (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the viewRenovation.html page
     */
    @GetMapping("/renovation/{id}/view/{recordId}")
    public String viewRecord(@PathVariable("id") int userId,
                             @PathVariable("recordId") int recordId,
                             Model model) {
        if (sessionValidator.isUserLoggedIn((long) userId)) {
            Optional<UserProfile> user = this.userService.getUserById((long) userId);
            addNavBarAttributes((long) userId, model, user.get().getFirstName(), renovationService.getAllRenovationRecords(userId), userService.getUserProfilePicPath(user.get()));
            if (!sessionValidator.doesUserOwnThisRecord((long) userId, (long) recordId)) {
                model.addAttribute("errorMessage", "Renovation record does not exist");
                model.addAttribute("errorTitle", "Not Found 404");
                return "loggedInError";
            }
            Optional<RenovationRecord> recordToDisplay = this.renovationService.getOneRenovationRecord(recordId);
            if (recordToDisplay.isPresent()) {
                RenovationRecord record = recordToDisplay.get();
                addRecordModelAttributes(model, record, userId);
                return "viewRenovation";
            }
        }
        model.addAttribute("errorTitle", "Not Found 404");
        model.addAttribute("errorMessage", "To return to Main Page please click HomeHelper logo in the nav bar");
        return "loggedInError";
    }

    /**
     * Deletes the specified record from the user's collection.
     * When this deletion is successful, the navbar attributes are filled out AFTER the deletion,
     *  so that the model does not display it.
     * This uses a GetMapping instead of a DeleteMapping, because Thymeleaf doesn't seem to interact
     *  well with the latter.
     *
     * @param userId   the user id
     * @param recordId the record id
     * @param model    (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the viewRenovation.html page
     */
    @GetMapping("/renovation/{id}/delete/{recordId}")
    public String deleteRecord(@PathVariable("id") int userId,
                             @PathVariable("recordId") int recordId,
                             Model model) {
        if (sessionValidator.isUserLoggedIn((long) userId)) {
            Optional<UserProfile> user = this.userService.getUserById((long) userId);
            if (!sessionValidator.doesUserOwnThisRecord((long) userId, (long) recordId)) {
                addNavBarAttributes((long) userId, model, user.get().getFirstName(), renovationService.getAllRenovationRecords(userId), userService.getUserProfilePicPath(user.get()));
                model.addAttribute("errorMessage", "Renovation record does not exist");
                model.addAttribute("errorTitle", "Not Found 404");
                return "loggedInError";
            }
            Optional<RenovationRecord> recordToDelete = this.renovationService.getOneRenovationRecord(recordId);
            if (recordToDelete.isPresent()) {
                RenovationRecord record = recordToDelete.get();
                this.renovationService.deleteRenovationRecord(record.getName(), userId);
                addNavBarAttributes((long) userId, model, user.get().getFirstName(), renovationService.getAllRenovationRecords(userId), userService.getUserProfilePicPath(user.get()));
                return "redirect:/redirect-all-renovations";
            }
        }
        model.addAttribute("errorTitle", "Not Found 404");
        model.addAttribute("errorMessage", "To return to Main Page please click HomeHelper logo in the nav bar");
        return "loggedInError";
    }

    /**
     * When user wants to create a new-record
     * If user signed in, method loads the form page
     * If not signed in, method redirects to login page
     *
     * @return Either redirect to home, or return new record page
     */
    @GetMapping("/renovation/new")
    public String newRecord() {
        String userEmail;
        try {
            userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (NullPointerException e) {
            logger.error("Unable to obtain user email");
            return "redirect:/login";
        }
        if (userEmail.equals("anonymousUser")) {
            return "redirect:/login";
        }
        Long id = userService.getUserByEmail(userEmail).get().getUid();
        Optional<UserProfile> user = userService.getUserById(id);
        if (user.isEmpty()) {
            return "redirect:/login";
        }
        return "redirect:new/" + id;
    }

    /**
     * Displays and populates data for the new renovation page
     *
     * @param userId the id of the logged-in user
     * @param model  (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the next html page to load
     */
    @GetMapping("/renovation/new/{id}")
    public String displayNewRecord(@PathVariable("id") Long userId, Model model) {
        if (!sessionValidator.isUserLoggedIn(userId)) {
            return "redirect:/login";
        }
        UserProfile user = userService.getUserById(userId).get();
        addNavBarAttributes(userId, model, user.getFirstName(), renovationService.getAllRenovationRecords(userId.intValue()), userService.getUserProfilePicPath(user));
        return "newRenovation.html";
    }

    /**
     * Gets the renovation details from url parameters, runs validates and creates new record
     *
     * @param name        of renovation record
     * @param description of renovation record
     * @param model       (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the next html page to load
     */
    @PostMapping("/renovation/new/{id}")
    public String submitRecord(@PathVariable("id") Long userId,
                               @RequestParam String name,
                               @RequestParam String description,
                               @RequestParam(name = "rooms", required = false) List<String> rooms,
                               Model model) {
        if (!sessionValidator.isUserLoggedIn(userId)) {
            return "redirect:/login";
        }
        int userIdAsInt = userId.intValue();
        Optional<UserProfile> user = this.userService.getUserById(userId);
        if (user.isEmpty()) {
            return "redirect:/login";
        }

        name = name.trim();
        description = description.trim();
        Map<String, String> errors = renovationValidator.validateRecord(name, description, userIdAsInt, rooms, true);
        if (errors.isEmpty()) {
            // Create and save new renovation record
            RenovationRecord renovationRecord = new RenovationRecord(name, description, user.get());
            renovationRecord.setRoomsList(rooms);
            renovationService.newRenovationRecord(renovationRecord);
            // Update html model attributes
            addRecordModelAttributes(model, renovationRecord, userIdAsInt);
            return "redirect:/renovation/" + userId + "/view/" + renovationRecord.getRenovationId();
        } else {
            addErrorFields(model, errors);
            rePopulateRenovationFormFields(model, userIdAsInt, name, description, rooms);
            addNavBarAttributes(userId, model, user.get().getFirstName(), renovationService.getAllRenovationRecords(userId.intValue()), userService.getUserProfilePicPath(user.get()));
        }
        return "newRenovation";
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