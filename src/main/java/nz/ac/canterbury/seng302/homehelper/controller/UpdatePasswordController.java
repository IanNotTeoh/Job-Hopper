package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.SendEmailService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

/**
 * The controller for the update password page.
 */
@Controller
public class UpdatePasswordController {
    private final UserValidator userValidator;
    private final SessionValidator sessionValidator;
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;
    private final SendEmailService sendEmailService;
    private final RenovationService renovationService;
    Logger logger = LoggerFactory.getLogger(ResetPasswordController.class);

    @Autowired
    public UpdatePasswordController(UserService userService, UserValidator userValidator, SessionValidator sessionValidator, PasswordEncoder passwordEncoder, SendEmailService sendEmailService, RenovationService renovationService) {
        this.userService = userService;
        this.sessionValidator = sessionValidator;
        this.passwordEncoder = passwordEncoder;
        this.userValidator = userValidator;
        this.sendEmailService = sendEmailService;
        this.renovationService = renovationService;
    }

    /**
     * Checks the current user via the {@link SecurityContextHolder} to obtain the user id.
     * It then redirects to the edit profile page of that obtained uid.
     * br><br>
     * If any errors occur, the user is redirected back to the login page instead
     * Copied any changed from EditProfileController
     *
     * @return redirect to log in on error, else redirect to change password page
     */
    @GetMapping("/redirect-update-password")
    public String redirectUpdatePassword() {
        String userEmail;

        try {
            userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (NullPointerException e) {
            logger.error("Unable to obtain user email");
            return "redirect:/login";
        }

        if (userEmail.equals("anonymousUser")) {
            return "redirect:/login";
        }
        Long id = userService.getUserByEmail(userEmail).get().getUid();
        Optional<UserProfile> user = userService.getUserById(id);

        if (user.isEmpty()) {
            return "redirect:/login";
        }
        return "redirect:/profile/edit-profile/update-password/" + id;
    }

    /**
     * Displays the update password page for the specified user ID.
     * Ensures that the requested user ID matches the currently logged-in user
     * as tracked by {@link SecurityContextHolder}.
     * <br><br>
     * If the user IDs do not match, the request is forwarded to the error page.
     * <br><br>
     * Copied and changed from EditProfileController
     *
     * @param userId The ID of the user whose password is being changed
     * @param model  The model containing user details for form pre-filling.
     * @return "updatePassword.html" if successful; otherwise, forwards to "/error".
     */
    @GetMapping("/profile/edit-profile/update-password/{id}")
    public String displayUpdatePassword(@PathVariable("id") Long userId, Model model) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || authentication.getName().equals("anonymousUser")) {
            model.addAttribute("error", "User not logged in");
            return "redirect:";
        }

        if (!sessionValidator.isUserLoggedIn(userId)) {
            model.addAttribute("error", "Oops, you're not allowed to access this!");
            return "redirect:/login";
        }
        addNavBarAttributes(userId, model, this.userService.getUserById(userId).get());
        return "updatePassword.html";
    }

    /**
     * Makes changes in the profile fields update the user repo.
     * Ensures that the requested user ID matches the currently logged-in user
     * as tracked by {@link SecurityContextHolder}.
     * <br><br>
     * If the user IDs do not match, the request is forwarded to the error page.
     * <br><br>
     * On success, the new password is passed to the userService for it to be updated in the user repo
     *
     * @param userId      The ID of the user whose password is being changed
     * @param newPassword new password
     * @param model       The model containing user details for record updating.
     * @return "userProfile.html" if successful; otherwise, forwards to "/error".
     */
    @PostMapping("/profile/edit-profile/update-password/{id}")
    public String submitForm(@RequestParam String newPassword,
                             @RequestParam String retypeNewPassword,
                             @RequestParam String oldPassword,
                             @PathVariable("id") Long userId,
                             Model model) {
        logger.info("POST /profile/edit-profile/update-password/{id}");

        try {
            UserProfile user = userService.getUserById(userId).orElse(null);
            if (user != null) {
                this.userValidator.validateNewPassword(user, newPassword, retypeNewPassword, oldPassword);
                String encodedPassword = passwordEncoder.encode(newPassword);
                this.userService.updateUserPasswordById(userId, encodedPassword);
                String messageContent = "Your HomeHelper password has been updated successfully. If you did not request this change, please take immediate action to secure your account.";
                this.sendEmailService.sendEmail(this.userService.getUserById(userId).get().getEmail(), "HomeHelper Password updated successfully!", messageContent);
                addNavBarAttributes(userId, model, this.userService.getUserById(userId).get());
                addEditFields(model, user);
                return "redirect:/profile/redirect-edit-profile";
            }

        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());

            Object errorAttr = model.getAttribute("errorMessage");
            if (errorAttr instanceof String errorMessage) {
                if (errorMessage.contains("Your old password is incorrect")) {
                    oldPassword = "";
                }
                if (errorMessage.contains("Your password must be at least 8 characters long and include at least one " +
                        "uppercase letter, one lowercase letter, one number, and one special character.")) {
                    newPassword = "";
                    retypeNewPassword = "";
                }
                if (errorMessage.contains("The new passwords do not match")) {
                    retypeNewPassword = "";
                }
            }
        }
        addPasswordAttributes(model, oldPassword, newPassword, retypeNewPassword);
        addNavBarAttributes(userId, model, this.userService.getUserById(userId).get());
        return "updatePassword.html";
    }

    /**
     * Adds the required attributes to populate the nav bar
     *
     * @param userId       the current logged-in user id
     * @param model        the model of the page
     * @param loggedInUser the logged-in UserProfile
     */
    private void addNavBarAttributes(Long userId, Model model, UserProfile loggedInUser) {
        List<RenovationRecord> renovations = renovationService.getAllRenovationRecords(Math.toIntExact(userId));
        model.addAttribute("userId", userId);
        model.addAttribute("renovationRecords", renovations);
        model.addAttribute("loggedIn", true);
        model.addAttribute("profileImage", userService.getUserProfilePicPath(loggedInUser));
        model.addAttribute("firstName", loggedInUser.getFirstName());
    }

    /**
     * Adds edit-profile attribute
     *
     * @param model        the model of the page
     * @param loggedInUser the logged-in UserProfile
     */
    private void addEditFields(Model model, UserProfile loggedInUser) {
        model.addAttribute("firstName", loggedInUser.getFirstName());
        model.addAttribute("lastName", loggedInUser.getLastName());
        model.addAttribute("email", loggedInUser.getEmail());
    }

    /**
     * Adds password attributes to the model
     *
     * @param model             the model of the page
     * @param oldPassword       users old password
     * @param newPassword       users new inputted password
     * @param retypeNewPassword users new inputted password retyped
     */
    private void addPasswordAttributes(Model model, String oldPassword, String newPassword, String retypeNewPassword) {
        model.addAttribute("oldPassword", oldPassword);
        model.addAttribute("newPassword", newPassword);
        model.addAttribute("retypeNewPassword", retypeNewPassword);
    }
}
