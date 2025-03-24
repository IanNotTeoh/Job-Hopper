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

import java.util.ArrayList;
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
     *<br><br>
     * If any errors occur, no attributes are passed, and the page is routed to accordingly.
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
        logger.info("Email valid");
        Optional<UserProfile> user = this.userService.getUserByEmail(userEmail);
        List<RenovationRecord> renovations = new ArrayList<>();
        if (user.isPresent()) {
            model.addAttribute("userId", user.get().getUid());
            renovations = renovationService.getAllRenovationRecords(Math.toIntExact(user.get().getUid()));
            model.addAttribute("renovationRecords", renovations);
            model.addAttribute("loggedIn", true);
            model.addAttribute("firstName", user.get().getFirstName());
            logger.info(user.get().getProfilePicFilePath());
            if (user.get().getProfilePicFilePath() != null) {
                String userFilePath = user.get().getProfilePicFilePath();
                model.addAttribute("profileImage", "/profilePic/"+userService.getProfilePicFileName(userFilePath));
            } else {
                model.addAttribute("profileImage", "/css/images/default_profile.png/");
            }
        }
        return "main.html";
    }

}