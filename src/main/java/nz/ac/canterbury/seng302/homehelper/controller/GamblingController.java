package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.SpinService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

@Controller
public class GamblingController {
    public static final String REDIRECT_LOGIN = "redirect:/login";
    public static final String UNABLE_TO_OBTAIN_USER_EMAIL = "Unable to obtain user email";
    public static final String ANONYMOUS_USER = "anonymousUser";
    private final SpinService spinService;
    private final UserService userService;
    private final Logger logger = LoggerFactory.getLogger(GamblingController.class);

    @Autowired
    public GamblingController(SpinService spinService, UserService userService) {
        this.spinService = spinService;
        this.userService = userService;
    }


    /**
     * Checks the permissions of the currently authenticated user to determine if they are logged in
     * and associated with a valid user profile.
     *
     * @return null if the user is authenticated and has a valid profile, otherwise a redirect string
     * to the login page if the user is not authenticated or their profile could not be found.
     */
    private String checkPermissions() {
        String userEmail;
        try {
            userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (NullPointerException e) {
            logger.error(UNABLE_TO_OBTAIN_USER_EMAIL);
            return REDIRECT_LOGIN;
        }
        if (userEmail.equals(ANONYMOUS_USER) || userEmail.isEmpty()) {
            return REDIRECT_LOGIN;
        }
        Optional<UserProfile> userProfileOptional = userService.getUserByEmail(userEmail);
        if (userProfileOptional.isEmpty()) {
            return REDIRECT_LOGIN;
        }
        return null;
    }

    /**
     * Returns the rabbit roulette page, checks to see if the user is logged in or not.
     *
     * @return the rabbit roulette page, if the user is not logged in, redirect to login
     */
    @GetMapping("/rabbitHole/rabbitRoulette")
    public String getMainPage(Model model) {
        logger.info("GET /rabbitHole/rabbitRoulette");
        String userEmail;
        try {
            userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (NullPointerException e) {
            logger.error(UNABLE_TO_OBTAIN_USER_EMAIL);
            return REDIRECT_LOGIN;
        }
        if (userEmail.equals(ANONYMOUS_USER) || userEmail.isEmpty()) {
            return REDIRECT_LOGIN;
        }
        Optional<UserProfile> userProfileOptional = userService.getUserByEmail(userEmail);
        if (userProfileOptional.isEmpty()) {
            return REDIRECT_LOGIN;
        }
        DecimalFormat decimalFormat = (DecimalFormat) NumberFormat.getNumberInstance(Locale.US);
        decimalFormat.setMinimumFractionDigits(2);
        decimalFormat.setMaximumFractionDigits(2);
        model.addAttribute("jackpotPoolAmount", decimalFormat.format(spinService.getCurrentJackpotAmount()));
        model.addAttribute("pointBalance", userProfileOptional.get().getPoints().setScale(2, RoundingMode.FLOOR));
        model.addAttribute("ticketBalance", userProfileOptional.get().getTicketBalance());
        return "rabbitRoulette";
    }

    /**
     * Returns the rabbit hole menu page, checks to see if the user is logged in or not.
     *
     * @param userId current logged in user id
     * @return the rabbit hole page, if the user is not logged in, redirect to login
     */
    @GetMapping("/rabbitHole/{id}")
    public String getMenuPage(Model model, @PathVariable("id") Long userId) {
        logger.info("GET /rabbitHole/{}", userId);
        String redirect = checkPermissions();
        if (redirect != null) {
            return redirect;
        }
        return "rabbitHole";
    }

    /**
     * Handles the GET request for the "/rabbitHole/luckyWarren" endpoint.
     * Verifies the authentication of the user and their profile existence before returning a view.
     *
     * @param model The model object used to pass attributes to the view.
     * @return A string representing the
     */
    @GetMapping("/rabbitHole/luckyWarren")
    public String getLuckyWarren(Model model) {
        logger.info("GET /rabbitHole/luckyWarren");
        String redirect = checkPermissions();
        if (redirect != null) {
            return redirect;
        }
        return "luckyWarren";
    }

    /**
     * Returns the dice den game page, checks to see if the user is logged in or not.
     *
     * @param userId current logged in user id
     * @return the dice den page, if the user is not logged in, redirect to log in
     */
    @GetMapping("/rabbitHole/{id}/diceDen")
    public String getDiceDenPage(@PathVariable("id") Long userId) {
        logger.info("GET /rabbitHole/diceDen");
        String redirect = checkPermissions();
        if (redirect != null) {
            return redirect;
        }
        UserProfile user = userProfileOptional.get();
        model.addAttribute("pointBalance", user.getPoints().setScale(2, RoundingMode.FLOOR));
        model.addAttribute("ticketBalance", user.getTicketBalance());
        return "luckyWarren";
    }
}
