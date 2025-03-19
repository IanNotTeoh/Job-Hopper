package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.FileUploadService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.FileUploadValidator;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import java.util.ArrayList;
import java.util.List;
import java.io.IOException;
import java.util.Objects;
import java.util.Optional;


/**
 * This is the controller class for the user profile edit form.
 */
@Controller
public class EditProfileController {
    Logger logger = LoggerFactory.getLogger(UserProfileController.class);
    private final FileUploadService fileUploadService;

    private final UserService userService;
    private final FileUploadValidator fileUploadValidation;

    private final SessionValidator sessionValidator;

    private final UserValidator userValidator;

    private final AuthenticationManager authenticationManager;
    @Autowired
    public EditProfileController(UserService userService, FileUploadService fileUploadService, SessionValidator sessionValidator, UserValidator userValidator, AuthenticationManager authenticationManager, FileUploadValidator fileUploadValidation) {
        this.userService = userService;
        this.sessionValidator = sessionValidator;
        this.userValidator = userValidator;
        this.authenticationManager = authenticationManager;
        this.fileUploadService = fileUploadService;
        this.fileUploadValidation = fileUploadValidation;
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
            populateFields(model,user.getFirstName(),user.getLastName(),user.getEmail());
            return "editProfile.html";
        }

        model.addAttribute("error", "User not found");
        return "forward:/error";
    }

    /**
     * Makes changes in the profile fields update the user repo.
     * Ensures that the requested user ID matches the currently logged-in user
     * as tracked by {@link SecurityContextHolder}.
     * <br><br>
     * If the user IDs do not match, the request is forwarded to the error page.
     * <br><br>
     * On success, the model is populated with the user's first name, last name,
     * and email. Any altered values are updated in the user repo.
     *
     * @param firstName first name of user
     * @param lastName last name of user
     * @param email email of user
     * @param errorMessage any relevant error messages
     * @param model  The model containing user details for record updating.
     * @return "userProfile.html" if successful; otherwise, forwards to "/error".
     */
    @PostMapping("/profile/{id}/editProfile")
    public String submitForm(@PathVariable("id") Long userId,
                             @RequestParam(value = "image", required = false, defaultValue = "null") MultipartFile file,
                             @RequestParam(name="firstName", required = false) String firstName,
                             @RequestParam(name="lastName", required = false, defaultValue = "") String lastName,
                             @RequestParam(name="email", required = false) String email,
                             @RequestParam(name="errorMessage", required = false) String errorMessage,
                             Model model, HttpServletRequest request) {
        logger.info("POST /editProfile");
        try {
            if (!this.sessionValidator.isUserLoggedIn(userId)) {
                model.addAttribute("error", "Oops you're not allowed to that!");
                return "forward:/error";
            }
            if (!file.isEmpty()) {
                try{
                    fileUploadValidation.validateFile(file);
                }catch (IllegalArgumentException e) {
                    model.addAttribute("fileErrorMessage", e.getMessage());
                }
                if(!handleFileUpload(userId,file,model)) {
                    return "editProfile.html";
                }
            }

            List<String> errors = new ArrayList<>();
            userValidator.validateEmail(email, errors, SecurityContextHolder.getContext().getAuthentication().getName());
            userValidator.validateFirstName(firstName, errors);
            userValidator.validateLastName(lastName, errors);
            if (!errors.isEmpty()) {
                throw new IllegalArgumentException(String.join("<br>", errors));
            }
            this.userService.updateUserById(firstName, lastName, email, userId);
            //update the authentication key for the security context holder in case email changes
            updateHttpSecurityContext(email, request);
            return "redirect:/redirectToUserProfile";
        } catch(IllegalArgumentException e){
            logger.warn("Form submission error: " + e.getMessage());
            populateFields(model, firstName, lastName, email);
            model.addAttribute("errorMessage", "Invalid input: " + e.getMessage());
        } catch (MaxUploadSizeExceededException e) {
            model.addAttribute("errorMessage", "Max upload size exceeded: " + e.getMessage());
        }
        return "editProfile.html";
    }

    /**
     * Updates the security context holder to hold the new user's email
     * @param email the newly updated user email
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
     * @param model the model to set the fields to
     * @param firstName first name of user
     * @param lastName last name of user
     * @param email email of user
     */
    private static void populateFields(Model model, String firstName, String lastName, String email) {
        model.addAttribute("firstName", firstName);
        model.addAttribute("lastName", lastName);
        model.addAttribute("email", email);
    }

    /**
     * Handles MaxUploadSizeExceededException as specified in application.properties
     * Catches exception before image is dealt with at all
     * @param exception for when upload file too large
     * @param model represents view for  error messages
     * @return string for url redirection
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ModelAndView handleMaxSizeException(MaxUploadSizeExceededException exception, Model model) {
//        model.addAttribute("fileErrorMessage", "Error: Image must be less than 10MB");
//        return "editProfile.html";
        ModelAndView modelAndView = new ModelAndView("editProfile"); // Redirect to error page
        modelAndView.addObject("message", "File size exceeds the maximum limit!");
        return modelAndView;
    }

    /**
     * Handles upload of profile pic to file system
     * Triggered when user uploads profile pic from user profile. Retrieves logged in user
     * Then attempts to upload to file system via fileUploadService and save the filepath
     * to the logged in user attribute profilePicPath
     *
     * @param userId  id of user to upload profile pic to
     * @param file of image to be uploaded
     * @param model representation of obj for display of err messages - pass attributes to view
     * @return boolean if fileupload is a success or not
     */
    private boolean handleFileUpload(Long userId, MultipartFile file, Model model) {
        try {
            UserProfile currentUser = userService.getUserById(userId).get();
            String currentFilePath = currentUser.getProfilePicFilePath();

            if (currentFilePath != null) {
                fileUploadService.deleteExistingProfilePic(currentFilePath);
            }
            String newFilePath = fileUploadService.uploadFile(file);
            userService.uploadProfilePicToFileSystem(currentUser, newFilePath);
            return true;
        } catch (IOException e) {
            logger.warn("Image Upload Failed: " + e.getMessage());
            model.addAttribute("fileErrorMessage", "Image Upload Failed");
            return false;
        }
    }
}