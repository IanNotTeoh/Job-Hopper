package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Optional;

/**
 * This is a basic Spring Boot controller template obtained from SENG302 project template
 * The {@link org.springframework.stereotype.Controller} annotation defines this class as a Spring MVC controller.
 * This controller defines endpoints with specific HTTP mappings.
 *
 */
@org.springframework.stereotype.Controller
public class Controller {
    Logger logger = LoggerFactory.getLogger(Controller.class);
    private final UserService userService;

    @Autowired
    public Controller(UserService userService) { this.userService = userService; }

    /**
     * Handles the GET request for the root URL (`/`).
     * Redirects `/` to `/index`.
     *
     * @return Redirects to `/index`.
     */
    @GetMapping("/")
    public String home(Model model) {
        logger.info("GET /");

        String userEmail;
        try {
            userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (NullPointerException e) {
            logger.error("Email invalid");
            model.addAttribute("loggedIn", false);
            return "redirect:./index";
        }
        logger.info("Email valid");
        Optional<UserProfile> user = this.userService.getUserByEmail(userEmail);
        if (user.isPresent()) {
            model.addAttribute("loggedIn", true);
            model.addAttribute("firstName", user.get().getFirstName());
        }
        return "redirect:./index";
    }

    /**
     * Handles the GET request for `/index`.
     * Returns the Thymeleaf template for the homepage.
     * This page displays the website name and options for login or registration.
     *
     * @return The Thymeleaf `index.html` template.
     */
    @GetMapping("/index")
    public String getTemplate(Model model) {
        logger.info("GET /index");

        String userEmail;
        try {
            userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (NullPointerException e) {
            logger.error("Email invalid");
            model.addAttribute("loggedIn", false);
            return "index";
        }
        logger.info("Email valid");
        Optional<UserProfile> user = this.userService.getUserByEmail(userEmail);
        if (user.isPresent()) {
            model.addAttribute("loggedIn", true);
            model.addAttribute("firstName", user.get().getFirstName());
        }
        return "index";
    }
}