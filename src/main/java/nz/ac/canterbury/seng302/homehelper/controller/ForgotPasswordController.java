package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.SendEmailService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


/**
 * This is the controller class for the forgotPassword form.
 */
@Controller
public class ForgotPasswordController {
    Logger logger = LoggerFactory.getLogger(ForgotPasswordController.class);

    private final UserService userService;
    private final SendEmailService sendEmailService;
    private final UserValidator userValidator;

    @Autowired
    public ForgotPasswordController(UserService userService, SendEmailService sendEmailService, UserValidator userValidator) {
        this.userService = userService;
        this.sendEmailService = sendEmailService;
        this.userValidator = userValidator;
    }

    /**
     * Gets page contents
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
     * @param email where the link will be sent to
     * @return forgotPassword page
     */
    @PostMapping("/forgotPassword")
    public String sendEmail(@RequestParam(name = "email") String email, Model model) {
        logger.info("POST /forgotPassword");
    try {
        Optional<UserProfile> potentialUser = userService.getUserByEmail(email);
        if (potentialUser.isEmpty()) {
            model.addAttribute("emailSent", false);  // Hide reset password email sent
            model.addAttribute("emailError", "Email is not registered");  // Show email not found message
        } else {
            UserProfile user = potentialUser.get();
            List<String> errors = new ArrayList<>();
            userValidator.validateEmailGeneric(email, errors);
            if (!errors.isEmpty()) {
                throw new IllegalArgumentException(String.join("<br>", errors));
            }
            model.addAttribute("emailSent", true);  // show message and remove submit button
            userService.addResetPasswordCode(user);

            String resetLink = "http://localhost:8080/resetPassword" + user.getResetPasswordCode();

            String messageContent = "<html><body>"
                    + "<h2>Reset Password</h2>"
                    + "<p>Click the link below to reset your password:</p>"
                    + "<p><a href=\"" + "http://localhost:8080/resetPassword" + "\">Reset Password</a></p>"
                    + "<p>If you did not request this, please ignore this email.</p>"
                    + "</body></html>";

            sendEmailService.sendEmail(email, "Home Helper Password Reset", messageContent, true);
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
}