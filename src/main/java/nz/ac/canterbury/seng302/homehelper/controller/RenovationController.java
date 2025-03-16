package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.utility.RenovationValidation;
import org.springframework.ui.Model;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * Controller for the Renovation Records.
 * This controller takes its base code from the original template, with modifications.
 * Original comments below.
 * -
 * This is a basic spring boot controller, note the @link{Controller} annotation which defines this.
 * This controller defines endpoints as functions with specific HTTP mappings
 */
@Controller
@RequestMapping("/renovation")
public class RenovationController {
    private final RenovationService recordService;
    private RenovationValidation renovationValidation;

    @Autowired
    public RenovationController(RenovationService renovationService) {
        this.recordService = renovationService;
        renovationValidation = new RenovationValidation(renovationService);
    }

    /**
     * When user wants to create a new- record
     * If user signed in, method loads the new record page
     * If not signed in, method redirects to home page
     * @param userId the userId of user
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return Either redirect to home, or return new record page
     */
    @GetMapping("/new")
    public String newRecord(@RequestParam(value = "userId", required = false) Integer userId, Model model) {
        if (userId == null) {
            return "redirect:/home";
        }
        model.addAttribute("userId", userId);
        model.addAttribute("renovationRecords", recordService.getRenovationRecords(null));
        return "newRecord";
    }

    /**
     * Displays the details of a newly created renovation record for editing
     * @param recordId the id of the renovation record
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the html for displaying the new renovation record
     */
    @GetMapping("/edit")
    public String editRecord(@RequestParam(value = "recordId") Integer recordId,
                             @RequestParam(value = "userId") Integer userId,
                             Model model) {
        return getRecordView("editRecord", recordId, userId, model);
    }

    /**
     * Displays the details of a newly created renovation record
     * @param recordId the id of the renovation record
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the html for displaying the new renovation record
     */
    @GetMapping("/view")
    public String viewRecord(@RequestParam(value = "recordId") Integer recordId,
                             @RequestParam(value = "userId") Integer userId,
                             Model model) {
        return getRecordView("viewRecord", recordId, userId, model);
    }

    /**
     * Gets the renovation details from url parameters, runs validates and creates new record
     * @param name of renovation record
     * @param description of renovation record
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the next html page to load
     */
    @PostMapping("/submit")
    public String submitRecord(@RequestParam String name,
                               @RequestParam String description,
                               @RequestParam int userId,
                               @RequestParam(name = "rooms", required = false) List<String> rooms,
                               Model model) {
        try {
            validateRecord(name, description, rooms);
            // Create and save new renovation record
            RenovationRecord renovationRecord = new RenovationRecord(name.trim(), description.trim(), userId);
            renovationRecord.setRoomsList(rooms);
            recordService.newRenovationRecord(renovationRecord);
            // Update html model attributes
            addModelAttributes(model, renovationRecord, userId);
            return "redirect:/renovation/view?recordId=" + renovationRecord.getId() + "&userId=" + userId;
        } catch (IllegalArgumentException e) {
            handleValidationError(e, model, userId, name, description, rooms);
        }
        return "newRecord";
    }

    /**
     * Gets the renovation details from url parameters, validates and updates the record
     * @param name of renovation record
     * @param description of renovation record
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the next html page to load
     */
    @PostMapping("/update")
    public String updateRecord(@RequestParam String name,
                               @RequestParam String description,
                               @RequestParam int userId,
                               @RequestParam Integer recordId,
                               Model model) {
        Optional<RenovationRecord> recordOptional = recordService.getOneRenovationRecord(recordId);
        if (recordOptional.isEmpty()) {
            return "notFound";
        }
        RenovationRecord renovationRecord = recordOptional.get();
        try {
            if (!name.equals(renovationRecord.getName())) {
                validateRecord(name, description, null);
            }
            // Update renovation record details
            renovationRecord.setName(name.trim());
            renovationRecord.setDescription(description.trim());
            recordService.newRenovationRecord(renovationRecord);
            // Update html model attributes
            addModelAttributes(model, renovationRecord, userId);
            return "redirect:/renovation/all?userId=" + userId;
        } catch (IllegalArgumentException e) {
            addModelAttributes(model, renovationRecord, userId);
            handleValidationError(e, model, userId, name, description, null);
        }
        return "editRecord";
    }

    /**
     * Populate html all records page with the renovation records in a grid
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the html for displaying all renovation records in a grid
     */
    @GetMapping("/all")
    public String viewAllRecords(@RequestParam(value = "userId", required = false) Integer userId, Model model) {
        model.addAttribute("renovationRecords", recordService.getRenovationRecords(null));
        model.addAttribute("userId", userId);
        return "allRecords";
    }

    /**
     * Method returns unsigned in users to the home page,
     * disallows users to view other users renovations or
     * returns the next desired page.
     * @param viewName the html file name of the desired next page
     * @param recordId the renovation record that is being view/updated
     * @param userId the signed-in user
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return html file as a string to load the next page
     */
    private String getRecordView(String viewName, Integer recordId, Integer userId, Model model) {
        if (userId == null) {
            return "mainWindow";
        }
        Optional<RenovationRecord> recordOptional = recordService.getOneRenovationRecord(recordId);
        if (recordOptional.isEmpty() || recordOptional.get().getUserId() != userId) {
            return "notFound";
        }
        RenovationRecord renovationRecord = recordOptional.get();
        addModelAttributes(model, renovationRecord, userId);
        return viewName;
    }

    /**
     * Throws error message depending on what validation fails
     * @param name the renovation record name to validate
     * @param description the renovation description to validate
     */
    private void validateRecord(String name, String description, List<String> rooms) {
        if (!renovationValidation.validateRenovationName(name.trim())) {
            throw new IllegalArgumentException("Renovation record name must only include letters,\n" +
                    "numbers, spaces, dots, hyphens or apostrophes");
        }
        if (!renovationValidation.checkDuplicate(name.trim())) {
            throw new IllegalArgumentException("Renovation record called " + name + " is not unique");
        }
        if (!renovationValidation.checkDescriptionNotLong(description.trim())) {
            throw new IllegalArgumentException("Renovation record description must be 512 characters or less");
        }
        if (!renovationValidation.validateRoomName(rooms)) {
            throw new IllegalArgumentException("Renovation record room names must only include letters,\n" +
                    "numbers, spaces, dots, hyphens or apostrophes");
        }
    }

    /**
     * Adds renovation attributes to the given html model
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @param renovationRecord to display on the html page
     * @param userId the id if the signed-in user
     */
    private void addModelAttributes(Model model, RenovationRecord renovationRecord, Integer userId) {
        model.addAttribute("name", renovationRecord.getName());
        model.addAttribute("description", renovationRecord.getDescription());
        model.addAttribute("rooms", renovationRecord.getRooms());
        model.addAttribute("userId", userId);
        model.addAttribute("recordId", renovationRecord.getId());
        model.addAttribute("renovationRecords", recordService.getRenovationRecords(null));
    }

    /**
     * Sets the error message from e, and adds user input to html to retain input fields
     * @param e IllegalArgumentException to display type of error that occurred
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf
     */
    private void handleValidationError(IllegalArgumentException e, Model model, Integer userId, String name, String description, List<String> rooms) {
        model.addAttribute("name", name.trim());
        model.addAttribute("description", description.trim());
        model.addAttribute("errorMessage", e.getMessage());
        model.addAttribute("userId", userId);
        model.addAttribute("rooms", rooms);
        model.addAttribute("renovationRecords", recordService.getRenovationRecords(null));
    }
}