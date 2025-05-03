package nz.ac.canterbury.seng302.homehelper.utility;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Optional;

/**
 * GlobalModelAttributes is a {@link ControllerAdvice} class responsible for injecting common
 * attributes into the model for all controllers in the application.
 * <p>
 * This ensures that these attributes are available on every view rendered in the application,
 * allowing consistent navigation bar rendering and user context awareness.
 * </p>
 *  The methods inside this class are executed automatically and do not need
 *  to be called explicitly.
 *  They are invoked for every controller method, making the attributes globally available to all views.
 */
@ControllerAdvice
public class GlobalModelAttributes {

    @Autowired
    private UserService userService;

    @Autowired
    private RenovationService renovationService;

    /**
     * Adds navigation-related attributes to the model if the user is authenticated.
     * <p>
     * Populates user ID, first name, profile image, and renovation records for display in the navbar.
     * If the user is not logged in, sets attribute loggedIn to false.
     *
     * @param model the model to which attributes are added
     */

    @ModelAttribute
    public void addNavBarAttributes(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            model.addAttribute("loggedIn", false);
            return;
        }
        String email = auth.getName();
        if (email == null || email.equalsIgnoreCase("anonymousUser")) {
            model.addAttribute("loggedIn", false);
            return;
        }

        Optional<UserProfile> optionalUser = userService.getUserByEmail(email);
        if (optionalUser.isEmpty()) {
            model.addAttribute("loggedIn", false);
            return;
        }

        UserProfile user = optionalUser.get();
        Long userId = user.getUid();

        model.addAttribute("loggedIn", true);
        model.addAttribute("userId", userId);
        model.addAttribute("navFirstName", user.getFirstName());
        model.addAttribute("navProfileImage", userService.getUserProfilePicPath(user));
        model.addAttribute("navRenovationRecords", renovationService.getAllRenovationRecords(userId.intValue()));
    }
}
