package nz.ac.canterbury.seng302.homehelper.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;


/**
 * This is the controller class for the resetPassword form.
 */
@Controller
public class ResetPasswordController {
    Logger logger = LoggerFactory.getLogger(ResetPasswordController.class);

    /**
     * Gets the page url with resetCode
     * @param resetCode the token that will be concatenated to the end of the url to make it distinct and secure
     * @return resetPassword page where they can enter a new password
     */
    @GetMapping("/resetPassword/{resetCode}")
    public String getPage(@PathVariable("resetCode") UUID resetCode) {
        return "resetPassword.html";
    }
}