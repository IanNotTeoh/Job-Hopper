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

import java.util.List;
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
            addNavBarAttributes((long) userId, model, user.get());
            if (!sessionValidator.doesUserOwnThisRecord((long) userId, (long) recordId)) {
                model.addAttribute("errorMessage", "Renovation record does not exist");
                model.addAttribute("errorTitle", "Not Found 404");
                return "loggedInError";
            }
            Optional<RenovationRecord> recordToDisplay = this.renovationService.getOneRenovationRecord(recordId);
            if (recordToDisplay.isPresent() && user.isPresent()) {
                RenovationRecord record = recordToDisplay.get();
                addModelAttributes(model, record, userId);
                return "viewRecord";
            }
        }
        model.addAttribute("errorTitle", "Not Found 404");
        model.addAttribute("errorMessage", "To return to Main Page please click HomeHelper logo in the nav bar");
        return "loggedInError";
    }

    /**
     * Adds the required attributes to populate the nav bar
     *
     * @param userId       the current logged-in user id
     * @param model        the model of the page
     * @param loggedInUser the logged-in UserProfile
     */
    private void addNavBarAttributes(Long userId, Model model, UserProfile loggedInUser) {
        List<RenovationRecord> renovations = renovationService.getAllRenovationRecords(Math.toIntExact(userId));
        model.addAttribute("userId", userId);
        model.addAttribute("navRenovationRecords", renovations);
        model.addAttribute("loggedIn", true);
        model.addAttribute("navProfileImage", userService.getUserProfilePicPath(loggedInUser));
        model.addAttribute("navFirstName", loggedInUser.getFirstName());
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
    }
}