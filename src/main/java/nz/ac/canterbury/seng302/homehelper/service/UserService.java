package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.h2.engine.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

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

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<UserProfile> getUserByEmail(String email) {
        return this.userRepository.findByEmail(email);
    }

    /**
     * Retrieves a user associated with the given unique code.
     * This code is generated and stored when the user registers,
     * and is sent to the user via email for verification purposes.
     *
     * @param uniqueCode uniqueCode the unique verification code linked to the user
     * @return an {@code Optional<UserProfile>} containing the user if found, otherwise empty
     */
    public Optional<UserProfile> getUserByUniqueCode(UUID uniqueCode) {
        return this.userRepository.findByUniqueCode(uniqueCode);
    }

    /**
     * This makes hte token of theuser with matching uid to be null
     * this function should only be use when the user has been confirm in the
     * singupCdoeController
     *
     * @param uid uniqueCode the unique verification code linked to the user
     */
    public void clearUniqueCode(Long uid) {
        this.userRepository.clearUniqueCode(uid);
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
        this.userRepository.updateUserProfileById(firstName, lastName, email, id);
    }

    public Optional<UserProfile> getUserById(Long id) {
        return this.userRepository.findById(id);
    }


    public Optional<UserProfile> getUserByResetCode(UUID resetCode) {
        return this.userRepository.findByResetCode(resetCode);
    }


    /**
     * Adds a user to persistence, hashes and set the password and set the date of creation
     *
     * @param user object to persist
     * @return the saved user object
     */
    public UserProfile addUser(UserProfile user) throws IllegalArgumentException {
        String hashedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(hashedPassword);
        user.setCreatedTimestamp(LocalDateTime.now().toLocalDate());
        UUID uuid = UUID.randomUUID();
        user.setUniqueCode(uuid);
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
     * @param user to upload profile pic of
     * @param filePath string of where to upload image to
     * @return filepath of where pic was saved
     * @throws IOException if file upload fails
     */
    public String uploadProfilePicToFileSystem(UserProfile user, String filePath) throws IOException {
        user.setProfilePicFilePath(filePath);
        userRepository.save(user);
        return null;
    }

    /**
     * Retrieves the profile picture name from a filepath
     * the replace method overrides windows storage method of \ forward slashes
     * rather than / forward slashes on linux
     *
     * @param filePath containing the profile pic name
     * @return string of the profile pic name
     */
    public String getProfilePicFileName(String filePath) {
        filePath = filePath.replace("\\", "/"); // normalise to /, e.g on linux rather than on \ windows
        return filePath.substring(filePath.lastIndexOf("/") + 1);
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
        String userFilePath = user.getProfilePicFilePath();
        if (userFilePath != null) {
            return "/profilePic/" + getProfilePicFileName(userFilePath);
        } else {
            return "/css/images/default_profile.png";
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
}
