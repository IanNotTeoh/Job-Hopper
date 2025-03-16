package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.FileUploadService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;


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


    @Autowired
    public EditProfileController(UserService userService, FileUploadService fileUploadService) {
        this.userService = userService;
        this.fileUploadService = fileUploadService;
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
     * Handles upload of profile pic to file system
     * Triggered when user uploads profile pic from user profile. Retrieves logged in user
     * Then attempts to upload to file system via fileUploadService and save the filepath
     * to the logged in user attribute profilePicPath
     * @param file of image to be uploaded
     * @param model representation of obj for display of err messages - pass attributes to view
     * @return
     */
    @PostMapping("/upload")
    public String uploadProfilePicToFileSystem(@RequestParam("image") MultipartFile file, Model model) {
        logger.info("POST /upload");
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<UserProfile> loggedInUser = this.userService.getUserByEmail(userEmail);
        if(loggedInUser.isPresent()) {
            try{
                String filePath = fileUploadService.uploadFile(file);
                userService.uploadProfilePicToFileSystem(loggedInUser.get(), filePath);
                model.addAttribute("successMessage", "Successfully Uploaded Image!");
            } catch (IOException e) {// TODO personalise error messages depending on reason of failure
                model.addAttribute("errorMessage", "Image Upload Failed");
            }
            return "editProfile.html";
        }
        model.addAttribute("error", "Oops you're not allowed to that!");
        return "forward:/error";
    }

    /**
     * Handles downloading of the users profile pic for display
     *
     * @param fileName image user uploads for profile photo
     */
    @GetMapping("/fileSystem/{fileName}")
    public String downloadProfilePicFromFileSystem(@PathVariable("fileName") String fileName, Model model){
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<UserProfile> loggedInUser = this.userService.getUserByEmail(userEmail);
        if(loggedInUser.isPresent()) {
            try{
                byte[] profilePicData = userService.downloadProfilePicFromFileSystem(loggedInUser.get(), fileName);
                model.addAttribute("profilePicData", profilePicData);
            } catch (IOException e) { // TODO personalise error messages depending on reason of failure
                model.addAttribute("imageError", "File download failed");
            }
            return "redirect:profile/" + loggedInUser.get().getUid();
        }
        model.addAttribute("error", "Oops you're not allowed to that!");
        return "forward:/error";
    }
}
