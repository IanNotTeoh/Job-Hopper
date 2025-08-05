package nz.ac.canterbury.seng302.homehelper.validator;


import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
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
    private final RenovationService renovationService;
    private final JobService jobService;

    @Autowired
    public SessionValidator(UserService userService, RenovationService renovationService, JobService jobService) {
        this.userService = userService;
        this.renovationService = renovationService;
        this.jobService = jobService;
    }

    /**
     * Checks to see if the logged-in user's id matches the provided uid
     *
     * @param uid the uid to compare against the current logged-in user
     * @return true if it matches, false otherwise
     */
    public boolean isUserLoggedInCheckinItsOwnData(Long uid) {
        String loggedInUserEmail = getLoggedInUserEmail();
        if (loggedInUserEmail == null) {
            return false;
        }
        Optional<UserProfile> loggedInUser = this.userService.getUserByEmail(loggedInUserEmail);
        return loggedInUser.isPresent() && Objects.equals(loggedInUser.get().getUid(), uid);
    }
    /**
     * Retrieves the email of the currently logged-in user.
     *
     * @return the email of the logged-in user, or null if not authenticated
     */
    public String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return null;
        }
        return authentication.getName();

    }

    /**
     * Checks to see if the logged-in user's id matches the provided uid
     *
     * @return true if it matches, false otherwise
     */
    public boolean isUserLoggedIn() {
        String loggedInUserEmail = getLoggedInUserEmail();
        if (loggedInUserEmail == null) {
            return false;
        }
        Optional<UserProfile> loggedInUser = this.userService.getUserByEmail(loggedInUserEmail);
        return loggedInUser.isPresent() ;
    }


    /**
     * Checks to see if the provided user owns the provided RenovationRecord
     *
     * @param uid the uid of the user
     * @param rid the renovation id of the requested RenovationRecord
     * @return true if the user owns the requested RenovationRecord
     */
    public boolean doesUserOwnThisRecord(Long uid, Long rid) {
        RenovationRecord requestedRecord = renovationService.getOneRenovationRecord(Math.toIntExact(rid)).orElse(null);
        if (requestedRecord != null) {
            return Objects.equals(requestedRecord.getUserProfile().getUid(), uid);
        }
        return false;
    }

    /**
     * Checks to see if the provided user owns the provided Job
     *
     * @param uid the uid of the user
     * @param jid the renovation id of the requested Job
     * @return true if the user owns the requested Job
     */
    public boolean doesUserOwnThisJob(Long uid, Long jid) {
        Job requestedJob = jobService.getOneJob(jid).orElse(null);
        if (requestedJob != null) {
            return Objects.equals(requestedJob.getRenovationRecord().getUserProfile().getUid(), uid);
        }
        return false;
    }
}