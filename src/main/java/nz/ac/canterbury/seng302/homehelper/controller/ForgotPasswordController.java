package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.SendEmailService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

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

    @Autowired
    public ForgotPasswordController(UserService userService, SendEmailService sendEmailService){
        this.userService = userService;
        this.sendEmailService = sendEmailService;
    }

    /**
     * Gets page contents
     * @return the forgotPassword page
     */
    @GetMapping("/forgotPassword")
    public String getPage() {
        logger.info("GET /forgotPassword");
        return "forgotPassword.html";
    }

    /**
     * Sends a reset password link to an existing user's email
     * @param email where the link will be sent to
     * @return forgotPassword page
     */
    @PostMapping("/forgotPassword")
    public String sendEmail(@RequestParam(name = "email") String email) {
        logger.info("POST /forgotPassword");

        Optional<UserProfile> potentialUser = userService.getUserByEmail(email);
        if (potentialUser.isEmpty()) {
            // TODO: Output the message saying if the email exists then a link was sent
        } else {
            UserProfile user = potentialUser.get();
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
        return "forgotPassword.html";
    }
}