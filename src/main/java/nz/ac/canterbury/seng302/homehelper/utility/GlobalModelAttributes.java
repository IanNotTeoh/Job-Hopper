package nz.ac.canterbury.seng302.homehelper.utility;


import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Optional;

@ControllerAdvice
public class GlobalModelAttributes {

    @Autowired
    private UserService userService;

    @Autowired
    private RenovationService renovationService;

    @ModelAttribute
    public void addNavBarAttributes(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // Safe check for anonymous or missing authentication
        if (auth == null || !auth.isAuthenticated()) {
            model.addAttribute("loggedIn", false);
            return;
        }

        String email = auth.getName();
        if (email == null || email.equalsIgnoreCase("anonymousUser")) {
            model.addAttribute("loggedIn", false);
            return;
        }

        Optional<UserProfile> optionalUser = userService.getUserByEmail(email);
        if (optionalUser.isEmpty()) {
            model.addAttribute("loggedIn", false);
            return;
        }

        UserProfile user = optionalUser.get();
        Long userId = user.getUid();

        model.addAttribute("loggedIn", true);
        model.addAttribute("userId", userId);
        model.addAttribute("navFirstName", user.getFirstName());
        model.addAttribute("navProfileImage", userService.getUserProfilePicPath(user));
        model.addAttribute("navRenovationRecords", renovationService.getAllRenovationRecords(userId.intValue()));
    }
}
