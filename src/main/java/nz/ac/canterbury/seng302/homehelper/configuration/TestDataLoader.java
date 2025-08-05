package nz.ac.canterbury.seng302.homehelper.configuration;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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
    @Autowired
    private JobService jobService;
    @Autowired
    private JobPostingService jobPostingService;

    /**
     * Executes test data loading logic after the application context is initialized.
     */
    @PostConstruct
    public void init() {
        if (!loadTestData) {
            return;
        }
        createTestUsers();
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
                userService.updateUser(user);
            }
        }
        if (renovationService.getRenovationRecord("renovation", usersToAdd.get(4).getUid().intValue()) != null) {
            RenovationRecord createdRecord = new RenovationRecord("renovation", "i need to get some work done", usersToAdd.get(4));
            renovationService.addRenovationRecord(createdRecord);
            for (int i = 0; i < 100; i++) {
                Job jobAdded = new Job("job" + i, "this is a job" + i + "yep",
                        LocalDate.now().plusDays(1), createdRecord);
                jobService.updateJob(jobAdded);
                jobPostingService.createJobPosting(jobAdded, 2, 3);
            }
        }
    }
}

