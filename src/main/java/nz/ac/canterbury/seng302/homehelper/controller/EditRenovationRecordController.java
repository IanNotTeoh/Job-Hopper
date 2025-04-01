package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.RenovationValidation;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

@Controller
public class EditRenovationRecordController {
    Logger logger = LoggerFactory.getLogger(EditRenovationRecordController.class);
    private final RenovationService renovationService;
    private final RenovationValidation renovationValidation;
    private final SessionValidator sessionValidator;
    private final UserService userService;

    @Autowired
    public EditRenovationRecordController(RenovationService renovationService,
                                          RenovationValidation renovationValidation,
                                          SessionValidator sessionValidator,
                                          UserService userService) {
        this.renovationService = renovationService;
        this.renovationValidation = renovationValidation;
        this.sessionValidator = sessionValidator;
        this.userService = userService;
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
    public String displayEditRecord(@PathVariable int recordId, @PathVariable("id") Long userId, Model model) {
        if (!sessionValidator.isUserLoggedIn(userId)) {
            return "redirect:/login";
        }
        if (!sessionValidator.doesUserOwnThisRecord(userId, (long) recordId)) {
            return "redirect:/redirectToAllRenovations";
        }
        Optional<RenovationRecord> displayRecord = renovationService.getOneRenovationRecord(recordId);
        Optional<UserProfile> user = this.userService.getUserById((long) userId);
        int userIdAsInt = userId.intValue();
        if (displayRecord.isPresent()) {
            RenovationRecord record = displayRecord.get();
            addModelAttributes(model, record, userIdAsInt);
            model.addAttribute("firstName", user.get().getFirstName());
            model.addAttribute("loggedIn", true);
            model.addAttribute("profileImage", userService.getUserProfilePicPath(user.get()));
            return "editRecord.html";
        }
        model.addAttribute("loggedIn", false);
        return "redirect:/redirectToAllRenovations";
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
        if (!sessionValidator.doesUserOwnThisRecord(userId, (long) recordId)) {
            return "redirect:/redirectToAllRenovations";
        }
        int userIdAsInt = userId.intValue();
        int recordIdAsInt = recordId.intValue();
        try {
            Optional<UserProfile> user = this.userService.getUserById(userId);
            if (user.isEmpty()) {
                throw new IllegalArgumentException("User doesn't exist");
            }
            // Create and save updating renovation record
            Optional<RenovationRecord> recordToUpdate = this.renovationService.getOneRenovationRecord(recordIdAsInt);
            if (recordToUpdate.isPresent()) {
                RenovationRecord record = recordToUpdate.get();
                renovationValidation.validateRecord(name, description, userIdAsInt, rooms, !record.getName().equals(name));
                record.setName(name);
                record.setDescription(description);
                record.setRoomsList(rooms);
                renovationService.newRenovationRecord(record);
                // Update html model attributes
                addModelAttributes(model, record, userIdAsInt);
                return "redirect:/renovation/" + userId + "/view/" + record.getRenovationId();
            }
        } catch (IllegalArgumentException e) {
            handleValidationError(e, model, userIdAsInt, name, description, rooms);
        }
        addNavBarAttributes(userId, model, userService.getUserById(userId).get());
        return "editRecord.html";
    }

    /**
     * Adds renovation attributes to the given html model
     *
     * @param model            (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @param renovationRecord to display on the html page
     * @param userId           the id if the signed-in user
     */
    private void addModelAttributes(Model model, RenovationRecord renovationRecord, Integer userId) {
        model.addAttribute("name", renovationRecord.getName());
        model.addAttribute("description", renovationRecord.getDescription());
        model.addAttribute("rooms", renovationRecord.getRooms());
        model.addAttribute("userId", userId);
        model.addAttribute("recordId", renovationRecord.getRenovationId());
        model.addAttribute("renovationRecords", renovationService.getAllRenovationRecords(userId));
    }

    /**
     * Sets the error message from e, and adds user input to html to retain input fields
     *
     * @param e     IllegalArgumentException to display type of error that occurred
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf
     */
    private void handleValidationError(IllegalArgumentException e, Model model, Integer userId, String name, String description, List<String> rooms) {
        model.addAttribute("name", name.trim());
        model.addAttribute("description", description.trim());
        model.addAttribute("errorMessage", e.getMessage());
        model.addAttribute("userId", userId);
        model.addAttribute("rooms", rooms);
        model.addAttribute("renovationRecords", renovationService.getAllRenovationRecords(userId));
    }

    /**
     * Adds the required attributes to populate the nav bar
     *
     * @param userId       the current logged-in user id
     * @param model        the model of the page
     * @param loggedInUser the logged-in UserProfile
     */
    private void addNavBarAttributes(Long userId, Model model, UserProfile loggedInUser) {
        List<RenovationRecord> renovations;
        renovations = renovationService.getAllRenovationRecords(Math.toIntExact(userId));
        model.addAttribute("renovationRecords", renovations);
        model.addAttribute("loggedIn", true);
        model.addAttribute("profileImage", userService.getUserProfilePicPath(loggedInUser));
        model.addAttribute("firstName", loggedInUser.getFirstName());
    }
}