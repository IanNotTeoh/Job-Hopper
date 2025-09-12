package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Theme;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.ArrayList;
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

    @Autowired
    public PointsShopController(UserService userService, SessionValidator sessionValidator) {
        this.userService = userService;
        this.sessionValidator = sessionValidator;
    }

    /**
     * Gets point shop page if user is logged in else redirects to login page
     * @param userId user who is accessing page id
     * @return the point shop page, if the user is not logged in, redirect to login
     */

    @GetMapping("/pointsShop/{id}")
    public String getPointsShop(@PathVariable("id") Long userId,
                                Model model) {
        Optional<UserProfile> user = this.userService.getUserById(userId);
        if (sessionValidator.isUserLoggedIn(userId) && user.isPresent()) {
            model.addAttribute("tickets", user.get().getTicketBalance());
            ArrayList<Theme> themes = new ArrayList<>();
            themes.add(new Theme("Theme1", 50, "/images/smart.jpg"));
            themes.add(new Theme("Theme2", 75, "/images/smart.jpg"));
            themes.add(new Theme("Theme3", 100, "/images/smart.jpg"));
            themes.add(new Theme("Theme4", 50, "/images/smart.jpg"));
            themes.add(new Theme("Theme5", 75, "/images/smart.jpg"));
            themes.add(new Theme("Theme6", 100, "/images/smart.jpg"));

            model.addAttribute("themes", themes);
            return "pointsShop";
        }
        return REDIRECT_LOGIN;
    }
}