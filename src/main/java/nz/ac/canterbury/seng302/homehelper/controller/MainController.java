package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * This is a basic spring boot controller, note the @link{Controller} annotation which defines this.
 * This controller defines endpoints as functions with specific HTTP mappings
 */
@Controller
public class MainController {
    Logger logger = LoggerFactory.getLogger(MainController.class);
    private final RenovationService renovationService;

    @Autowired
    public MainController(RenovationService renovationService) {
        this.renovationService = renovationService;
    }

    /**
     * Redirects GET default url '/' to '/home'
     * @return redirect to /home
     */
    @GetMapping("/")
    public String home() {
        logger.info("GET /");
        return "redirect:/home";
    }

    /**
     * Gets the thymeleaf page representing the /home page (the main window of the application)
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return thymeleaf mainWindow
     */
    @GetMapping("/home")
    public String mainWindow(Model model) {
        logger.info("GET /home");
        model.addAttribute("renovationRecords", renovationService.getRenovationRecords(null));
        return "mainWindow";
    }
}