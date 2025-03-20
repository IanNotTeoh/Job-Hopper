package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.RenovationValidation;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.h2.server.web.JakartaWebServlet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Controller
public class AllRenovationRecordController {
    private final RenovationService renovationService;
    private final ServletRegistrationBean<JakartaWebServlet> h2Console;
    private RenovationValidation renovationValidation;
    Logger logger = LoggerFactory.getLogger(NewRenovationRecordController.class);
    private final UserService userService;
    private final SessionValidator sessionValidator;

    @Autowired
    public AllRenovationRecordController(RenovationService renovationService, UserService userService, SessionValidator sessionValidator, RenovationValidation renovationValidation, ServletRegistrationBean<JakartaWebServlet> h2Console) {
        this.renovationService = renovationService;
        this.renovationValidation = renovationValidation;
        this.userService = userService;
        this.sessionValidator = sessionValidator;
        this.h2Console = h2Console;
    }

    /**
     * redirects user to either login page or all renovations
     * @return the html page to redirect user
     */
    @GetMapping("/redirectToAllRenovations")
    public String redirectToAllRenovations() {
        String userEmail;
        try {
            userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (NullPointerException e) {
            logger.error("Unable to obtain user email");
            return "redirect:/login";
        }
        if (userEmail.equals("anonymousUser")) {
            return "redirect:/login";
        }
        Long id = userService.getUserByEmail(userEmail).get().getUid();
        Optional<UserProfile> user = userService.getUserById(id);
        if (user.isEmpty()) {
            return "redirect:/login";
        }
        return "redirect:renovation/all/" + id;
    }

    /**
     * Populate html all records page with the renovation records in a grid
     * @return the html for displaying all renovation records in a grid
     */
    @GetMapping("/renovation/all/{id}")
    public String viewAllRecords(@PathVariable("id") Long userId, Model model) {
        List<RenovationRecord> renovations = new ArrayList<>();
        if (sessionValidator.isUserLoggedIn(userId)) {
            renovations = renovationService.getAllRenovationRecords(Math.toIntExact(userId));
            model.addAttribute("renovationRecords", renovations);
            model.addAttribute("hasRenovations", !renovations.isEmpty());
            model.addAttribute("userId", userId);
            return "allRecords";
        }
        return "redirect:/login";
    }
}