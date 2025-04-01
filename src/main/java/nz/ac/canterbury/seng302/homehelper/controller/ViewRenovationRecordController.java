package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Optional;

@Controller
public class ViewRenovationRecordController {

    private final SessionValidator sessionValidator;

    private final RenovationService renovationService;

    private final UserService userService;
    Logger logger = LoggerFactory.getLogger(ViewRenovationRecordController.class);

    @Autowired
    public ViewRenovationRecordController(SessionValidator sessionValidator, RenovationService renovationService, UserService userService) {
        this.sessionValidator = sessionValidator;
        this.renovationService = renovationService;
        this.userService = userService;
    }

    @GetMapping("/renovation/{id}/view/{recordId}")
    public String viewRecord(@PathVariable("id") int userId,
                             @PathVariable("recordId") int recordId,
                             Model model) {
        if (sessionValidator.isUserLoggedIn((long) userId)) {
            Optional<UserProfile> user = this.userService.getUserById((long) userId);
            addNavBarAttributes(userId, recordId, model, user);
            if (!sessionValidator.doesUserOwnThisRecord((long) userId, (long) recordId)) {
                model.addAttribute("errorMessage", "Renovation record does not exist");
                model.addAttribute("errorTitle", "Not Found 404");
                return "loggedInError";
            }
            Optional<RenovationRecord> recordToDisplay = this.renovationService.getOneRenovationRecord(recordId);
            if (recordToDisplay.isPresent() && user.isPresent()) {
                RenovationRecord record = recordToDisplay.get();
                model.addAttribute("name", record.getName());
                model.addAttribute("description", record.getDescription());
                model.addAttribute("rooms", record.getRooms());

                return "viewRecord";
            }
        }
        model.addAttribute("errorTitle", "Not Found 404");
        model.addAttribute("errorMessage", "To return to Main Page please click HomeHelper logo in the nav bar");
        return "loggedInError";
    }

    private void addNavBarAttributes(int userId, int recordId, Model model, Optional<UserProfile> user) {
        model.addAttribute("userId", userId);
        model.addAttribute("recordId", recordId);
        model.addAttribute("firstName", user.get().getFirstName());
        model.addAttribute("loggedIn", true);
        model.addAttribute("profileImage", userService.getUserProfilePicPath(user.get()));
        model.addAttribute("renovationRecords", renovationService.getAllRenovationRecords(Math.toIntExact(userId)));
    }
}
