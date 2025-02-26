package nz.ac.canterbury.seng302.homehelper.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * This is a basic Spring Boot controller.
 * The {@link org.springframework.stereotype.Controller} annotation defines this class as a Spring MVC controller.
 * This controller defines endpoints with specific HTTP mappings.
 */
@org.springframework.stereotype.Controller
public class Controller {
    Logger logger = LoggerFactory.getLogger(Controller.class); //Logs messages for debugging.

    /**
     * Handles the GET request for the root URL (`/`).
     * Redirects `/` to `/index`.
     *
     * @return Redirects to `/index`.
     */
    @GetMapping("/")
    public String home() {
        logger.info("GET /"); // Logs when the endpoint is accessed ,helps
        // track when this endpoint is accessed

        return "redirect:./index"; // Instead of serving a page, it redirects
        // users to /index
    }

    /**
     * Handles the GET request for `/index`.
     * Returns the Thymeleaf template for the homepage.
     * This page displays the website name and options for login or registration.
     *
     * @return The Thymeleaf `index.html` template.
     */
    @GetMapping("/index")
    public String getTemplate() {
        logger.info("GET /index");//Logs when the /index endpoint is accessed.
        return "index";
    }

}
