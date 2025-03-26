package nz.ac.canterbury.seng302.homehelper.controller;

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

import java.util.ArrayList;
import java.util.List;

/**
 * This is the controller class for the forgotPassword form.
 */
@Controller
public class ForgotPasswordController {
    Logger logger = LoggerFactory.getLogger(ForgotPasswordController.class);
    private final SendEmailService sendEmailService;
    private final UserValidator userValidator;

    @Autowired
    public ForgotPasswordController(SendEmailService sendEmailService, UserValidator userValidator) {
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
        List<String> errors = new ArrayList<>();
        userValidator.validateEmailGeneric(email, errors);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join("<br>", errors));
        }
        // show message and remove submit button even if user doesn't exist to block malicious users
        model.addAttribute("emailSent", true);
        sendEmailService.sendResetPasswordEmail(email);

    } catch (IllegalArgumentException e) {
        // Repopulate validation failing user email
        model.addAttribute("email", email);
        model.addAttribute("emailSent", false);  // Don't show reset password email sent
        model.addAttribute("errorMessage", e.getMessage());
    }
    return "forgotPassword.html";
    }
}