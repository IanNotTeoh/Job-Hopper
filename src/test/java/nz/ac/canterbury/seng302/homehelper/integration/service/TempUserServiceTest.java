package nz.ac.canterbury.seng302.homehelper.integration.service;

import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.TempUserRepository;
import nz.ac.canterbury.seng302.homehelper.service.LocationService;
import nz.ac.canterbury.seng302.homehelper.service.TempUserService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.awaitility.Awaitility.await;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@TestInstance(TestInstance.Lifecycle.PER_CLASS) // this is so it uses a single instance of the test class for all tests.
public class TempUserServiceTest {              // needed because we are using scheduled tasks.
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private final TempUserService tempUserService;
    @Autowired
    private final UserService userService;
    @Autowired
    private final LocationService locationService;
    @Autowired
    private TempUserRepository tempUserRepository;
    private Integer tempUserUniqueCode;
    private Long locationId;
    private final TempUser tempUser = new TempUser("Sammy", "", "sammy@gmail.com", "Password1!");
    private final Location location = new Location("Street1", "Suburb1", " City 1", "1011", "NZ");

    @Autowired
    public TempUserServiceTest(TempUserService tempUserService, UserService userService, LocationService locationService) {
        this.tempUserService = tempUserService;
        this.userService = userService;
        this.locationService = locationService;
    }

    @BeforeEach
    void setUpTempUser() {
        Location location = new Location("Street1", "Suburb1", " City 1", "1011", "NZ");
        locationService.addLocation(location);
        locationId = location.getId();
        tempUser.setLocation(location);
        tempUserUniqueCode = tempUserService.addTempUser(tempUser).getUniqueCode();
    }

    @Test
    void ScheduledTempUserDeletion_TimeExceeded_TempUserDeleted() {
        Duration delay = Duration.ofSeconds(2);
        Assertions.assertNotNull(tempUserService.getTempUserByUniqueCode(tempUserUniqueCode));
        tempUserService.scheduleDeleteUser(tempUserUniqueCode, delay);
        await()
                .atMost(Duration.ofSeconds(5))
                .pollInterval(Duration.ofMillis(500))
                .until(() -> tempUserService.getTempUserByUniqueCode(tempUserUniqueCode) == null);
    }

    @Test
    void MovingTempUserToUser_TimeNotExceeded_TempUserDeletedAndMovedToUser() {
        Assertions.assertNotNull(tempUserService.getTempUserByUniqueCode(tempUserUniqueCode));
        tempUserService.authenticateTestUserByUniqueCode(tempUserUniqueCode);
        Assertions.assertNull(tempUserService.getTempUserByUniqueCode(tempUserUniqueCode));

        UserProfile newlyAddedUser = userService.getUserByEmail(tempUser.getEmail()).orElse(null);

        Assertions.assertNotNull(newlyAddedUser);
        Assertions.assertEquals(newlyAddedUser.getFirstName(), tempUser.getFirstName());
        Assertions.assertEquals(newlyAddedUser.getLastName(), tempUser.getLastName());
        Assertions.assertEquals(tempUser.getPassword(), newlyAddedUser.getPassword());
        Assertions.assertEquals(tempUser.getCreatedDate(), newlyAddedUser.getCreatedTimestamp());
    }

    @Test
    void DeletingExpiredTempUser_TempUserHasLocation_LocationAlsoDeleted() {
        Assertions.assertNotNull(tempUserService.getTempUserByUniqueCode(tempUserUniqueCode).getLocation());

        tempUserService.deleteTempUser(tempUserUniqueCode);
        Assertions.assertNull(tempUserService.getTempUserByUniqueCode(tempUserUniqueCode));
        Assertions.assertNull(locationService.getLocationById(locationId));
    }

    @Test
    void MovingTempUserToUser_TempUserHasLocation_UserNowHasLocation() {
        Assertions.assertNotNull(tempUserService.getTempUserByUniqueCode(tempUserUniqueCode).getLocation());
        tempUserService.authenticateTestUserByUniqueCode(tempUserUniqueCode);

        UserProfile newlyAddedUser = userService.getUserByEmail(tempUser.getEmail()).orElse(null);

        Assertions.assertNotNull(newlyAddedUser);
        Assertions.assertEquals(newlyAddedUser.getLocation().getId(), locationId);
        Assertions.assertEquals(newlyAddedUser.getFirstName(), tempUser.getFirstName());
        Assertions.assertEquals(newlyAddedUser.getLastName(), tempUser.getLastName());
        Assertions.assertEquals(tempUser.getPassword(), newlyAddedUser.getPassword());
        Assertions.assertEquals(tempUser.getCreatedDate(), newlyAddedUser.getCreatedTimestamp());
    }

    @Test
    void DeletingExpiredTempUser_TimeExceeded_TempUserDeleted() {
        tempUser.setCreationTimeStamp(LocalDateTime.now().minusMinutes(11));
        tempUserRepository.save(tempUser);

        tempUserService.deleteExceededExistencePeriodUsers();

        Assertions.assertTrue(tempUserRepository.findAll().isEmpty());
    }

    @Test
    void KeepTempUser_TimeNotExceeded_TempUserRemains() {
        tempUser.setCreationTimeStamp(LocalDateTime.now().minusMinutes(4));
        tempUserRepository.save(tempUser);

        tempUserService.deleteExceededExistencePeriodUsers();

        Assertions.assertFalse(tempUserRepository.findAll().isEmpty());
    }
}
