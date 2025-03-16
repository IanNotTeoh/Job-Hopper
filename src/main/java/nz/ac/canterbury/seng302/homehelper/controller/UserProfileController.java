package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.FileUploadService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Objects;
import java.util.Optional;

/**
 * The controller for the user profile. Handles verifying the current user and displaying the user info
 */
@Controller
public class UserProfileController {
    private final FileUploadService fileUploadService;
    Logger logger = LoggerFactory.getLogger(UserProfileController.class);

    private final UserService userService;


    @Autowired
    public UserProfileController(UserService userService, FileUploadService fileUploadService) {
        this.userService = userService;
        this.fileUploadService = fileUploadService;
    }

    /**
     * Checks the current user via the {@link SecurityContextHolder} to obtain the user id.
     * It then redirects to the profile page of that obtained uid.
     *<br><br>
     * If any errors occur, the user is redirected back to the login page instead
     * @return redirect to login on error, else redirect to profile
     */
    @GetMapping("/redirectToUserProfile")
    public String redirectToUserProfile() {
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
        Optional<UserProfile> user =userService.getUserById(id);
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
     * @param userId the user id to display
     * @param model representation of relevant user values set to parameters
     * @return userProfile on success else forward:/error
     */
    @GetMapping("/profile/{id}")
    public String displayProfile(@PathVariable("id") Long userId, Model model) {
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<UserProfile> loggedInUser = this.userService.getUserByEmail(userEmail);
        if (loggedInUser.isPresent() && Objects.equals(userId, loggedInUser.get().getUid())) {
            Optional<UserProfile> userToDisplay = this.userService.getUserById(userId);
            if (userToDisplay.isPresent()) {
                UserProfile user = userToDisplay.get();
                model.addAttribute("firstName", user.getFirstName());
                model.addAttribute("lastName", user.getLastName());
                model.addAttribute("email", user.getEmail());
                model.addAttribute("timeStamp", user.getCreatedTimestamp());

                return "userProfile";
            }
        }
        model.addAttribute("error", "Oops you're not allowed to that!");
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
        logger.info("POST /filesystem");
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<UserProfile> loggedInUser = this.userService.getUserByEmail(userEmail);
        if(loggedInUser.isPresent()) {
            try{
                String filePath = fileUploadService.uploadFile(file);
                userService.uploadProfilePicToFileSystem(loggedInUser.get(), filePath);
            } catch (IOException e) { // TODO personalise error messages depending on reason of failure
                model.addAttribute("error", "File upload failed");
            }
            return "redirect:profile/" + loggedInUser.get().getUid();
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
