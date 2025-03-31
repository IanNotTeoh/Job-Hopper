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
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/renovation")
public class NewRenovationRecordController {

    private final RenovationService renovationService;
    private final RenovationValidation renovationValidation;
    Logger logger = LoggerFactory.getLogger(NewRenovationRecordController.class);
    private final UserService userService;
    private final SessionValidator sessionValidator;

    @Autowired
    public NewRenovationRecordController(SessionValidator sessionValidator, RenovationService renovationService, UserService userService, RenovationValidation renovationValidation) {
        this.renovationService = renovationService;
        this.renovationValidation = renovationValidation;
        this.userService = userService;
        this.sessionValidator = sessionValidator;
    }

    /**
     * When user wants to create a new-record
     * If user signed in, method loads the form page
     * If not signed in, method redirects to login page
     *
     * @return Either redirect to home, or return new record page
     */
    @GetMapping("/new")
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
    @GetMapping("/new/{id}")
    public String displayNewRecord(@PathVariable("id") Long userId, Model model) {
        if (!sessionValidator.isUserLoggedIn(userId)) {
            return "redirect:/login";
        }
        ;
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        Long id = userService.getUserByEmail(userEmail).get().getUid();
        Optional<UserProfile> user = userService.getUserById(id);
        model.addAttribute("userId", userId);
        model.addAttribute("firstName", user.get().getFirstName());
        model.addAttribute("loggedIn", true);
        model.addAttribute("userId", id);
        List<RenovationRecord> renovations = renovationService.getAllRenovationRecords(Math.toIntExact(id));
        model.addAttribute("renovationRecords", renovations);
        model.addAttribute("profileImage", userService.getUserProfilePicPath(user.get()));
        return "newRecord.html";
    }

    /**
     * Gets the renovation details from url parameters, runs validates and creates new record
     *
     * @param name        of renovation record
     * @param description of renovation record
     * @param model       (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the next html page to load
     */
    @PostMapping("/new/{id}")
    public String submitRecord(@PathVariable("id") Long userId,
                               @RequestParam String name,
                               @RequestParam String description,
                               @RequestParam(name = "rooms", required = false) List<String> rooms,
                               Model model) {
        if (!sessionValidator.isUserLoggedIn(userId)) {
            return "redirect:/login";
        }
        ;
        int userIdAsInt = userId.intValue();
        Optional<UserProfile> user = this.userService.getUserById(userId);
        try {
            renovationValidation.validateRecord(name, description, userIdAsInt, rooms, true);
            if (user.isEmpty()) {
                throw new IllegalArgumentException("User doesn't exist");
            }
            // Create and save new renovation record
            RenovationRecord renovationRecord = new RenovationRecord(name.trim(), description.trim(), user.get());
            renovationRecord.setRoomsList(rooms);
            renovationService.newRenovationRecord(renovationRecord);
            // Update html model attributes
            addModelAttributes(model, renovationRecord, userIdAsInt);
            return "redirect:/renovation/" + userId + "/view/" + renovationRecord.getRenovationId();
        } catch (IllegalArgumentException e) {
            handleValidationError(e, model, userIdAsInt, name, description, rooms, user);
        }
        return "newRecord";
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
    private void handleValidationError(IllegalArgumentException e, Model model, Integer userId, String name,
                                       String description, List<String> rooms, Optional<UserProfile> user) {
        model.addAttribute("name", name.trim());
        model.addAttribute("description", description.trim());
        model.addAttribute("errorMessage", e.getMessage());
        model.addAttribute("userId", userId);
        model.addAttribute("rooms", rooms);
        model.addAttribute("renovationRecords", renovationService.getAllRenovationRecords(userId));
        model.addAttribute("firstName", user.get().getFirstName());
        model.addAttribute("loggedIn", true);
        model.addAttribute("profileImage", userService.getUserProfilePicPath(user.get()));
    }
}