package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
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
 * This is the controller class for the resetPassword form.
 */
@Controller
public class ResetPasswordController {
    private final UserValidator userValidator;
    Logger logger = LoggerFactory.getLogger(ResetPasswordController.class);

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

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
}