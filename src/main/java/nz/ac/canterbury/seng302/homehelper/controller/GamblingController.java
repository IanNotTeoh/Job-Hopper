package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.SpinService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

@Controller
public class GamblingController {
    private final SessionValidator sessionValidator;
    private final SpinService spinService;
    private final UserService userService;
    private final Logger logger = LoggerFactory.getLogger(GamblingController.class);


    @Autowired
    public GamblingController(SessionValidator sessionValidator, SpinService spinService, UserService userService) {
        this.sessionValidator = sessionValidator;
        this.spinService = spinService;
        this.userService = userService;
    }

    /**
     * Returns the rabbit roulette page, checks to see if the user is logged in or not.
     *
     * @param userId current logged in user id
     * @return the rabbit roulette page, if the user is not logged in, redirect to login
     */
    @GetMapping("/rabbitHole/{id}/rabbitRoulette")
    public String getMainPage(Model model,
                              @PathVariable("id") Long userId) {
        if (!sessionValidator.isUserLoggedIn(userId)) {
            return "redirect:/login";
        }
        DecimalFormat decimalFormat = (DecimalFormat) NumberFormat.getNumberInstance(Locale.US);
        decimalFormat.setMinimumFractionDigits(2);
        decimalFormat.setMaximumFractionDigits(2);
        model.addAttribute("jackpotPoolAmount", decimalFormat.format(spinService.getCurrentJackpotAmount()));
        UserProfile user = userService.getUserById(userId).get();
        model.addAttribute("pointBalance", user.getPoints().setScale(2, RoundingMode.FLOOR));
        model.addAttribute("ticketBalance", user.getTicketBalance());
        return "rabbitRoulette";
    }

    /**
     * Returns the rabbit hole menu page, checks to see if the user is logged in or not.
     *
     * @param userId current logged in user id
     * @return the rabbit hole page, if the user is not logged in, redirect to login
     */
    @GetMapping("/rabbitHole/{id}")
    public String getMenuPage(Model model,
                              @PathVariable("id") Long userId) {
        if (!sessionValidator.isUserLoggedIn(userId)) {
            return "redirect:/login";
        }
        return "rabbitHole";
    }

    @GetMapping("/rabbitHole/{id}/luckyWarren")
    public String getLuckyWarren(Model model,@PathVariable("id") Long userId) {
        return "luckyWarren";
    }

    @GetMapping("/rabbitHole/{id}/diceDen")
    public String getDiceDenPage(@PathVariable("id") Long userId) {
        if (!sessionValidator.isUserLoggedIn(userId)) {
            return "redirect:/login";
        }
        logger.info("GET /diceDen for user id: {}", userId);
        return "diceDen";
    }
}
