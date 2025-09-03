package nz.ac.canterbury.seng302.homehelper.integration.service;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class PointsServiceTest {
    private static final long POSITIVE_VALUE = 6L;
    private static final long NEGATIVE_VALUE = -17L;
    private final UserProfile userProfile = new UserProfile("Smith", "John", "john.smith@example.com", "Password123!", 0L);
    private final RenovationRecord renovationRecord = new RenovationRecord("Name", "Description", userProfile);
    private final Job testJob = new Job("test job", "desc", null, renovationRecord);
    private final UserProfile otherUser = new UserProfile("Greg", "Davies", "greg@taskmaster.com", "P4$$word", 50L);
    private final UserProfile otherUser2 = new UserProfile("John", "Michaels", "gm@gmg.com", "P4$$word", 50L);
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RenovationRepository renovationRepository;
    @Autowired
    private JobRepository jobRepository;
    @Autowired
    private JobPostingRepository jobPostingRepository;
    @Autowired
    private JobService jobService;
    @Autowired
    private UserService userService;
    @Autowired
    private PointsService pointsService;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private JobPostingService jobPostingService;
    private JobPosting jobPosting;

    @BeforeEach
    void setup() {
        userRepository.deleteAll();
        jobRepository.deleteAll();
        jobPostingRepository.deleteAll();
        renovationRepository.deleteAll();

        userService.addUser(userProfile);
        userProfile.setPoints(20L);
        userService.updateUser(userProfile);

        renovationService.newRenovationRecord(renovationRecord);
        jobService.updateJob(testJob);
        jobPosting = jobPostingService.createJobPosting(testJob, 4, 10);
    }

    @Test
    void testChangingUserPoints_valueIsPositive_pointsChangePositivelyAsExpected() {
        Long userId = userProfile.getUid();
        pointsService.changeUserPoints(userId, POSITIVE_VALUE);

        Optional<UserProfile> user = userRepository.findById(userId);
        Assertions.assertFalse(user.isEmpty());
        Assertions.assertEquals(26L, user.get().getPoints());
    }

    @Test
    void testChangingUserPoints_valueIsNegative_pointsChangeNegativelyAsExpected() {
        Long userId = userProfile.getUid();
        pointsService.changeUserPoints(userId, NEGATIVE_VALUE);

        Optional<UserProfile> user = userRepository.findById(userId);
        Assertions.assertFalse(user.isEmpty());
        Assertions.assertEquals(3L, user.get().getPoints());
    }

    @Test
    void testChangingUserPoints_valueIsZero_pointsDontChange() {
        Long userId = userProfile.getUid();
        pointsService.changeUserPoints(userId, 0L);

        Optional<UserProfile> user = userRepository.findById(userId);
        Assertions.assertFalse(user.isEmpty());
        Assertions.assertEquals(20L, user.get().getPoints());
    }

    @Test
    void testCompletionDistributingPoints_postingIsValidAndCompleted_workersReceivePoints() {
        UserProfile savedOther = userService.addUser(otherUser);
        Assertions.assertEquals(50L, savedOther.getPoints());

        List<UserProfile> workerList = new ArrayList<>();
        workerList.add(savedOther);

        jobPosting.setJobWorkers(workerList);
        jobPosting.getAssociatedJob().setCompleted(true);
        jobService.updateJob(jobPosting.getAssociatedJob());
        jobPostingService.updateJobPosting(jobPosting);

        pointsService.distributePointsAndTicketOnJobCompletion(jobPosting.getJobPostingId());

        Assertions.assertNotNull(userService.getUserById(savedOther.getUid()));
        Assertions.assertEquals(60L, userService.getUserById(savedOther.getUid()).get().getPoints());
    }

    @Test
    void testCompletionDistributingPoints_postingIsNotCompleted_pointsNotDistributed() {
        UserProfile savedOther = userService.addUser(otherUser);
        Assertions.assertEquals(50L, savedOther.getPoints());

        List<UserProfile> workerList = new ArrayList<>();
        workerList.add(savedOther);

        jobPosting.setJobWorkers(workerList);
        jobPostingService.updateJobPosting(jobPosting);

        pointsService.distributePointsAndTicketOnJobCompletion(jobPosting.getJobPostingId());

        Assertions.assertFalse(userService.getUserById(savedOther.getUid()).isEmpty());
        Assertions.assertEquals(50L, userService.getUserById(savedOther.getUid()).get().getPoints());
    }

    @Test
    void testCompletionDistributingPoints_postingHasTooManyWorkers_pointsSetToZero() {
        UserProfile savedOther = userService.addUser(otherUser);
        UserProfile savedOther2 = userService.addUser(otherUser2);
        Assertions.assertEquals(50L, savedOther.getPoints());
        Assertions.assertEquals(50L, savedOther2.getPoints());

        List<UserProfile> workerList = new ArrayList<>();
        workerList.add(savedOther);
        workerList.add(savedOther2);

        jobPosting.setJobWorkers(workerList);
        jobPostingService.updateJobPosting(jobPosting);

        pointsService.distributePointsAndTicketOnJobCompletion(jobPosting.getJobPostingId());

        Assertions.assertFalse(userService.getUserById(savedOther.getUid()).isEmpty());
        Assertions.assertEquals(50L, userService.getUserById(savedOther.getUid()).get().getPoints());

        Assertions.assertFalse(userService.getUserById(savedOther2.getUid()).isEmpty());
        Assertions.assertEquals(50L, userService.getUserById(savedOther2.getUid()).get().getPoints());
    }

    @Test
    void testCompletionDistributingPoints_partialFill_refundsUnusedPointsToOwner() {
        Long ownerId = userProfile.getUid();
        Assertions.assertEquals(20L, userService.getUserById(ownerId).get().getPoints());

        UserProfile savedOther = userService.addUser(otherUser);
        UserProfile savedOther2 = userService.addUser(otherUser2);

        jobPosting.setJobWorkers(List.of(savedOther, savedOther2));
        jobPosting.getAssociatedJob().setCompleted(true);
        jobService.updateJob(jobPosting.getAssociatedJob());
        jobPostingService.updateJobPosting(jobPosting);
        Assertions.assertEquals(0, userService.getUserById(savedOther.getUid()).get().getTicketBalance());
        Assertions.assertEquals(0, userService.getUserById(savedOther2.getUid()).get().getTicketBalance());

        pointsService.distributePointsAndTicketOnJobCompletion(jobPosting.getJobPostingId());

        Assertions.assertEquals(40L, userService.getUserById(ownerId).get().getPoints());
        Assertions.assertEquals(1, userService.getUserById(otherUser.getUid()).get().getTicketBalance());
        Assertions.assertEquals(1, userService.getUserById(otherUser2.getUid()).get().getTicketBalance());
    }

    @Test
    void testCompletionDistributingPoints_fullFill_refundsUnusedPointsToOwner() {
        Long ownerId = userProfile.getUid();
        Assertions.assertEquals(20L, userService.getUserById(ownerId).get().getPoints());

        UserProfile savedOther = userService.addUser(otherUser);
        UserProfile savedOther2 = userService.addUser(otherUser2);
        jobPosting.setRequestedPeople(2);

        jobPosting.setJobWorkers(List.of(savedOther, savedOther2));
        jobPosting.getAssociatedJob().setCompleted(true);
        jobService.updateJob(jobPosting.getAssociatedJob());
        jobPostingService.updateJobPosting(jobPosting);

        pointsService.distributePointsAndTicketOnJobCompletion(jobPosting.getJobPostingId());

        Assertions.assertEquals(20L,
                userService.getUserById(ownerId).get().getPoints());
    }

    @Test
    void TestPointOverflow_NoTraffic_PointsSetToLongMax() throws Exception {
        Long userId = userProfile.getUid();
        pointsService.changeUserPoints(userId, Long.MAX_VALUE);

        Optional<UserProfile> user = userRepository.findById(userId);
        Assertions.assertFalse(user.isEmpty());
        Assertions.assertEquals(Long.MAX_VALUE, user.get().getPoints());
    }

    @Test
    void TestPointsBelowZero_NoTraffic_PointsSetToZero() throws Exception {
        UserProfile userToTest = userRepository.findById(userProfile.getUid()).orElseThrow();
        userToTest.setPoints(50L);
        userRepository.save(userToTest);
        pointsService.changeUserPoints(userToTest.getUid(), -100L);
        UserProfile finalUser = userRepository.findById(userToTest.getUid()).orElseThrow();
        Assertions.assertEquals(0L, finalUser.getPoints());
    }
}
