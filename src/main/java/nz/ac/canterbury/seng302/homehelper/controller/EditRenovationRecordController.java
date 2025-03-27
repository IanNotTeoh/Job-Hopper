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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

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

    @GetMapping("/renovation/{id}/edit/{recordId}")
    public String displayEditRecord(@PathVariable int recordId, @PathVariable("id") Long userId, Model model) {
        if (!sessionValidator.isUserLoggedIn(userId)){
            return "redirect:/login";
        }
        Optional<RenovationRecord> displayRecord = renovationService.getOneRenovationRecord(recordId);
        Optional<UserProfile> user = this.userService.getUserById((long) userId);
        List<RenovationRecord> renovations = renovationService.getAllRenovationRecords(Math.toIntExact(userId));
        if(displayRecord.isPresent()) {
            RenovationRecord record = displayRecord.get();
            model.addAttribute("renovationRecords", renovations);
            model.addAttribute("recordId", recordId);
            model.addAttribute("name", record.getName());
            model.addAttribute("description", record.getDescription());
            model.addAttribute("rooms", record.getRooms());
            model.addAttribute("rooms", record.getRooms());

            model.addAttribute("userId", userId);
            model.addAttribute("firstName", user.get().getFirstName());
            model.addAttribute("loggedIn", true);
            if (user.get().getProfilePicFilePath() != null) {
                String userFilePath = user.get().getProfilePicFilePath();
                model.addAttribute("profileImage", "/profilePic/"+userService.getProfilePicFileName(userFilePath));
            }
            return "editRecord";
        }
        model.addAttribute("error", "User not found");
        model.addAttribute("loggedIn", false);
        return "forward:/error";
    }
}
