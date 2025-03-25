package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Objects;
import java.util.Optional;

/**
 * The controller for the update password page.
 */
@Controller
public class UpdatePasswordController {

    Logger logger = LoggerFactory.getLogger(UserProfileController.class);

    private final UserService userService;

    @Autowired
    public UpdatePasswordController(UserService userService) {
        this.userService = userService;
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

    @GetMapping("/redirectUpdatePassword")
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
        return "redirect:/profile/editProfile/updatePassword/" + id;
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
     * @param userId The ID of the user whose profile is to be displayed.
     * @param model  The model containing user details for form pre-filling.
     * @return "updatePassword.html" if successful; otherwise, forwards to "/error".
     */

    @GetMapping("/profile/editProfile/updatePassword/{id}")
    public String displayUpdatePassword(@PathVariable("id") Long userId, Model model) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || authentication.getName().equals("anonymousUser")) {
            model.addAttribute("error", "User not logged in");
            return "forward:/error";
        }

        Optional<UserProfile> loggedInUser = this.userService.getUserByEmail(authentication.getName());

        if (loggedInUser.isEmpty() || !Objects.equals(userId, loggedInUser.get().getUid())) {
            model.addAttribute("error", "Oops, you're not allowed to access this!");
            return "forward:/error";
        }

        return "updatePassword.html";
    }
}
