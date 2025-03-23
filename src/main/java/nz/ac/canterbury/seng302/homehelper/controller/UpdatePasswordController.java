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
@Controller
public class UpdatePasswordController {

    Logger logger = LoggerFactory.getLogger(UserProfileController.class);

    private final UserService userService;
    @Autowired
    public UpdatePasswordController(UserService userService) {
        this.userService = userService;
    }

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
        return "redirect:/profile/" + id + "/editProfile/updatePassword";
    }

    @GetMapping("/profile/{id}/editProfile/updatePassword")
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

        Optional<UserProfile> userToDisplay = this.userService.getUserById(userId);

        if (userToDisplay.isPresent()) {
            UserProfile user = userToDisplay.get();
            //populateFields(model,user.getFirstName(),user.getLastName(),user.getEmail());
            return "updatePassword";
        }

        model.addAttribute("error", "User not found");
        return "forward:/error";
    }
}
