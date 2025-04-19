package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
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
public class AllRenovationRecordController {
    private final RenovationService renovationService;
    Logger logger = LoggerFactory.getLogger(NewRenovationRecordController.class);
    private final UserService userService;
    private final SessionValidator sessionValidator;

    @Autowired
    public AllRenovationRecordController(RenovationService renovationService, UserService userService, SessionValidator sessionValidator) {
        this.renovationService = renovationService;
        this.userService = userService;
        this.sessionValidator = sessionValidator;
    }

    /**
     * redirects user to either login page or all renovations
     *
     * @return the html page to redirect user
     */
    @GetMapping("/redirect-all-renovations")
    public String redirectToAllRenovations() {
        String userEmail;
        try {
            userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (NullPointerException e) {
            logger.error("Unable to obtain user email");
            return "redirect:/login";
        }
        if (userEmail.equals("anonymousUser")) {
            return "redirect:/login";
        }
        Long id = userService.getUserByEmail(userEmail).get().getUid();
        Optional<UserProfile> user = userService.getUserById(id);
        if (user.isEmpty()) {
            return "redirect:/login";
        }
        return "redirect:renovation/all/" + id;
    }

    /**
     * Populate html all records page with the renovation records in a grid
     *
     * @return the html for displaying all renovation records in a grid
     */
    @GetMapping("/renovation/all/{id}")
    public String viewAllRecords(@PathVariable("id") Long userId, Model model) {
        List<RenovationRecord> renovations;
        Optional<UserProfile> user = this.userService.getUserById(userId);
        if (sessionValidator.isUserLoggedIn(userId) && user.isPresent()) {
            renovations = renovationService.getAllRenovationRecords(Math.toIntExact(userId));
            model.addAttribute("hasRenovations", !renovations.isEmpty());
            addNavBarAttributes(userId, model, userService.getUserById(userId).get());
            return "allRecords";
        }
        return "redirect:/login";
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
}