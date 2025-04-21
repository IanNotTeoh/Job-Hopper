package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * This is the controller class for the forgotPassword form.
 */
@Controller
public class PasswordController {

    private final UserValidator userValidator;
    private final UserService userService;
    Logger logger = LoggerFactory.getLogger(PasswordController.class);

    @Autowired
    public PasswordController(UserValidator userValidator, UserService userService) {
        this.userValidator = userValidator;
        this.userService = userService;
    }

    /**
     * Gets page contents
     *
     * @return the forgotPassword page
     */
    @GetMapping("/forgot-password")
    public String getPage(Model model) {
        logger.info("GET /forgot-password");
        model.addAttribute("emailSent", false);
        return "forgotPassword.html";
    }

    /**
     * Sends a reset password link to an existing user's email
     *
     * @param email where the link will be sent to
     * @return forgotPassword page
     */
    @PostMapping("/forgot-password")
    public String sendEmail(@RequestParam(name = "email") String email, Model model) {
        logger.info("POST /forgot-password");
        try {
            List<String> errors = new ArrayList<>();
            userValidator.validateEmailGeneric(email, errors);
            if (!errors.isEmpty()) {
                throw new IllegalArgumentException(String.join("<br>", errors));
            }
            // show message and remove submit button even if user doesn't exist to block malicious users
            model.addAttribute("emailSent", true);
            if (!isRunningTest()) {
                userService.attemptResetPasswordLinkForUser(email);
                logger.info("SEND Email Success");
            }
            
        } catch (IllegalArgumentException e) {
            // Repopulate validation failing user email
            model.addAttribute("email", email);
            model.addAttribute("emailSent", false);  // Don't show reset password email sent
            model.addAttribute("errorMessage", e.getMessage());
        }
        return "forgotPassword.html";
    }

    /**
     * Gets the page url with resetCode
     *
     * @param resetCode the token that will be concatenated to the end of the url to make it distinct and secure
     * @return resetPassword page where they can enter a new password
     */
    @GetMapping("/reset-password/{resetCode}")
    public String getResetPasswordPage(@PathVariable("resetCode") String resetCode, Model model, RedirectAttributes redirectAttributes) {
        if (userService.isValidUUID(resetCode) && userService.getUserByResetCode(UUID.fromString(resetCode)).isPresent()) {
            model.addAttribute("resetSuccess", false);  // hide password reset success message
            return "resetPassword.html";
        }
        redirectAttributes.addAttribute("resetPasswordLinkExpired", "true");
        return "redirect:/login";
    }

    /**
     * Update the users password to a new one
     *
     * @param newPassword       the new password the user entered
     * @param newPasswordRetype the retyped new password the user typed
     * @return forgotPassword page
     */
    @PostMapping("/reset-password/{resetCode}")
    public String resetPassword(@RequestParam String newPassword,
                                @RequestParam String newPasswordRetype,
                                @PathVariable("resetCode") String resetCode,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        logger.info("POST /reset-password/{resetCode}");
        try {
            // Validate users new password
            List<String> errors = new ArrayList<>();
            UUID formattedCode = UUID.fromString(resetCode);
            UserProfile user = userService.getUserByResetCode(formattedCode).orElse(null);
            userValidator.validatePassword(newPassword, errors);
            userValidator.validatePasswordUnique(newPassword, user, errors);
            userValidator.confirmationPassword(newPassword, newPasswordRetype, errors); // check new re-entered password match
            if (!errors.isEmpty()) {
                throw new IllegalArgumentException(String.join("<br>", errors));
            }
            if (user != null) {
                userService.updateUserPassword(newPassword, user);
                userService.scheduleDeletePasswordResetCode(formattedCode, Duration.ofMillis(500));
                userService.sendPasswordResetConfirmation(user.getEmail(), "Home Helper Password Reset Confirmation");
            } else {
                redirectAttributes.addAttribute("resetPasswordLinkExpired", "true");
            }
            return "redirect:/login";

        } catch (IllegalArgumentException e) {
            model.addAttribute("resetSuccess", false);
            model.addAttribute("errorMessage", e.getMessage());
        }
        return "resetPassword.html";
    }

    /**
     * Checks to see if the code is running in a test. Does so by checking the thread name
     * and see if it's a test thread. Used to prevent controller from firing a 10-minute thread
     * blocking task.
     *
     * @return true if in test environment
     */
    private static boolean isRunningTest() {
        for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
            if (element.getClassName().startsWith("org.junit.") ||
                    element.getClassName().startsWith("org.springframework.boot.test.")) {
                return true;
            }
        }
        return false;
    }
}