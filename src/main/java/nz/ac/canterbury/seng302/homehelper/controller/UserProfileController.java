package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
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

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.Optional;

/**
 * The controller for the user profile. Handles verifying the current user and displaying the user info
 */
@Controller
public class UserProfileController {
    Logger logger = LoggerFactory.getLogger(UserProfileController.class);

    private final UserService userService;

    // path where users profile photo will be stored locally
    private final String uploadDir = Paths.get("src", "main", "resources", "images").toString();

    @Autowired
    public UserProfileController(UserService userService) {
        this.userService = userService;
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
     * Handles uploading of image for user profile photo.
     * Saves the files to relevant folder - src/main/resources/images/...
     * Gets the users filepath name and sends it to userService to deal with storage
     * @param file image user uploads for profile photo
     * @param model representation of values to pass to view ( err messages )
     */
    @PostMapping("/upload")
    public void handleFileUpload(@RequestParam("file")MultipartFile file, Model model) {
        try {
            File uploadDirectory = new File(uploadDir);

            // save file to resources/images folder
            String originalFilename = file.getOriginalFilename();
            String filePath = uploadDir + File.separator + originalFilename;
            File destinationFile = new File(filePath);
            file.transferTo(destinationFile);

            // store filepath in database
            String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
            Optional<UserProfile> loggedInUser = this.userService.getUserByEmail(userEmail);
            Long userId = loggedInUser.get().getUid();
            String relativeFilePath = "/images/"+ originalFilename;
            this.userService.updateProfilePhoto(userId, relativeFilePath);

        } catch (IOException e) {
            // transfer exception
            throw new RuntimeException(e);
        }
        return;
    }
}
