package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.service.RecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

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
public class viewRecordController {
    private final RecordService recordService;

    @Autowired
    public viewRecordController(RecordService recordService) {
        this.recordService = recordService;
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