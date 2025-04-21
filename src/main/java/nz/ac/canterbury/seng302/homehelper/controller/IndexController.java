package nz.ac.canterbury.seng302.homehelper.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * This is a basic Spring Boot controller template obtained from SENG302 project template
 * The {@link org.springframework.stereotype.Controller} annotation defines this class as a Spring MVC controller.
 * This controller defines endpoints with specific HTTP mappings.
 */
@org.springframework.stereotype.Controller
public class IndexController {
    Logger logger = LoggerFactory.getLogger(IndexController.class);

    public IndexController() {
    }

    /**
     * Handles the GET request for the root URL (`/`).
     * Redirects `/` to `/index`.
     *
     * @return Redirects to `/index`.
     */
    @GetMapping("/")
    public String home() {
        logger.info("GET /");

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
    public String getTemplate() {
        logger.info("GET /index");
        return "index";
    }

    /**
     * Handles the GET request for `/not-found`.
     * Returns the Thymeleaf template for the not found page.
     * This page displays 404 page
     *
     * @return The Thymeleaf `notFound.html` template.
     */
    @GetMapping("/not-found")
    public String getNotFound() {
        logger.info("GET /not-found");
        return "notFound.html";
    }
}