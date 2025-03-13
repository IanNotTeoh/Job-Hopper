package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.service.RecordService;
import nz.ac.canterbury.seng302.homehelper.utility.Validation;
import org.springframework.ui.Model;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Controller for the New Record Page.
 * This controller takes its base code from the original template, with modifications.
 * Original comments below.
 * -
 * This is a basic spring boot controller, note the @link{Controller} annotation which defines this.
 * This controller defines endpoints as functions with specific HTTP mappings
 */
@Controller
public class NewRecordController {
    private final RecordService recordService;
    private Validation validation;
    //private List<String> roomList = new ArrayList<>();

    @Autowired
    public NewRecordController(RecordService recordService) {
        this.recordService = recordService;
    }

    /**
     * Redirects GET default url '/' to '/demo'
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
     * Chatgpt wrote some (the code that interacts with html) as still learning
     *
     * @param roomName Name of the room being added
     * @return returns name of Thymeleaf template
     */
    /*
    @ResponseBody
    public List<String> addRoom(@RequestParam("name_room") String roomName) {
        validation = new Validation(recordService);
        List<String> response = new ArrayList<>();
        try {
            // Re-using code for renovation records and changing it for rooms
            if (!validation.checkString(roomName)) {
                throw new IllegalArgumentException("Room name must only include letters,\n" +
                        "numbers, spaces, dots, hyphens or apostrophes");
            } if (!validation.checkDuplicateRoom(roomName, roomList)) {
                throw new IllegalArgumentException("Room called " + roomName + " is not unique");
            }
            roomList.add(roomName);
            logger.info("Added room: " + roomName);
            response.add(roomName);
        } catch (IllegalArgumentException e) {
            logger.warn("Room add error: " + e.getMessage());
        }
        return response;
    }

    /**
     * @param roomName Name of the room being removed
     * @return returns name of Thymeleaf template
     */
    /*
    @ResponseBody
    public List<String> removeRoom(@RequestParam("name_room") String roomName) {
        roomList.remove(roomName);
        List<String> response = new ArrayList<>();
        logger.info("Removed room: " + roomName);
        response.add(roomName);
        return response;
    }*/
}
