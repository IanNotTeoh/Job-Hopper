package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.TempUserRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;


/**
 * Service class for TempUserService, defined by the @link{Service} annotation.
 * This class links automatically with @link{TempUserRepository},@link{UserRepository}, @link{PasswordEncoder},@{SendEmailService}, @link{ScheduledExecutorService} see the @link{Autowired} annotation below
 */
@Service
public class TempUserService {


    private final PasswordEncoder passwordEncoder;
    private final TempUserRepository tempUserRepository;
    private final UserRepository userRepository;
    private final SendEmailService sendEmailService;
    private final ScheduledExecutorService scheduledExecutorService;


    @Autowired
    public TempUserService(TempUserRepository tempUserRepository, UserRepository userRepository, PasswordEncoder passwordEncoder, SendEmailService sendEmailService, ScheduledExecutorService scheduledExecutorService) {
        this.tempUserRepository = tempUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.sendEmailService = sendEmailService;
        this.scheduledExecutorService = scheduledExecutorService;
    }

    public TempUser getTempUserByEmail(String email) {
        Optional<TempUser> tempUser = tempUserRepository.findByEmail(email);
        return tempUser.orElse(null);
    }

    /**
     * This makes the token of theuser with matching uid to be null
     * this function should only be use when the user has been confirm in the
     * singupCdoeController
     *
     * @param uuid uniqueCode the unique verification code linked to the user
     */
    public void deleteTempUserByUUID(UUID uuid) {
        TempUser tempUser = getTempUserByUniqueCode(uuid);
        UserProfile user = new UserProfile(tempUser.getFirstName(), tempUser.getLastName(), tempUser.getEmail(), tempUser.getPassword(), tempUser.getCreatedTimestamp());
        user.grantAuthority("ROLE_USER");
        this.tempUserRepository.deleteTempUserByUUID(uuid);
        this.userRepository.save(user);
    }

    /**
     * This deletes user with the provided UUID from teh temporary user table
     * this will be done when the delay time is reach
     *
     * @param uuid  uniqueCode the unique verification code linked to the user
     * @param delay {@link Duration} to wait before the user is deleted.
     */
    @Async
    public void scheduleDeleteUser(UUID uuid, Duration delay) {
        scheduledExecutorService.schedule(() -> {
            Optional<TempUser> user = tempUserRepository.findByUniqueCode(uuid);
            if (user.isPresent()) {
                tempUserRepository.deleteTempUserByUUID(uuid);
            }
        }, delay.toMillis(), TimeUnit.MILLISECONDS);
    }

    /**
     * Sends the registration email to the temporary user identified via their UUID.
     * Then schedule the deletion of the temporary user after the duration expires.
     *
     * @param email      the string email to send to
     * @param subject    string subject of the email
     * @param body       string body of the email
     * @param uuid       the UUID for the registration of the temporary user
     * @param expiryTime {@link Duration} till the UUID expires
     */
    @Async
    public void sendEmailRegistration(String email, String subject, String body, UUID uuid, Duration expiryTime) {
        sendEmailService.sendEmail(email, subject, body).thenRun(() -> scheduleDeleteUser(uuid, expiryTime));
    }


    /**
     * Retrieves a temporary user associated with the given unique code.
     * This code is generated and stored when the user registers,
     * and is sent to the user via email for verification purposes.
     *
     * @param uniqueCode uniqueCode the unique verification code linked to the user
     * @return TempUser is found, else null
     */
    public TempUser getTempUserByUniqueCode(UUID uniqueCode) {
        Optional<TempUser> tempUser = this.tempUserRepository.findByUniqueCode(uniqueCode);
        return tempUser.orElse(null);
    }


    /**
     * Adds a user to persistence, hashes and set the password and set the date of creation
     *
     * @param user object to persist
     * @return the saved user object
     */
    public TempUser addTempUser(TempUser user) throws IllegalArgumentException {
        String hashedPassword = passwordEncoder.encode(user.getPassword());
        UUID uuid = UUID.randomUUID();
        user.setUniqueCode(uuid);
        user.setPassword(hashedPassword);
        user.setCreatedTimestamp(LocalDateTime.now().toLocalDate());
        return tempUserRepository.save(user);
    }
}
