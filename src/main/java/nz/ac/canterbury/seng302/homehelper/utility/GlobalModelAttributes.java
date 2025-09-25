package nz.ac.canterbury.seng302.homehelper.utility;

import nz.ac.canterbury.seng302.homehelper.entity.Theme;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.NotificationService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.math.RoundingMode;
import java.util.Optional;

import static nz.ac.canterbury.seng302.homehelper.utility.ThemeFileNames.DEFAULT_THEME_FILE;

/**
 * GlobalModelAttributes is a {@link ControllerAdvice} class responsible for injecting common
 * attributes into the model for all controllers in the application.
 * <p>
 * This ensures that these attributes are available on every view rendered in the application,
 * allowing consistent navigation bar rendering and user context awareness.
 * </p>
 * The methods inside this class are executed automatically and do not need
 * to be called explicitly.
 * They are invoked for every controller method, making the attributes globally available to all views.
 */
@ControllerAdvice
public class GlobalModelAttributes {
    private final UserService userService;
    private final RenovationService renovationService;
    private final NotificationService notificationService;
    /**
     * Injected context path from application properties.
     * Defaults to an empty string if not set.
     * Will be set as test for staging and prod for production
     */
    @Value("${server.servlet.contextPath:}")
    private String contextPath;

    @Autowired
    public GlobalModelAttributes(UserService userService,
                                 RenovationService renovationService, NotificationService notificationService) {
        this.userService = userService;
        this.renovationService = renovationService;
        this.notificationService = notificationService;
    }

    /**
     * Adds the model attribute for the app context path to all thymeleaf views
     *
     * @return test for staging and prod for production and empty string for localhost
     */
    @ModelAttribute("appContextPath")
    public String getContextPath() {
        if (contextPath != null) {
            return contextPath;
        }
        return "";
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
                int count = notificationService.getUnreadNotificationCountByUserId(userId);
                model.addAttribute("userId", userId);
                model.addAttribute("navProfileImage", userService.getUserProfilePicPath(user));
                model.addAttribute("navRenovationRecords", renovationService.getAllRenovationRecords(userId.intValue()));
                model.addAttribute("points", user.getPoints().setScale(0, RoundingMode.FLOOR));
                model.addAttribute("navBarUsername", user.getFirstName());
                model.addAttribute("notificationCount", count);
                loggedIn = true;
            }
        }

        model.addAttribute("loggedIn", loggedIn);
    }

    /**
     * Global spring population of the  user's active theme
     *
     * @param auth authentication of the current user
     * @return the active theme
     */
    @ModelAttribute("activeTheme")
    public String addActiveTheme(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || auth.getName() == null || auth.getName().equalsIgnoreCase("anonymousUser"))
            return DEFAULT_THEME_FILE;
        Optional<UserProfile> optionalUser = userService.getUserByEmail(auth.getName());
        if (optionalUser.isPresent()) {
            Theme activeTheme = optionalUser.get().getActiveTheme();
            if (activeTheme != null) {
                return activeTheme.getStylePath();
            }
        }
        return DEFAULT_THEME_FILE;
    }
}
