package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Optional;

/**
 * Controller for the main page of the application - currently underdeveloped, but this will change in time.
 * For the moment, this page has been extended in a similar fashion to other, more complex, controllers
 * for the sake of making it able to pass model attributes to the navigation bar.
 * This behaviour may be altered in time.
 * Original controller by Caitlin Tam, extended by Dylan Spackman.
 */
@Controller
public class MainController {
    Logger logger = LoggerFactory.getLogger(MainController.class);

    private final RenovationService renovationService;

    private final UserService userService;

    @Autowired
    public MainController(RenovationService renovationService, UserService userService) {
        this.userService = userService;
        this.renovationService = renovationService;
    }

    /**
     * Checks the current user using the {@link SecurityContextHolder} to see if they exist, and if so,
     * retrieves their name and id with which to populate the navbar. Then, redirects back to the main page.
     * <br><br>
     * If any errors occur, no attributes are passed, and the page is routed to accordingly.
     *
     * @return Pathing back to fragment occurrence
     */
    @GetMapping("/main")
    public String getMainPage(Model model) {
        logger.info("GET /main");
        String userEmail;
        try {
            userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (NullPointerException e) {
            logger.error("Email invalid");
            model.addAttribute("loggedIn", false);
            return "redirect:/login";
        }
        Optional<UserProfile> user = this.userService.getUserByEmail(userEmail);
        if (user.isPresent()) {
            Long userId = user.get().getUid();
            addNavBarAttributes(userId, model, userService.getUserById(userId).get());
        }
        return "main.html";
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