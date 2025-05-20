package nz.ac.canterbury.seng302.homehelper.configuration;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Loads default test data when the application starts.
 * The component is only enabled when the 'load.test.data' property is set to true.
 * Intended for local dev environments
 */
@Component
@ConditionalOnProperty(name = "load.test.data", havingValue = "true", matchIfMissing = false)
public class TestDataLoader {

    Logger logger = LoggerFactory.getLogger(TestDataLoader.class);
    /**
     * Flag to determine whether to load test data with default=false
     */
    @Value("${load.test.data:false}")
    private boolean loadTestData;
    @Autowired
    private UserService userService;
    @Autowired
    private RenovationService renovationService;

    /**
     * Executes test data loading logic after the application context is initialized.
     */
    @PostConstruct
    public void init() {
        if (!loadTestData) {
            return;
        }

        createTestUsers();
        createTestRenovations();
    }

    /**
     * Method registers the following default users, for testing purposes
     */
    private void createTestUsers() {
        List<UserProfile> usersToAdd = new ArrayList<>();
        usersToAdd.add(new UserProfile("Mr Test", "Smith", "testemail@gmail.com", "1234Test!"));
        usersToAdd.add(new UserProfile("HomeHelper", "", "homehelper942@gmail.com", "HomeHelper123!"));
        usersToAdd.add(new UserProfile("John", "", "john@example.com", "P4$$word"));
        usersToAdd.add(new UserProfile("Jane", "", "jane@example.com", "P4$$word"));
        usersToAdd.add(new UserProfile("Mr Renovation", "Record", "testrecords@gmail.com", "1234Test!"));
        for (UserProfile user : usersToAdd) {
            user.grantAuthority("ROLE_USER");
            if (userService.getUserByEmail(user.getEmail()).isEmpty()) {
                logger.info("Adding intital user: " + user.getEmail());
                userService.addUser(user);
            } else {
                logger.info("Initial user " + user.getEmail() + " already exists");
            }
        }

    }

    /**
     * Creates sample renovation records for a predefined test user.
     */
    private void createTestRenovations() {
        Optional<UserProfile> testRecordsUser = userService.getUserByEmail("testrecords@gmail.com");

        if (testRecordsUser.isPresent()) {
            UserProfile recordsUser = testRecordsUser.get();
            List<RenovationRecord> renovations = new ArrayList<>();
            renovations.add(new RenovationRecord("Bedroom Glowup", "Replace the lampshade and paint the walls", recordsUser));
            renovations.add(new RenovationRecord("Kitchen Upgrade", "Remove ugly bench, get new sink", recordsUser));
            renovations.add(new RenovationRecord("Bathroom removal", "Remove the bathroom, not needed!", recordsUser));
            renovations.add(new RenovationRecord("Garden Improvements", "Plant flowers, dig out a pool", recordsUser));
            renovations.add(new RenovationRecord("Lounge Makeover", "Get rid of ugly wall, get new furniture", recordsUser));
            for (int i = 0; i<=40; i++){
                renovations.add(new RenovationRecord("Test Record " + i, "Test Description " + i, recordsUser));
            }
            for (RenovationRecord record : renovations) {
                if (renovationService.getRenovationRecord(record.getName(), testRecordsUser.get().getUid().intValue()) == null) {
                    List<Object> roomName = new ArrayList<>();
                    roomName.add("room 1");
                    roomName.add("room 2");
                    roomName.add("room 3");
                    List<Room> roomList = renovationService.createRooms(roomName, record);
                    record.setRoomsList(roomList);
                    renovationService.newRenovationRecord(record);
                    renovationService.newRooms(roomList);
                    logger.info("Added test renovation: " + record.getName() + " for " + record.getUserProfile().getEmail());
                } else {
                    logger.info("Renovation {} already exist for user", record.getName(), testRecordsUser.get().getEmail());
                }
            }
        }
    }
}

