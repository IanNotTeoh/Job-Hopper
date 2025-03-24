package nz.ac.canterbury.seng302.homehelper.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;


/**
 * This is the controller class for the resetPassword form.
 */
@Controller
public class ResetPasswordController {
    Logger logger = LoggerFactory.getLogger(ResetPasswordController.class);

    @GetMapping("/resetPassword")
    public String getPage() {

        logger.info("GET /resetPassword");

        return "resetPassword.html";
    }
}