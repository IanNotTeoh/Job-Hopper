package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.entity.Theme;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.LocationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TempUserRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static nz.ac.canterbury.seng302.homehelper.utility.ThemeFileNames.DEFAULT_THEME_FILE;

/**
 * Service class for TempUserService, defined by the @link{Service} annotation.
 * This class links automatically with @link{TempUserRepository},@link{UserRepository}, @link{PasswordEncoder},@{SendEmailService}, @link{ScheduledExecutorService} see the @link{Autowired} annotation below
 */
@Service
public class TempUserService {
    private final PasswordEncoder passwordEncoder;
    private final TempUserRepository tempUserRepository;
    private final LocationRepository locationRepository;
    private final UserRepository userRepository;
    private final ThemeService themeService;
    private final SendEmailService sendEmailService;
    private final ScheduledExecutorService scheduledExecutorService;
    private final Integer UNIQUE_CODE_MAX = 900000;
    private final Integer UNIQUE_CODE_MIN = 1000000;
    Logger logger = LoggerFactory.getLogger(TempUserService.class);

    @Autowired
    public TempUserService(TempUserRepository tempUserRepository, ThemeService themeService, UserRepository userRepository, PasswordEncoder passwordEncoder, SendEmailService sendEmailService, ScheduledExecutorService scheduledExecutorService, LocationRepository locationRepository) {
        this.tempUserRepository = tempUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.sendEmailService = sendEmailService;
        this.scheduledExecutorService = scheduledExecutorService;
        this.locationRepository = locationRepository;
        this.themeService = themeService;
    }

    public TempUser getTempUserByEmail(String email) {
        Optional<TempUser> tempUser = tempUserRepository.findByEmail(email);
        return tempUser.orElse(null);
    }

    /**
     * This function is called by the /POST signUpCode request to authenticate a temp user.
     * The temp user is deleted and moved to the UserProfile table instead.
     * <br>
     * Additionally, the newly moved UserProfile is linked to the location
     *
     * @param uniqueCode the unique verification code linked to the user
     */
    @Transactional
    public void authenticateTestUserByUniqueCode(Integer uniqueCode) {
        TempUser tempUser = getTempUserWithLocation(uniqueCode);
        UserProfile user = new UserProfile(tempUser.getFirstName(), tempUser.getLastName(), tempUser.getEmail(), tempUser.getPassword(), tempUser.getCreatedDate(), tempUser.getPoints());
        user.grantAuthority("ROLE_USER");
        if (tempUser.getLocation() != null) {
            user.setLocation(tempUser.getLocation());
        }
        this.tempUserRepository.deleteTempUserByUniqueCode(uniqueCode);
        Theme defaultTheme = themeService.getThemeByName("Default").orElse(null);
        if (defaultTheme == null) {
            defaultTheme = themeService.saveTheme(new Theme("Default", 0, "/images/Default.png", DEFAULT_THEME_FILE, null));
        }
        user.getThemes().add(defaultTheme);
        userRepository.save(user);
    }

    /**
     * Gets the temp user with location not lazily loaded
     *
     * @param uniqueCode unique code for temp user
     * @return TempUser
     */
    public TempUser getTempUserWithLocation(Integer uniqueCode) {
        return tempUserRepository.findByUniqueCodeWithLocation(uniqueCode).orElse(null);
    }

    /**
     * This schedules the call to deleteTempUser when the delay time is reach.
     *
     * @param uniqueCode the unique verification code linked to the user
     * @param delay      {@link Duration} to wait before the user is deleted.
     */
    @Async
    public void scheduleDeleteUser(Integer uniqueCode, Duration delay) {
        logger.info("Scheduling to delete temp user {}", uniqueCode);
        scheduledExecutorService.schedule(() -> deleteTempUser(uniqueCode), delay.toMillis(), TimeUnit.MILLISECONDS);
    }

    /**
     * This deletes user with the provided UUID from teh temporary user table
     * this will be done when the delay time is reach. It also deletes that temp user's
     * location.
     *
     * @param uniqueCode the unique verification code linked to the user
     */
    public void deleteTempUser(Integer uniqueCode) {
        logger.info("Deleting temp user " + uniqueCode);
        Optional<TempUser> user = tempUserRepository.findByUniqueCode(uniqueCode);
        if (user.isPresent()) {
            tempUserRepository.deleteTempUserByUniqueCode(uniqueCode);
            locationRepository.deleteById(user.get().getLocation().getId());
        }
        logger.info("Deleted temp user " + uniqueCode);
    }

    /**
     * Sends the registration email to the temporary user identified via their UUID.
     * Then schedule the deletion of the temporary user after the duration expires.
     *
     * @param email      the string email to send to
     * @param uniqueCode the unique code for the registration of the temporary user
     * @param expiryTime {@link Duration} till the UUID expires
     */
    @Async
    public void sendEmailRegistration(String email, Integer uniqueCode, Duration expiryTime) {
        String subject = "Home Helper Registration confirmation code";
        String messageContent = "Thank you for registering with Home Helper!\n\nHere is your confirmation code:\n" + uniqueCode + "\n\n if you didn’t register, ignore this email, and your account will be deleted in 10 minutes.";

        sendEmailService.sendEmail(email, subject, messageContent).thenRun(() -> this.scheduleDeleteUser(uniqueCode, expiryTime));
    }


    /**
     * deletes users that have existed for over 10 minutes every minute
     */
    @Scheduled(fixedRate = 60000)
    public void deleteExceededExistencePeriodUsers() {
        for (TempUser tempUser : tempUserRepository.findAll()) {
            if (Duration.between(tempUser.getCreationTimeStamp(), LocalDateTime.now()).toMinutes() > 10) {
                tempUserRepository.deleteTempUserByUniqueCode(tempUser.getUniqueCode());
            }
        }
    }


    /**
     * Retrieves a temporary user associated with the given unique code.
     * This code is generated and stored when the user registers,
     * and is sent to the user via email for verification purposes.
     *
     * @param uniqueCode uniqueCode the unique verification code linked to the user
     * @return TempUser is found, else null
     */
    public TempUser getTempUserByUniqueCode(Integer uniqueCode) {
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
        Integer signupcode = createUniqueSignupCode();
        user.setUniqueCode(signupcode);
        user.setPassword(hashedPassword);
        user.setCreatedDate(LocalDate.now());
        user.setCreationTimeStamp(LocalDateTime.now());
        return tempUserRepository.save(user);
    }

    /**
     * Generates a unique 6-digit signup code that is not already assigned to an existing temp user.
     * This method generates a random 6 digit number, checks the database to ensure that the generated code is unique,
     * and repeats until a unique code is found.
     *
     * @return a unique 6-digit unique signup code
     */
    public int createUniqueSignupCode() {
        Random random = new Random();
        int signupCode;
        Optional<TempUser> userWithExisingCode;
        do {
            signupCode = random.nextInt(UNIQUE_CODE_MAX) + UNIQUE_CODE_MIN;
            userWithExisingCode = tempUserRepository.findByUniqueCode(signupCode);
        } while (userWithExisingCode.isPresent());
        return signupCode;
    }
}
