package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The controller for the user profile. Handles verifying the current user and displaying the user info
 */
@Controller
public class UserProfileController {
    Logger logger = LoggerFactory.getLogger(UserProfileController.class);

    private final RenovationService renovationService;

    private final UserService userService;

    private final SessionValidator sessionValidator;

    @Autowired
    public UserProfileController(RenovationService renovationService, UserService userService, SessionValidator sessionValidator) {
        this.userService = userService;
        this.sessionValidator = sessionValidator;
        this.renovationService = renovationService;
    }

    /**
     * Checks the current user via the {@link SecurityContextHolder} to obtain the user id.
     * It then redirects to the profile page of that obtained uid.
     *<br><br>
     * If any errors occur, the user is redirected back to the login page instead
     * @return redirect to login on error, else redirect to profile
     */
    @GetMapping("/redirectToUserProfile")
    public String redirectToUserProfile() {
        String userEmail;
        try {
            userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (NullPointerException e) {
            logger.error("Unable to obtain user email");
            return "redirect:/login";
        }
        logger.info(userEmail);
        if (userEmail.equals("anonymousUser") || userEmail.isEmpty()) {
            return "redirect:/login";
        }
        Long id = userService.getUserByEmail(userEmail).get().getUid();
        Optional<UserProfile> user =userService.getUserById(id);
        if (user.isEmpty()) {
            return "redirect:/login";
        }
        return "redirect:profile/" + id;
    }

    /**
     * Displays the profile of the provided user id. Checks if the given id is the same user as the
     * current logged in User tracked by {@link SecurityContextHolder}
     * <br><br>
     * If the user ids do not match, redirect to the error page
     * @param userId the user id to display
     * @param model representation of relevant user values set to parameters
     * @return userProfile on success else forward:/error
     */
    @GetMapping("/profile/{id}")
    public String displayProfile(@PathVariable("id") Long userId, Model model) {
        if (sessionValidator.isUserLoggedIn(userId)) {
            Optional<UserProfile> userToDisplay = this.userService.getUserById(userId);
            List<RenovationRecord> renovations = new ArrayList<>();
            if (userToDisplay.isPresent()) {
                UserProfile user = userToDisplay.get();
                model.addAttribute("firstName", user.getFirstName());
                model.addAttribute("lastName", user.getLastName());
                model.addAttribute("email", user.getEmail());
                model.addAttribute("timeStamp", user.getCreatedTimestamp());
                model.addAttribute("userId", userId);
                renovations = renovationService.getAllRenovationRecords(Math.toIntExact(userId));
                model.addAttribute("renovationRecords", renovations);
                model.addAttribute("loggedIn", true);
                logger.info(user.getProfilePicFilePath());
                if (user.getProfilePicFilePath() != null) {
                    String userFilePath = user.getProfilePicFilePath();
                    model.addAttribute("profileImage", "/profilePic/"+userService.getProfilePicFileName(userFilePath));
                } else {
                    model.addAttribute("profileImage", "/css/images/default_profile.png/");
                }
                return "userProfile";
            }
        }
        return "redirect:/login";
    }
}
