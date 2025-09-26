package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Theme;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.DailyTicketService;
import nz.ac.canterbury.seng302.homehelper.service.ThemeService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.PurchaseValidator;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

import static nz.ac.canterbury.seng302.homehelper.utility.AddAttributes.addErrorFields;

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
    public static final int TICKET_COST = 500;
    private final UserService userService;
    private final SessionValidator sessionValidator;
    private final PurchaseValidator purchaseValidator;
    private final ThemeService themeService;
    private final DailyTicketService dailyTicketService;
    Logger logger = LoggerFactory.getLogger(PointsShopController.class);

    @Autowired
    public PointsShopController(UserService userService, SessionValidator sessionValidator,
                                PurchaseValidator purchaseValidator, ThemeService themeService,
                                DailyTicketService dailyTicketService) {
        this.userService = userService;
        this.sessionValidator = sessionValidator;
        this.themeService = themeService;
        this.purchaseValidator = purchaseValidator;
        this.dailyTicketService = dailyTicketService;
    }

    /**
     * Converts a list of Theme objects to a list of their corresponding IDs.
     *
     * @param themes the list of Theme objects to be converted
     * @return a list of IDs extracted from the provided Theme objects
     */
    private List<Long> convertToThemeIds(List<Theme> themes) {
        List<Long> ids = new ArrayList<>();
        for (Theme theme : themes) {
            if (theme != null) {
                ids.add(theme.getId());
            }
        }
        return ids;
    }

    /**
     * Gets point shop page if the user is logged in else redirects to the login page
     *
     * @param userId user who is accessing page id
     * @return the point shop page, if the user is not logged in, then redirect to the login page
     */
    @GetMapping("/shop/{id}")
    public String getPointsShop(@PathVariable("id") Long userId,
                                @RequestParam(required = false) Boolean openTicketTab,
                                Model model) {
        Optional<UserProfile> user = this.userService.getUserById(userId);
        if (sessionValidator.isUserLoggedIn(userId) && user.isPresent()) {
            List<Theme> allThemes = themeService.getAllThemes();
            List<Theme> themesExcludingDefault = allThemes.stream()
                    .filter(theme -> !theme.getName().equalsIgnoreCase("Default"))
                    .toList();
            model.addAttribute("themes", themesExcludingDefault);
            model.addAttribute("tickets", user.get().getTicketBalance());
            model.addAttribute("ownedThemes", user.get().getThemes() != null ?
                    convertToThemeIds(user.get().getThemes()) : new ArrayList<>());
            model.addAttribute("points", user.get().getPoints().setScale(0, RoundingMode.FLOOR));
            if (openTicketTab != null) {
                model.addAttribute("openTicketTab", openTicketTab);
            }
            logger.info("GET /shop/{}", userId);
            return "shop";
        }
        return REDIRECT_LOGIN;
    }

    /**
     * Handles the purchase of a theme by a user. Validates the user's session, checks if the theme and user exist,
     * validates the purchase against the user's available points, and updates their profile upon successful purchase.
     * If any errors occur during the process, they are added to the redirect attributes for the client to handle.
     *
     * @param themeId            the ID of the theme to be purchased
     * @param userId             the ID of the user attempting to buy the theme
     * @param redirectAttributes used to store error messages or any feedback messages for redirection
     * @return a redirect URL to the points shop page of the user
     */
    @PostMapping("/buy/theme/{themeId}/{userId}")
    public String buyTheme(
            @PathVariable("themeId") Long themeId,
            @PathVariable("userId") Long userId,
            RedirectAttributes redirectAttributes) {
        Map<String, String> errors = new HashMap<>();
        if (!sessionValidator.isUserLoggedIn(userId)) {
            return REDIRECT_LOGIN;
        }

        Theme theme = themeService.getThemeById(themeId).orElse(null);
        UserProfile currentUser = userService.getUserById(userId).orElse(null);
        if (theme != null && currentUser != null) {
            errors = purchaseValidator.validateFunds(theme.getCost(), currentUser.getPoints(), errors);
            errors = purchaseValidator.validateNoDuplicateTheme(currentUser, theme, errors);
            if (errors.isEmpty()) {
                currentUser.getThemes().add(theme);
                currentUser.setPoints(currentUser.getPoints().subtract(BigDecimal.valueOf(theme.getCost())));
                userService.updateUser(currentUser);
            } else {
                addErrorFields(redirectAttributes, errors);
                redirectAttributes.addFlashAttribute("failedThemeId", themeId);
            }
        } else {
            redirectAttributes.addFlashAttribute("unexpectedError", "Unexpected error occurred while purchasing.");
        }
        return "redirect:/shop/" + userId;
    }

    /**
     * Handles the purchase of a ticket by a user. Validates the user's session, checks if the user exists,
     * validates the purchase against the user's available points, and updates their ticket amount upon successful purchase.
     * If any errors occur during the process, they are added to the redirect attributes for the client to handle.
     *
     * @param userId             the ID of the user attempting to buy the ticket
     * @param redirectAttributes used to store error messages or any feedback messages for redirection
     * @return a redirect URL to the points shop page of the user
     */
    @PostMapping("/buy/ticket/{userId}")
    public String buyTicket(
            @PathVariable("userId") Long userId,
            RedirectAttributes redirectAttributes) {

        Map<String, String> errors = new HashMap<>();
        if (!sessionValidator.isUserLoggedIn(userId)) {
            return REDIRECT_LOGIN;
        }

        UserProfile currentUser = userService.getUserById(userId).orElse(null);
        if (currentUser != null) {
            errors = purchaseValidator.validateFunds(TICKET_COST, currentUser.getPoints(), errors);
            if (errors.isEmpty()) {
                currentUser.setPoints(currentUser.getPoints().subtract(BigDecimal.valueOf(TICKET_COST)));
                dailyTicketService.grantOneTicketToUser(userId);
                userService.updateUser(currentUser);
            } else {
                addErrorFields(redirectAttributes, errors);
                redirectAttributes.addFlashAttribute("failedTicket", true);
            }
        } else {
            redirectAttributes.addFlashAttribute("unexpectedError", "Unexpected error occurred while purchasing.");
        }
        redirectAttributes.addFlashAttribute("openTicketTab", true);
        return "redirect:/shop/" + userId;
    }
}