package nz.ac.canterbury.seng302.homehelper.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;


/**
 * This is the controller class for the forgotPassword form.
 */
@Controller
public class ForgotPasswordController {
    Logger logger = LoggerFactory.getLogger(ForgotPasswordController.class);

    @GetMapping("/forgotPassword")
    public String getPage() {

        logger.info("GET /forgotPassword");

        return "forgotPassword.html";
    }
}