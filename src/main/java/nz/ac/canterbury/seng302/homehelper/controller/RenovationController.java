package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.service.RecordService;
import nz.ac.canterbury.seng302.homehelper.utility.Validation;
import org.springframework.ui.Model;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Arrays;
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
public class RenovationController {
    private final RecordService recordService;
    private Validation validation;

    @Autowired
    public RenovationController(RecordService recordService) {
        this.recordService = recordService;
    }

    /**
     * Redirects GET default url '/' to '/home'
     * @return redirect to /demo
     */
    @GetMapping("/record/new")
    public String newRecord(@RequestParam(value = "userId", required = false) Integer userId, Model model) {
        if (userId == null) {
            return "redirect:./home";
        }
        model.addAttribute("userId", userId);
        return "newRecord";
    }

    /**
     * Gets the renovation details from url parameters, validates and creates new record
     * @param name of renovation record
     * @param description of renovation record
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the next html page to load
     */
    @PostMapping("/record/view")
    public String submitRecord(@RequestParam(name="name") String name,
                               @RequestParam(name="description") String description,
                               @RequestParam(name="userId") int userId,
                                @RequestParam(name="name_room") String[] rooms,
                            Model model) {
        validation = new Validation(recordService);
        name = name.trim();
        description = description.trim();

        try {
            // Ensure validation passes before proceeding
            if (!validation.checkString(name)) {
                throw new IllegalArgumentException("Renovation record name must only include letters,\n" +
                        "numbers, spaces, dots, hyphens or apostrophes");
            }
            if (!validation.checkDuplicate(name)) {
                throw new IllegalArgumentException("Renovation record called " + name + " is not unique");
            }
            if (!validation.checkDescriptionNotLong(description)) {
                throw new IllegalArgumentException("Renovation record description must be 512 characters or less");
            }

            RenovationRecord record = new RenovationRecord(name, description, userId);
            record.setRoomsList(Arrays.stream(rooms).toList());
            recordService.newRenovationRecord(record);
            model.addAttribute("name", name);
            model.addAttribute("description", description);
            model.addAttribute("recordId", record.getId());
            model.addAttribute("userId", userId);
            return "redirect:/record/view?recordId=" + record.getId() + "&userId=" + userId;

        } catch (IllegalArgumentException e) {
            model.addAttribute("name", name.trim());
            model.addAttribute("description", description.trim());
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("userId", userId);
            model.addAttribute("renovationRecords", recordService.getRenovationRecords(null));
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
    @PostMapping("/record/update")
    public String updateRecord(@RequestParam(name="name") String name,
                               @RequestParam(name="description") String description,
                               @RequestParam(name="userId") int userId,
                               @RequestParam(value = "recordId") Integer recordId,
                               Model model) {

        validation = new Validation(recordService);
        name = name.trim();
        description = description.trim();
        Optional<RenovationRecord> recordOptional = recordService.getOneRenovationRecord(recordId);
        if (recordOptional.isEmpty()) {
            return "notFound";
        }
        RenovationRecord record = recordOptional.get();
        try {
            // Ensure validation passes before proceeding
            if (!validation.checkString(name)) {
                throw new IllegalArgumentException("Room name must only include letters,\n" +
                        "numbers, spaces, dots, hyphens or apostrophes");
            }
            if (!name.equals(record.getName())) {  // Only check duplicate if the name changes
                if (!validation.checkDuplicate(name)) {
                    throw new IllegalArgumentException("Room called " + name + " is not unique");
                }
            }
            // Update record details
            record.setName(name);
            record.setDescription(description);
            recordService.newRenovationRecord(record);
            model.addAttribute("name", name);
            model.addAttribute("description", description);
            model.addAttribute("recordId", record.getId());
            model.addAttribute("userId", userId);
            return "redirect:/records?userId=" + userId;

        } catch (IllegalArgumentException e) {
            model.addAttribute("name", name.trim());
            model.addAttribute("description", description.trim());
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("userId", userId);
            model.addAttribute("renovationRecords", recordService.getRenovationRecords(null));
        }

        return "editRecord";
    }

    /**
     * Displays the details of a newly created renovation record
     * @param recordId the id of the renovation record
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the html for displaying the new renovation record
     */
    @GetMapping("/record/edit")
    public String editRecord(@RequestParam(value = "recordId", required = false) Integer recordId,
                             @RequestParam(value = "userId", required = false) Integer userId,
                             Model model) {

        Optional<RenovationRecord> recordOptional = recordService.getOneRenovationRecord(recordId);
        if (recordOptional.isEmpty()) {
            return "notFound";
        }
        RenovationRecord record = recordOptional.get();
        // Update HTML to display details of the record
        model.addAttribute("name", record.getName());
        model.addAttribute("recordId", record.getId());
        model.addAttribute("description", record.getDescription());
        model.addAttribute("renovationRecords", recordService.getRenovationRecords(null));
        model.addAttribute("userId", userId);
        return "editRecord";
    }

    /**
     * Displays the details of a newly created renovation record
     * @param recordId the id of the renovation record
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the html for displaying the new renovation record
     */
    @GetMapping("/record/view")
    public String viewRecord(@RequestParam(value = "recordId", required = false) Integer recordId,
                             @RequestParam(value = "userId", required = false) Integer userId,
                             Model model) {

        // Get renovation record details
        Optional<RenovationRecord> recordOptional = recordService.getOneRenovationRecord(recordId);
        if (userId == null ) {
            return "mainWindow";  // User is not logged in
        }
        if (recordOptional.isEmpty()) {
            return "notFound";
        }
        RenovationRecord record = recordOptional.get();
        if (!(userId == record.getUserId())) {
            return "notFound";  // User not allowed to view other user renovations
        }

        // Update html to display details of record
        model.addAttribute("name", record.getName());
        model.addAttribute("description", record.getDescription());
        model.addAttribute("renovationRecords", recordService.getRenovationRecords(null));
        model.addAttribute("userId", userId);
        model.addAttribute("recordId", record.getId());
        model.addAttribute("rooms", record.getRooms());
        return "viewRecord";
    }

    /**
     * Populate html all records page with the renovation records in a grid
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the html for displaying all renovation records in a grid
     */
    @GetMapping("/records")
    public String viewAllRecords(@RequestParam(value = "userId", required = false) Integer userId, Model model) {
        List<RenovationRecord> records = recordService.getRenovationRecords(null);
        model.addAttribute("renovationRecords", records);
        model.addAttribute("userId", userId);
        return "allRecords";
    }
}