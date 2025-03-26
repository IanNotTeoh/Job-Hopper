package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * This is the controller class for the resetPassword form.
 */
@Controller
public class ResetPasswordController {
    private final UserValidator userValidator;
    Logger logger = LoggerFactory.getLogger(ResetPasswordController.class);

    @Autowired
    private UserService userService;

    @Autowired
    public ResetPasswordController(UserValidator userValidator) {
        this.userValidator = userValidator;
    }

    /**
     * Gets the page url with resetCode
     *
     * @param resetCode the token that will be concatenated to the end of the url to make it distinct and secure
     * @return resetPassword page where they can enter a new password
     */
    @GetMapping("/resetPassword/{resetCode}")
    public String getPage(@PathVariable("resetCode") UUID resetCode, Model model) {
        if (userService.getUserByResetCode(resetCode).isPresent()) {
            model.addAttribute("resetSuccess", false);  // hide password reset success message
            return "resetPassword.html";
        }
        return "error.html";
    }

    /**
     * Update the users password to a new one
     *
     * @param newPassword       the new password the user entered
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
            // todo: Save and update the users new password
            // todo: Replace success message with a redirection to the user to login page
            model.addAttribute("resetSuccess", true);

        } catch (IllegalArgumentException e) {
            model.addAttribute("resetSuccess", false);
            model.addAttribute("errorMessage", e.getMessage());
        }
        return "resetPassword.html";
    }
}