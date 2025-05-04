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
    private final UserService userService;
    private final RenovationService renovationService;

    @Autowired
    public GlobalModelAttributes(UserService userService, RenovationService renovationService) {
       this. userService = userService;
       this.renovationService = renovationService;
    }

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
        boolean loggedIn = false;

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()
                && auth.getName() != null
                && !auth.getName().equalsIgnoreCase("anonymousUser")) {

            Optional<UserProfile> optionalUser = userService.getUserByEmail(auth.getName());
            if (optionalUser.isPresent()) {
                UserProfile user = optionalUser.get();
                Long userId = user.getUid();

                model.addAttribute("userId", userId);
                model.addAttribute("navFirstName", user.getFirstName());
                model.addAttribute("navProfileImage", userService.getUserProfilePicPath(user));
                model.addAttribute("navRenovationRecords", renovationService.getAllRenovationRecords(userId.intValue()));

                loggedIn = true;
            }
        }

        model.addAttribute("loggedIn", loggedIn);
    }
}
