package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

/**
 * This is the controller class for the resetPassword form.
 */
@Controller
public class ResetPasswordController {
    Logger logger = LoggerFactory.getLogger(ResetPasswordController.class);
    private final UserValidator userValidator;

    @Autowired
    public ResetPasswordController(UserValidator userValidator) {
        this.userValidator = userValidator;
    }

    /**
     * Gets page contents
     * @return the resetPassword page
     */
    @GetMapping("/resetPassword")
    public String getPage(Model model) {
        logger.info("GET /resetPassword");
        model.addAttribute("resetSuccess", false);  // hide password reset success message
        return "resetPassword.html";
    }

    /**
     * Update the users password to a new one
     * @param newPassword the new password the user entered
     * @param newPasswordRetype the retyped new password the user typed
     * @return forgotPassword page
     */
    @PostMapping("/resetPassword")
    public String resetPassword(@RequestParam String newPassword,
                                @RequestParam String newPasswordRetype,
                                Model model) {
        logger.info("POST /resetPassword");
        try {
            // Validate users new password
            List<String> errors = new ArrayList<>();
            userValidator.validatePassword(newPassword, errors);
            userValidator.confirmationPassword(newPassword, newPasswordRetype, errors); // check new re-entered password match
            if (!errors.isEmpty()) {
                logger.info("Password reset errors: {}", errors);
                throw new IllegalArgumentException(String.join("<br>", errors));
            }
            logger.info("Password changed successfully");
            model.addAttribute("resetSuccess", true);  // show message and remove submit button
            // todo: Save and update the users new password
        } catch (IllegalArgumentException e) {
            model.addAttribute("resetSuccess", false);
            model.addAttribute("errorMessage", e.getMessage());
        }
        return "resetPassword.html";
    }
}