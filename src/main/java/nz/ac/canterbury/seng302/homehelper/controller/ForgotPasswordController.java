package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.SendEmailService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * This is the controller class for the forgotPassword form.
 */
@Controller
public class ForgotPasswordController {

    private final UserValidator userValidator;
    private final UserService userService;
    Logger logger = LoggerFactory.getLogger(ForgotPasswordController.class);

    @Autowired
    public ForgotPasswordController(UserValidator userValidator, UserService userService) {
        this.userValidator = userValidator;
        this.userService = userService;
    }

    /**
     * Gets page contents
     *
     * @return the forgotPassword page
     */
    @GetMapping("/forgotPassword")
    public String getPage(Model model) {
        logger.info("GET /forgotPassword");
        model.addAttribute("emailSent", false);
        return "forgotPassword.html";
    }

    /**
     * Sends a reset password link to an existing user's email
     *
     * @param email where the link will be sent to
     * @return forgotPassword page
     */
    @PostMapping("/forgotPassword")
    public String sendEmail(@RequestParam(name = "email") String email, Model model) {
        logger.info("POST /forgotPassword");
        try {
            List<String> errors = new ArrayList<>();
            userValidator.validateEmailGeneric(email, errors);
            if (!errors.isEmpty()) {
                throw new IllegalArgumentException(String.join("<br>", errors));
            }
            // show message and remove submit button even if user doesn't exist to block malicious users
            model.addAttribute("emailSent", true);
            // 10 minutes is the time till registration code expiry as outlined in U6 AC2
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