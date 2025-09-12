package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Theme;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.ThemeService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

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
public class PointsShopController {
    public static final String REDIRECT_LOGIN = "redirect:/login";
    private final UserService userService;
    private final SessionValidator sessionValidator;
    private final ThemeService themeService;
    Logger logger = LoggerFactory.getLogger(PointsShopController.class);

    @Autowired
    public PointsShopController(UserService userService, SessionValidator sessionValidator, ThemeService themeService) {
        this.userService = userService;
        this.sessionValidator = sessionValidator;
        this.themeService = themeService;
    }

    /**
     * Gets point shop page if user is logged in else redirects to login page
     *
     * @param userId user who is accessing page id
     * @return the point shop page, if the user is not logged in, redirect to login
     */
    @GetMapping("/pointsShop/{id}")
    public String getPointsShop(@PathVariable("id") Long userId,
                                Model model) {
        Optional<UserProfile> user = this.userService.getUserById(userId);
        if (sessionValidator.isUserLoggedIn(userId) && user.isPresent()) {
            model.addAttribute("tickets", user.get().getTicketBalance());
            List<Theme> themes = themeService.getAllThemes();

            model.addAttribute("themes", themes);
            return "pointsShop";
        }
        return REDIRECT_LOGIN;
    }

    /**
     * Handles the purchase of a theme by a user. If the user is not logged in, they are redirected to the login page.
     * If both the specified theme and user exist, the theme is added to the user's list of purchased themes.
     *
     * @param themeId the ID of the theme to be purchased
     * @param userId  the ID of the user attempting to purchase the theme
     * @return the string representing the points shop page if the user is logged in, otherwise redirects to the login page
     */
    @PostMapping("/buyTheme/{themeId}/{userId}")
    public String buyTheme(
            @PathVariable("themeId") Long themeId,
            @PathVariable("userId") Long userId) {
        if (!sessionValidator.isUserLoggedIn(userId)) {
            return REDIRECT_LOGIN;
        }

        Theme theme = themeService.getThemeById(themeId).orElse(null);
        UserProfile currentUser = userService.getUserById(userId).orElse(null);
        if (theme != null && currentUser != null) {
            currentUser.getThemes().add(theme);
            userService.updateUser(currentUser);
        }

        return "redirect:/pointsShop/" + userId;
    }
}