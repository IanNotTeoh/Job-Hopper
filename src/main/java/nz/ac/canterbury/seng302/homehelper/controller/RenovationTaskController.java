package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.RenovationValidator;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Optional;

import static nz.ac.canterbury.seng302.homehelper.utility.AddAttributes.addNavBarAttributes;

@Controller
public class RenovationTaskController {

    private final SessionValidator sessionValidator;
    private final RenovationService renovationService;
    private final RenovationValidator renovationValidator;
    private final UserService userService;

    @Autowired
    RenovationTaskController(SessionValidator sessionValidator,
                             RenovationService renovationService,
                             RenovationValidator renovationValidator,
                             UserService userService) {
        this.sessionValidator = sessionValidator;
        this.renovationService = renovationService;
        this.renovationValidator = renovationValidator;
        this.userService = userService;
    }

    /**
     * Displays and populates data for the add new task renovation page
     *
     * @param recordId the id of the renovation record
     * @param userId   the id of the logged-in user
     * @param model    (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the next html page to load
     */
    @GetMapping("/renovation/{id}/task/edit/{recordId}")
    public String displayEditRecord(@PathVariable int recordId,
                                    @PathVariable("id") Long userId,
                                    Model model) {
        if (!sessionValidator.isUserLoggedIn(userId)) {
            return "redirect:/login";
        }
        if (!sessionValidator.doesUserOwnThisRecord(userId, (long) recordId)) {
            return "redirect:/redirect-all-renovations";
        }
        Optional<RenovationRecord> displayRecord = renovationService.getOneRenovationRecord(recordId);
        int userIdAsInt = userId.intValue();
        if (displayRecord.isPresent()) {
            RenovationRecord record = displayRecord.get();
            addRecordModelAttributes(model, record, userIdAsInt);
            UserProfile userProfile = userService.getUserById(userId).get();
            addNavBarAttributes(userId, model, userProfile.getFirstName(), renovationService.getAllRenovationRecords(userIdAsInt), userService.getUserProfilePicPath(userProfile));
            return "editRenovation.html";
        }
        model.addAttribute("loggedIn", false);
        return "redirect:/redirect-all-renovations";
    }

    /**
     * Adds renovation attributes to the given html model
     *
     * @param model            (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @param renovationRecord to display on the html page
     * @param userId           the id if the signed-in user
     */
    private void addRecordModelAttributes(Model model, RenovationRecord renovationRecord, Integer userId) {
        model.addAttribute("name", renovationRecord.getName());
        model.addAttribute("description", renovationRecord.getDescription());
        model.addAttribute("rooms", renovationRecord.getRooms());
        model.addAttribute("userId", userId);
        model.addAttribute("recordId", renovationRecord.getRenovationId());
    }
}
