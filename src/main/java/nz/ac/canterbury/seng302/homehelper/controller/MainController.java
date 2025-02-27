package nz.ac.canterbury.seng302.homehelper.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainController {
    Logger logger = LoggerFactory.getLogger(MainController.class);

    public MainController() {}

    @GetMapping("/main")
    public String getMainPage(Model model) {
        logger.info("GET /notes");

        return "main";
    }

}
