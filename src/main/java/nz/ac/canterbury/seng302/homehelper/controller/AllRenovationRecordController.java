package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.RenovationValidation;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AllRenovationRecordController {
    private final RenovationService renovationService;
    private RenovationValidation renovationValidation;
    Logger logger = LoggerFactory.getLogger(NewRenovationRecordController.class);
    private final UserService userService;
    private final SessionValidator sessionValidator;

    @Autowired
    public AllRenovationRecordController(RenovationService renovationService, UserService userService, SessionValidator sessionValidator, RenovationValidation renovationValidation) {
        this.renovationService = renovationService;
        this.renovationValidation = renovationValidation;
        this.userService = userService;
        this.sessionValidator = sessionValidator;
    }

    /**
     * Populate html all records page with the renovation records in a grid
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return the html for displaying all renovation records in a grid
     */
    @GetMapping("/all")
    public String viewAllRecords(@RequestParam(value = "userId", required = false) Integer userId, Model model) {
        model.addAttribute("renovationRecords", renovationService.getAllRenovationRecords(userId));
        model.addAttribute("userId", userId);
        return "allRecords";
    }
}
