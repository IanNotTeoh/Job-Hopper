package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.FileUploadService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.FileUploadValidator;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.apache.tomcat.util.http.fileupload.FileUploadException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * This is the controller class for the user profile.
 * Handles the editing of user information and viewing the user profile.
 */
@Controller
public class ProfileController {
    Logger logger = LoggerFactory.getLogger(ProfileController.class);
    private final FileUploadService fileUploadService;
    private final RenovationService renovationService;
    private final UserService userService;
    private final FileUploadValidator fileUploadValidation;
    private final SessionValidator sessionValidator;
    private final UserValidator userValidator;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public ProfileController(UserService userService, FileUploadService fileUploadService, SessionValidator sessionValidator, UserValidator userValidator, PasswordEncoder passwordEncoder, FileUploadValidator fileUploadValidation, RenovationService renovationService) {
        this.userService = userService;
        this.sessionValidator = sessionValidator;
        this.userValidator = userValidator;
        this.fileUploadService = fileUploadService;
        this.fileUploadValidation = fileUploadValidation;
        this.renovationService = renovationService;
        this.passwordEncoder = passwordEncoder;

    }

    /**
     * Checks the current user via the {@link SecurityContextHolder} to obtain the user id.
     * It then redirects to the profile page of that obtained uid.
     * <br><br>
     * If any errors occur, the user is redirected back to the login page instead
     *
     * @return redirect to login on error, else redirect to profile
     */
    @GetMapping("/redirect-user-profile")
    public String redirectToUserProfile() {
        String userEmail;
        try {
            userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (NullPointerException e) {
            logger.error("Unable to obtain user email");
            return "redirect:/login";
        }
        if (userEmail.equals("anonymousUser") || userEmail.isEmpty()) {
            return "redirect:/login";
        }
        Long id = userService.getUserByEmail(userEmail).get().getUid();
        Optional<UserProfile> user = userService.getUserById(id);
        if (user.isEmpty()) {
            return "redirect:/login";
        }
        return "redirect:profile/" + id;
    }

    /**
     * Displays the profile of the provided user id. Checks if the given id is the same user as the
     * current logged in User tracked by {@link SecurityContextHolder}
     * <br><br>
     * If the user ids do not match, redirect to the error page
     *
     * @param userId the user id to display
     * @param model  representation of relevant user values set to parameters
     * @return userProfile on success else forward:/error
     */
    @GetMapping("/profile/{id}")
    public String displayProfile(@PathVariable("id") Long userId, Model model) {
        if (sessionValidator.isUserLoggedIn(userId)) {
            Optional<UserProfile> userToDisplay = this.userService.getUserById(userId);
            if (userToDisplay.isPresent()) {
                UserProfile user = userToDisplay.get();
                addProfileFields(model, user);
                addNavBarAttributes(userId, model, this.userService.getUserById(userId).get());
                return "userProfile";
            }
        }
        return "redirect:/login";
    }

    /**
     * Checks the current user via the {@link SecurityContextHolder} to obtain the user id.
     * It then redirects to the edit profile page of that obtained uid.
     * <br><br>
     * If any errors occur, the user is redirected back to the login page instead
     *
     * @return redirect to log in on error, else redirect to edit profile page
     */

    @GetMapping("/profile/redirect-edit-profile")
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
        return "redirect:/profile/" + id + "/edit-profile";
    }

    /**
     * Displays the edit profile page for the specified user ID.
     * Ensures that the requested user ID matches the currently logged-in user
     * as tracked by {@link SecurityContextHolder}.
     * <br><br>
     * If the user IDs do not match, the request is forwarded to the login page.
     * <br><br>
     * On success, the model is populated with the user's first name, last name,
     * and email so that the form is pre-filled.
     *
     * @param userId The ID of the user whose profile is to be displayed.
     * @param model  The model containing user details for form pre-filling.
     * @return "editProfile.html" if successful; otherwise, forwards to "/login".
     */
    @GetMapping("/profile/{id}/edit-profile")
    public String displayEditProfile(@PathVariable("id") Long userId, Model model) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || authentication.getName().equals("anonymousUser")) {
            model.addAttribute("error", "User not logged in");
            return "redirect:/login";
        }

        Optional<UserProfile> loggedInUser = this.userService.getUserByEmail(authentication.getName());

        if (loggedInUser.isEmpty() || !Objects.equals(userId, loggedInUser.get().getUid())) {
            model.addAttribute("error", "Oops, you're not allowed to access this!");
            return "redirect:/login";
        }

        Optional<UserProfile> userToDisplay = this.userService.getUserById(userId);

        if (userToDisplay.isPresent()) {
            UserProfile user = userToDisplay.get();
            addEditFields(model, user.getFirstName(), user.getLastName(), user.getEmail());
            addNavBarAttributes(userId, model, userService.getUserById(userId).get());
            return "editProfile.html";
        }

        model.addAttribute("error", "User not found");
        return "redirect:/login";
    }

    /**
     * Makes changes in the profile fields update the user repo.
     * Ensures that the requested user ID matches the currently logged-in user
     * as tracked by {@link SecurityContextHolder}.
     * <br><br>
     * If the user IDs do not match, the request is forwarded to the login page.
     * <br><br>
     * On success, the model is populated with the user's first name, last name,
     * and email. Any altered values are updated in the user repo.
     *
     * @param file         profile pic user wants to change to
     * @param firstName    first name of user
     * @param lastName     last name of user
     * @param email        email of user
     * @param errorMessage any relevant error messages
     * @param model        The model containing user details for record updating.
     * @return "userProfile.html" if successful; otherwise, forwards to "/login".
     */
    @PostMapping("/profile/{id}/edit-profile")
    public String submitForm(@PathVariable("id") Long userId,
                             @RequestParam(value = "image", required = false) MultipartFile file,
                             @RequestParam(name = "firstName", required = false) String firstName,
                             @RequestParam(name = "lastName", required = false, defaultValue = "") String lastName,
                             @RequestParam(name = "email", required = false) String email,
                             @RequestParam(name = "errorMessage", required = false) String errorMessage,
                             Model model, HttpServletRequest request) {
        logger.info("POST /edit-profile");
        try {
            if (!this.sessionValidator.isUserLoggedIn(userId)) {
                model.addAttribute("error", "Oops you're not allowed to that!");
                return "redirect:/login";
            }
            List<String> errors = new ArrayList<>();
            userValidator.validateEmail(email, errors, SecurityContextHolder.getContext().getAuthentication().getName());
            userValidator.validateFirstName(firstName, errors);
            userValidator.validateLastName(lastName, errors);
            if (file != null && !file.isEmpty() && !errors.isEmpty()) {
                try {
                    handleFileUpload(userId, file);
                } catch (FileUploadException e) {
                    errors.add(e.getMessage());
                }
            }
            if (!errors.isEmpty()) {
                throw new IllegalArgumentException(String.join("<br>", errors));
            }
            this.userService.updateUserById(firstName, lastName, email, userId);
            //update the authentication key for the security context holder in case email changes
            updateHttpSecurityContext(email, request);
            return "redirect:/redirect-user-profile";
        } catch (IllegalArgumentException e) {
            logger.warn("Form submission error: " + e.getMessage());
            addEditFields(model, firstName, lastName, email);
            model.addAttribute("errorMessage", "Invalid input: " + e.getMessage());
        } catch (MaxUploadSizeExceededException e) {
            model.addAttribute("errorMessage", "Max upload size exceeded: " + e.getMessage());
        }
        addNavBarAttributes(userId, model, userService.getUserById(userId).get());
        return "editProfile.html";
    }

    /**
     * Checks the current user via the {@link SecurityContextHolder} to obtain the user id.
     * It then redirects to the edit profile page of that obtained uid.
     * br><br>
     * If any errors occur, the user is redirected back to the login page instead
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
    public String submitPasswordForm(@RequestParam String newPassword,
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
                this.userService.updateUserPasswordAndSendEmail(newPassword, userId);

                addNavBarAttributes(userId, model, this.userService.getUserById(userId).get());
                addEditFields(model, user.getFirstName(), user.getLastName(), user.getEmail());
                return "redirect:/profile/redirect-edit-profile";
            }

        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
        }
        addPasswordAttributes(model, oldPassword, newPassword, retypeNewPassword);
        addNavBarAttributes(userId, model, this.userService.getUserById(userId).get());
        return "updatePassword.html";
    }

    /**
     * Updates the security context holder to hold the new user's email
     *
     * @param email   the newly updated user email
     * @param request the current {@link HttpServletRequest}
     */
    private void updateHttpSecurityContext(String email, HttpServletRequest request) {
        Optional<UserProfile> user = this.userService.getUserByEmail(email);
        if (user.isPresent()) {
            Authentication key = new UsernamePasswordAuthenticationToken(email, null, user.get().getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(key);

            HttpSession session = request.getSession();
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    SecurityContextHolder.getContext());
        }
    }

    /**
     * Sets the firstName, lastName, email fields of the model
     *
     * @param model     the model to set the fields to
     * @param firstName first name of user
     * @param lastName  last name of user
     * @param email     email of user
     */
    private static void addEditFields(Model model, String firstName, String lastName, String email) {
        model.addAttribute("firstName", firstName);
        model.addAttribute("lastName", lastName);
        model.addAttribute("email", email);
    }

    /**
     * Handles upload of profile pic to file system
     * Triggered when user uploads profile pic from user profile. Retrieves logged in user
     * Then attempts to upload to file system via fileUploadService and save the filepath
     * to the logged in user attribute profilePicPath
     *
     * @param userId id of user to upload profile pic to
     * @param file   of image to be uploaded
     */
    private void handleFileUpload(Long userId, MultipartFile file) throws FileUploadException {
        fileUploadValidation.validateFile(file);
        try {
            UserProfile currentUser = userService.getUserById(userId).get();
            String currentFilePath = currentUser.getProfilePicFilePath();

            if (currentFilePath != null) {
                fileUploadService.deleteExistingProfilePic(currentFilePath);
            }
            String newFilePath = fileUploadService.uploadFile(file);
            userService.uploadProfilePicToFileSystem(currentUser, newFilePath);
        } catch (IOException e) {
            throw new FileUploadException("Image Upload Failed");
        }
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
        model.addAttribute("navRenovationRecords", renovations);
        model.addAttribute("loggedIn", true);
        model.addAttribute("navProfileImage", userService.getUserProfilePicPath(loggedInUser));
        model.addAttribute("navFirstName", loggedInUser.getFirstName());
    }

    /**
     * Adds user profile attributes
     *
     * @param model        the model of the page
     * @param loggedInUser the logged-in UserProfile
     */
    private void addProfileFields(Model model, UserProfile loggedInUser) {
        model.addAttribute("firstName", loggedInUser.getFirstName());
        model.addAttribute("lastName", loggedInUser.getLastName());
        model.addAttribute("email", loggedInUser.getEmail());
        model.addAttribute("timeStamp", loggedInUser.getCreatedTimestamp());
        model.addAttribute("profileImage", userService.getUserProfilePicPath(loggedInUser));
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