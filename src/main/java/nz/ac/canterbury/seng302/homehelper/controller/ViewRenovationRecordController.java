package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.springframework.ui.Model;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
public class ViewRenovationRecordController {

    private final SessionValidator sessionValidator;

    private final RenovationService renovationService;

    private final UserService userService;

    @Autowired
    public ViewRenovationRecordController(SessionValidator sessionValidator, RenovationService renovationService, UserService userService) {
        this.sessionValidator = sessionValidator;
        this.renovationService = renovationService;
        this.userService = userService;
    }

    @GetMapping("/renovation/view/{id}/{recordId}")
    public String viewRecord(@PathVariable("id") int userId,
                             @PathVariable("recordId") int recordId,
                             Model model) {
        List<RenovationRecord> renovations;
        if (sessionValidator.isUserLoggedIn((long) userId)) {
            Optional<RenovationRecord> recordToDisplay = this.renovationService.getOneRenovationRecord(recordId);
            renovations = renovationService.getAllRenovationRecords(Math.toIntExact(userId));
            Optional<UserProfile> user = this.userService.getUserById((long) userId);
            if (recordToDisplay.isPresent() && user.isPresent()) {
                RenovationRecord record = recordToDisplay.get();
                model.addAttribute("name", record.getName());
                model.addAttribute("description", record.getDescription());
                model.addAttribute("rooms", record.getRooms());
                model.addAttribute("renovationRecords", renovations);
                model.addAttribute("userId", userId);
                model.addAttribute("firstName", user.get().getFirstName());
                model.addAttribute("loggedIn", true);
                if (user.get().getProfilePicFilePath() != null) {
                    String userFilePath = user.get().getProfilePicFilePath();
                    model.addAttribute("profileImage", "/profilePic/"+userService.getProfilePicFileName(userFilePath));
                } else {
                    model.addAttribute("profileImage", "/css/images/default_profile.png/");
                }
                return "viewRecord";
            }
        }
        model.addAttribute("error", "User not found");
        model.addAttribute("loggedIn", false);
        return "forward:/error";
    }
}
