package nz.ac.canterbury.seng302.homehelper.validator;


import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;


/**
 * The validator class responsible for checking if the user is logged in and
 * has the right permissions
 */
@Service
public class SessionValidator {
    private final UserService userService;

    @Autowired
    public SessionValidator(UserService userService) {
        this.userService = userService;
    }

    /**
     * Checks to see if the logged-in user's id matches the provided uid
     * @param uid the uid to compare against the current logged in user
     * @return true if it matches, false otherwise
     */
    public boolean isUserLoggedIn(Long uid) {
        String loggedInUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<UserProfile> loggedInUser = this.userService.getUserByEmail(loggedInUserEmail);
        return loggedInUser.isPresent() && Objects.equals(loggedInUser.get().getUid(), uid);
    }
}
