package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.h2.engine.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;


import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;


/**
 * This is the controller class for the user profile edit form.
 */
@Controller
public class EditProfileController {
    Logger logger = LoggerFactory.getLogger(UserProfileController.class);

    private final UserService userService;
    private final UserRepository userRepository;
    private final UserValidator userValidator;

    @Autowired
    public EditProfileController(UserService userService, UserRepository userRepository, UserValidator userValidator) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.userValidator = userValidator;
    }

    /**
     * Checks the current user via the {@link SecurityContextHolder} to obtain the user id.
     * It then redirects to the edit profile page of that obtained uid.
     * <br><br>
     * If any errors occur, the user is redirected back to the login page instead
     *
     * @return redirect to log in on error, else redirect to edit profile page
     */

    @GetMapping("/profile/redirectEditProfile")
    public String redirectEditProfile() {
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
        return "redirect:/profile/" + id + "/editProfile";
    }

    /**
     * Displays the edit profile page for the specified user ID.
     * Ensures that the requested user ID matches the currently logged-in user
     * as tracked by {@link SecurityContextHolder}.
     * <br><br>
     * If the user IDs do not match, the request is forwarded to the error page.
     * <br><br>
     * On success, the model is populated with the user's first name, last name,
     * and email so that the form is pre-filled.
     *
     * @param userId The ID of the user whose profile is to be displayed.
     * @param model  The model containing user details for form pre-filling.
     * @return "editProfile.html" if successful; otherwise, forwards to "/error".
     */
    @GetMapping("/profile/{id}/editProfile")
    public String displayEditProfile(@PathVariable("id") Long userId, Model model) {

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

        Optional<UserProfile> userToDisplay = this.userService.getUserById(userId);

        if (userToDisplay.isPresent()) {
            UserProfile user = userToDisplay.get();
            model.addAttribute("firstName", user.getFirstName());
            model.addAttribute("lastName", user.getLastName());
            model.addAttribute("email", user.getEmail());
            return "editProfile.html";
        }

        model.addAttribute("error", "User not found");
        return "forward:/error";
    }


    /**
     * Makes changes in the profile fields update the {@link UserRepository}.
     * Ensures that the requested user ID matches the currently logged-in user
     * as tracked by {@link SecurityContextHolder}.
     * <br><br>
     * If the user IDs do not match, the request is forwarded to the error page.
     * <br><br>
     * On success, the model is populated with the user's first name, last name,
     * and email. Any altered values are updated in the {@link UserRepository}.
     *
     * @param firstName first name of user
     * @param lastName last name of user
     * @param email email of user
     * @param errorMessage any relevant error messages
     * @param model  The model containing user details for record updating.
     * @return "userProfile.html" if successful; otherwise, forwards to "/error".
     */
    @PostMapping("/profile/{id}/editProfile")
    public String submitForm(@RequestParam(name="firstName", required = false) String firstName,
                             @RequestParam(name="lastName", required = false, defaultValue = "") String lastName,
                             @RequestParam(name="email", required = false) String email,
                             @RequestParam(name="errorMessage", required = false) String errorMessage,
                             Model model, HttpServletRequest request) {
        logger.info("POST /editProfile");
        try {

            // validation checks
            List<String> errors = new ArrayList<>();
            userValidator.validateFirstName(firstName, errors);
            userValidator.validateLastName(lastName, errors);
            if (!errors.isEmpty()) {
                throw new IllegalArgumentException(String.join("<br>", errors));
            }
            // database query to update data
            userService.updateUserFirstName(firstName, lastName, email);

            HttpSession session = request.getSession();
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    SecurityContextHolder.getContext());

            return "redirect:/redirectToUserProfile";

        } catch (IllegalArgumentException e) {
            logger.warn("Form submission error: " + e.getMessage());
            model.addAttribute("firstName", firstName.trim());
            model.addAttribute("lastName", lastName.trim());
            model.addAttribute("email", email.trim());
            model.addAttribute("errorMessage", "Invalid input: " + e.getMessage());
            return "editProfile.html";
        }
    }
}
