package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.Theme;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static nz.ac.canterbury.seng302.homehelper.utility.ThemeFileNames.DEFAULT_THEME_FILE;

/**
 * Service class for User, defined by the {@link Service} annotation.
 * This class links automatically with {@link UserRepository} and {@link PasswordEncoder}, see
 * the
 * {@link Autowired} annotation below
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SendEmailService sendEmailService;
    private final ScheduledExecutorService scheduledExecutorService;
    private final ThemeService themeService;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, SendEmailService sendEmailService, ScheduledExecutorService scheduledExecutorService, ThemeService themeService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.sendEmailService = sendEmailService;
        this.scheduledExecutorService = scheduledExecutorService;
        this.themeService = themeService;
    }

    public Optional<UserProfile> getUserByEmail(String email) {
        return this.userRepository.findByEmail(email);
    }


    /**
     * Updates the user's first and last name, and email by their id
     *
     * @param firstName new first name
     * @param lastName  new last name
     * @param email     new email
     * @param id        {@link Long} uid
     */
    public void updateUserById(String firstName, String lastName, String email, Long id) {
        UserProfile user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        this.userRepository.updateUserProfileById(firstName, lastName, email, id);
    }

    public UserProfile updateUser(UserProfile userProfile) {
        return this.userRepository.saveAndFlush(userProfile);
    }

    public Optional<UserProfile> getUserById(Long id) {
        return this.userRepository.findById(id);
    }

    public Optional<UserProfile> getUserByResetCode(UUID resetCode) {
        return this.userRepository.findByResetCode(resetCode);
    }

    /**
     * Adds a user to persistence, hashes and set the password and set the date of creation and user's theme
     *
     * @param user object to persist
     * @return the saved user object
     */
    public UserProfile addUser(UserProfile user) throws IllegalArgumentException {
        String hashedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(hashedPassword);
        user.setCreatedTimestamp(LocalDateTime.now().toLocalDate());
        Theme defaultTheme = themeService.getThemeByName("Default").orElse(null);
        if (defaultTheme == null) {
            defaultTheme = themeService.saveTheme(new Theme("Default", 0, "/images/Default.png", DEFAULT_THEME_FILE,null));
        }
        user.getThemes().add(defaultTheme);
        return userRepository.save(user);
    }

    /**
     * Creates and adds a reset password code/id to the user record in the {@link UserRepository}
     *
     * @param user the user record that will have a code added to
     */
    public void addResetPasswordCode(UserProfile user) {
        UUID resetCode = UUID.randomUUID();
        user.setResetPasswordCode(resetCode);
        userRepository.save(user);
    }

    /**
     * Uploads the profile pic for the given user, stores it on the external directory /tmp/uploads
     * Filepath is saved to users profile/ record in db/ If directory doesnt exist, its created
     *
     * @param user     to upload profile pic of
     * @param filePath string of where to upload image to
     * @throws IOException if file upload fails
     */
    public void uploadProfilePicToFileSystem(UserProfile user, String filePath) throws IOException {
        user.setProfilePicFilePath(filePath);
        userRepository.save(user);
    }

    /**
     * Determines which file path to fetch the user profile picture from.
     * Used by controllers that need to display the nav bar in order to add the
     * file path to the model attribute
     *
     * @param user the User
     * @return string path of the profile picture
     */
    public String getUserProfilePicPath(UserProfile user) {
        if (user == null) {
            return "/images/default_profile.png";
        }
        String userFilePath = user.getProfilePicFilePath();
        if (userFilePath != null) {
            String filePath = userFilePath.replace("\\", "/"); // normalise to /, e.g on linux rather than on \ windows
            return "/profilePic/" + filePath.substring(filePath.lastIndexOf("/") + 1);
        } else {
            return "/images/default_profile.png";
        }
    }

    /**
     * Updates users password by their id
     *
     * @param userId      the unique verification code linked to the user
     * @param newPassword the new password that the user has chosen
     */
    public void updateUserPasswordById(Long userId, String newPassword) {
        this.userRepository.updateUserPasswordById(userId, newPassword);
    }

    /**
     * This deletes user with the provided UUID from the temporary user table
     * this will be done when the delay time is reach
     *
     * @param uuid  uniqueCode the unique verification code linked to the user
     * @param delay {@link Duration} to wait before the user is deleted.
     */
    @Async
    public void scheduleDeletePasswordResetCode(UUID uuid, Duration delay) {
        scheduledExecutorService.schedule(() -> {
            UserProfile user = userRepository.findByResetCode(uuid).orElse(null);
            if (user != null) {
                user.setResetPasswordCode(null);
                userRepository.save(user);
            }
        }, delay.toMillis(), TimeUnit.MILLISECONDS);
    }

    /**
     * Checks to see if a user exist by that email, and if so, add the reset code to the user
     * and send the reset password link to that user's email
     *
     * @param email string email of the user whose password is to be reset
     */
    public void attemptResetPasswordLinkForUser(String email) {
        UserProfile user = userRepository.findByEmail(email).orElse(null);
        if (user != null) {
            this.addResetPasswordCode(user);
            this.sendPasswordReset(email, "Home Helper Password Reset");
        }
    }

    /**
     * Sends the registration email to the temporary user identified via their UUID.
     * Then schedule the deletion of the temporary user after the duration expires.
     *
     * @param email   the string email to send to
     * @param subject string subject of the email
     */
    @Async
    public void sendPasswordReset(String email, String subject) {
        UserProfile user = userRepository.findByEmail(email).orElse(null);
        if (user != null) {
            UUID resetCode = user.getResetPasswordCode();
            sendEmailService.sendHtmlEmail(email, subject, sendEmailService.createResetPasswordMessage(resetCode)).thenRun(() -> this.scheduleDeletePasswordResetCode(resetCode, Duration.ofMinutes(10)));
        }
    }

    /**
     * Sends the reset password html link via email to the provided user email
     *
     * @param email   the string email to send to
     * @param subject the
     */
    @Async
    public void sendPasswordResetConfirmation(String email, String subject) {
        sendEmailService.sendHtmlEmail(email, subject, sendEmailService.createResetPasswordConfirmationMessage());
    }

    /**
     * Encodes the plaintext password and updates the user password.
     * Send the confirmation email afterward.
     *
     * @param newPassword plaintext string new password
     * @param userId      the id of the user to update
     */
    public void updateUserPasswordAndSendEmail(String newPassword, Long userId) {
        String messageContent = "Your HomeHelper password has been updated successfully. If you did not request this change, please take immediate action to secure your account.";

        String encodedPassword = passwordEncoder.encode(newPassword);
        updateUserPasswordById(userId, encodedPassword);
        UserProfile user = getUserById(userId).orElse(null);
        if (user != null) {
            this.sendEmailService.sendEmail(user.getEmail(), "HomeHelper Password updated successfully!", messageContent);
        }
    }

    /**
     * Updates a user's password
     *
     * @param newPassword raw string version of the new password
     * @param user        the user whose update is being updated
     */
    public void updateUserPassword(String newPassword, UserProfile user) {
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    /**
     * Verifies the reset code is a valid UUID
     *
     * @param resetCode the token that will be concatenated to the end of the url to make it distinct and secure
     * @return boolean true/false depending on if it is valid or not
     */
    public boolean isValidUUID(String resetCode) {
        try {
            UUID.fromString(resetCode);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Increments User tickets by the given amount
     *
     * @param user            profile to increase tickets
     * @param numberOfTickets to give to user
     */
    @Transactional
    public void incrementTicketBalance(UserProfile user, int numberOfTickets) {
        user.setTicketBalance(user.getTicketBalance() + numberOfTickets);
        userRepository.save(user);
    }


    /**
     * Get the number of points required to reach the next level
     *
     * @param user the user we get the points and level from
     * @param pointsPerLevel the points required to level up between each level
     * @return points to the next level unless user level is at the max of 50
     * in which case it returns a string informing the user of this
     */
    public String getPointsToNextLevel(UserProfile user, int pointsPerLevel) {
        BigDecimal pointsInCurrentLevel = user.getPoints().remainder(BigDecimal.valueOf(pointsPerLevel));
        BigDecimal pointsToNextLevel = BigDecimal.valueOf(pointsPerLevel).subtract(pointsInCurrentLevel);
        return user.getLevel() < 50 ? pointsToNextLevel.toPlainString() : "You are at the maximum level.";
    }
}