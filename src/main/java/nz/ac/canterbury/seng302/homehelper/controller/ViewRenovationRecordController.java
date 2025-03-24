package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.springframework.ui.Model;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class ViewRenovationRecordController {

    private final SessionValidator sessionValidator;

    private final RenovationService renovationService;

    @Autowired
    public ViewRenovationRecordController(SessionValidator sessionValidator, RenovationService renovationService) {
        this.sessionValidator = sessionValidator;
        this.renovationService = renovationService;
    }

    @GetMapping("/renovation/view/{id}/{recordId}")
    public String viewRecord(@PathVariable("id") int userId,
                             @PathVariable("recordId") int recordId,
                             Model model) {
        List<RenovationRecord> renovations = new ArrayList<>();
        if (sessionValidator.isUserLoggedIn((long) userId)) {
            Optional<RenovationRecord> recordToDisplay = this.renovationService.getOneRenovationRecord(recordId);
            renovations = renovationService.getAllRenovationRecords(Math.toIntExact(userId));
            if (recordToDisplay.isPresent()) {
                RenovationRecord record = recordToDisplay.get();
                model.addAttribute("name", record.getName());
                model.addAttribute("description", record.getDescription());
                model.addAttribute("rooms", record.getRooms());
                model.addAttribute("renovationRecords", renovations);
                model.addAttribute("userId", userId);
                return "viewRecord";
            }
        }
        model.addAttribute("error", "User not found");
        return "forward:/error";
    }
}
