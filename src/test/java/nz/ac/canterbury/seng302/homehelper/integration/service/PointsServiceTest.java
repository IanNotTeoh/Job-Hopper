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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class PointsServiceTest {
    private static final BigDecimal POSITIVE_VALUE = BigDecimal.valueOf(6);
    private static final BigDecimal NEGATIVE_VALUE = BigDecimal.valueOf(-17);
    private static final BigDecimal MAX_POINTS = new BigDecimal("9223372036854775807");

    private final UserProfile userProfile = new UserProfile("Smith", "John", "john.smith@example.com", "Password123!", BigDecimal.ZERO);
    private final RenovationRecord renovationRecord = new RenovationRecord("Name", "Description", userProfile);
    private final Job testJob = new Job("test job", "desc", null, renovationRecord);
    private final UserProfile otherUser = new UserProfile("Greg", "Davies", "greg@taskmaster.com", "P4$$word", BigDecimal.valueOf(50));
    private final UserProfile otherUser2 = new UserProfile("John", "Michaels", "gm@gmg.com", "P4$$word", BigDecimal.valueOf(50));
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
    @Autowired
    private PointsTransactionService pointsTransactionService;

    @BeforeEach
    void setup() {
        userRepository.deleteAll();
        jobRepository.deleteAll();
        jobPostingRepository.deleteAll();
        renovationRepository.deleteAll();

        userService.addUser(userProfile);
        userProfile.setPoints(BigDecimal.valueOf(20));
        userService.updateUser(userProfile);

        renovationService.newRenovationRecord(renovationRecord);
        jobService.updateJob(testJob);
        jobPosting = jobPostingService.createJobPosting(testJob, 4, BigDecimal.TEN);
    }

    @Test
    void testChangingUserPoints_valueIsPositive_pointsChangePositivelyAsExpected() {
        Long userId = userProfile.getUid();
        pointsService.changeUserPoints(userId, POSITIVE_VALUE);

        Optional<UserProfile> user = userRepository.findById(userId);
        Assertions.assertFalse(user.isEmpty());
        Assertions.assertEquals(BigDecimal.valueOf(26).setScale(4, RoundingMode.UNNECESSARY), user.get().getPoints());
    }

    @Test
    void testChangingUserPoints_valueIsNegative_pointsChangeNegativelyAsExpected() {
        Long userId = userProfile.getUid();
        pointsService.changeUserPoints(userId, NEGATIVE_VALUE);

        Optional<UserProfile> user = userRepository.findById(userId);
        Assertions.assertFalse(user.isEmpty());
        Assertions.assertEquals(BigDecimal.valueOf(3).setScale(4, RoundingMode.UNNECESSARY), user.get().getPoints());
    }

    @Test
    void testChangingUserPoints_valueIsZero_pointsDontChange() {
        Long userId = userProfile.getUid();
        pointsService.changeUserPoints(userId, BigDecimal.ZERO);

        Optional<UserProfile> user = userRepository.findById(userId);
        Assertions.assertFalse(user.isEmpty());
        Assertions.assertEquals(BigDecimal.valueOf(20).setScale(4, RoundingMode.UNNECESSARY), user.get().getPoints());
    }

    @Test
    void testCompletionDistributingPoints_postingIsValidAndCompleted_workersReceivePoints() {
        UserProfile savedOther = userService.addUser(otherUser);
        Assertions.assertEquals(BigDecimal.valueOf(50), savedOther.getPoints());

        List<UserProfile> workerList = new ArrayList<>();
        workerList.add(savedOther);

        jobPosting.setJobWorkers(workerList);
        jobPosting.getAssociatedJob().setCompleted(true);
        jobService.updateJob(jobPosting.getAssociatedJob());
        jobPostingService.updateJobPosting(jobPosting);

        pointsService.distributePointsAndTicketOnJobCompletion(jobPosting.getJobPostingId());

        Assertions.assertNotNull(userService.getUserById(savedOther.getUid()));
        Assertions.assertEquals(BigDecimal.valueOf(60).setScale(4, RoundingMode.UNNECESSARY), userService.getUserById(savedOther.getUid()).get().getPoints());
    }

    @Test
    void testCompletionDistributingPoints_postingIsNotCompleted_pointsNotDistributed() {
        UserProfile savedOther = userService.addUser(otherUser);
        Assertions.assertEquals(BigDecimal.valueOf(50), savedOther.getPoints());

        List<UserProfile> workerList = new ArrayList<>();
        workerList.add(savedOther);

        jobPosting.setJobWorkers(workerList);
        jobPostingService.updateJobPosting(jobPosting);

        pointsService.distributePointsAndTicketOnJobCompletion(jobPosting.getJobPostingId());

        Assertions.assertFalse(userService.getUserById(savedOther.getUid()).isEmpty());
        Assertions.assertEquals(BigDecimal.valueOf(50).setScale(4, RoundingMode.UNNECESSARY), userService.getUserById(savedOther.getUid()).get().getPoints());
    }

    @Test
    void testCompletionDistributingPoints_postingHasTooManyWorkers_pointsSetToZero() {
        UserProfile savedOther = userService.addUser(otherUser);
        UserProfile savedOther2 = userService.addUser(otherUser2);
        Assertions.assertEquals(BigDecimal.valueOf(50), savedOther.getPoints());
        Assertions.assertEquals(BigDecimal.valueOf(50), savedOther2.getPoints());

        List<UserProfile> workerList = new ArrayList<>();
        workerList.add(savedOther);
        workerList.add(savedOther2);

        jobPosting.setJobWorkers(workerList);
        jobPostingService.updateJobPosting(jobPosting);

        pointsService.distributePointsAndTicketOnJobCompletion(jobPosting.getJobPostingId());

        Assertions.assertFalse(userService.getUserById(savedOther.getUid()).isEmpty());
        Assertions.assertEquals(BigDecimal.valueOf(50).setScale(4, RoundingMode.UNNECESSARY), userService.getUserById(savedOther.getUid()).get().getPoints());

        Assertions.assertFalse(userService.getUserById(savedOther2.getUid()).isEmpty());
        Assertions.assertEquals(BigDecimal.valueOf(50).setScale(4, RoundingMode.UNNECESSARY), userService.getUserById(savedOther2.getUid()).get().getPoints());
    }

    @Test
    void testCompletionDistributingPoints_partialFill_refundsUnusedPointsToOwner() {
        Long ownerId = userProfile.getUid();
        Assertions.assertEquals(BigDecimal.valueOf(20).setScale(4, RoundingMode.UNNECESSARY), userService.getUserById(ownerId).get().getPoints());

        UserProfile savedOther = userService.addUser(otherUser);
        UserProfile savedOther2 = userService.addUser(otherUser2);

        jobPosting.setJobWorkers(List.of(savedOther, savedOther2));
        jobPosting.getAssociatedJob().setCompleted(true);
        jobService.updateJob(jobPosting.getAssociatedJob());
        jobPostingService.updateJobPosting(jobPosting);
        Assertions.assertEquals(0, userService.getUserById(savedOther.getUid()).get().getTicketBalance());
        Assertions.assertEquals(0, userService.getUserById(savedOther2.getUid()).get().getTicketBalance());

        pointsService.distributePointsAndTicketOnJobCompletion(jobPosting.getJobPostingId());

        Assertions.assertEquals(BigDecimal.valueOf(40).setScale(4, RoundingMode.UNNECESSARY), userService.getUserById(ownerId).get().getPoints());
        Assertions.assertEquals(1, userService.getUserById(otherUser.getUid()).get().getTicketBalance());
        Assertions.assertEquals(1, userService.getUserById(otherUser2.getUid()).get().getTicketBalance());
    }

    @Test
    void testCompletionDistributingPoints_fullFill_refundsUnusedPointsToOwner() {
        Long ownerId = userProfile.getUid();
        Assertions.assertEquals(BigDecimal.valueOf(20).setScale(4, RoundingMode.UNNECESSARY), userService.getUserById(ownerId).get().getPoints());

        UserProfile savedOther = userService.addUser(otherUser);
        UserProfile savedOther2 = userService.addUser(otherUser2);
        jobPosting.setRequestedPeople(2);

        jobPosting.setJobWorkers(List.of(savedOther, savedOther2));
        jobPosting.getAssociatedJob().setCompleted(true);
        jobService.updateJob(jobPosting.getAssociatedJob());
        jobPostingService.updateJobPosting(jobPosting);

        pointsService.distributePointsAndTicketOnJobCompletion(jobPosting.getJobPostingId());

        Assertions.assertEquals(BigDecimal.valueOf(20).setScale(4, RoundingMode.UNNECESSARY),
                userService.getUserById(ownerId).get().getPoints());
    }

    @Test
    void testChangePoints_positiveValue_increasesUserLevel() {
        Long userId = userProfile.getUid();
        pointsService.changeUserPoints(userId, BigDecimal.valueOf(25000));

        Optional<UserProfile> user = userRepository.findById(userId);
        Assertions.assertFalse(user.isEmpty());
        Assertions.assertEquals(25, user.get().getLevel());
    }

    @Test
    void testChangePoints_negativeValue_decreasesUserLevel() {
        Long userId = userProfile.getUid();

        UserProfile dbUser = userRepository.findById(userId).orElseThrow();
        dbUser.setPoints(BigDecimal.valueOf(50000));
        pointsTransactionService.updateUserLevel(dbUser, dbUser.getPoints());
        userService.updateUser(dbUser);
        Assertions.assertEquals(50, dbUser.getLevel());

        pointsService.changeUserPoints(userId, BigDecimal.valueOf(-25000));

        Optional<UserProfile> user = userRepository.findById(userId);
        Assertions.assertFalse(user.isEmpty());
        Assertions.assertEquals(25, user.get().getLevel());
    }


    @Test
    void TestPointOverflow_NoTraffic_PointsSetToLongMax() throws Exception {
        Long userId = userProfile.getUid();
        pointsService.changeUserPoints(userId, MAX_POINTS);

        Optional<UserProfile> user = userRepository.findById(userId);
        Assertions.assertFalse(user.isEmpty());
        Assertions.assertEquals(0, user.get().getPoints().compareTo(MAX_POINTS));
    }

    @Test
    void TestPointsBelowZero_NoTraffic_PointsSetToZero() throws Exception {
        UserProfile userToTest = userRepository.findById(userProfile.getUid()).orElseThrow();
        userToTest.setPoints(BigDecimal.valueOf(50));
        userRepository.save(userToTest);
        pointsService.changeUserPoints(userToTest.getUid(), BigDecimal.valueOf(-100));
        UserProfile finalUser = userRepository.findById(userToTest.getUid()).orElseThrow();
        Assertions.assertEquals(0, finalUser.getPoints().compareTo(BigDecimal.ZERO));
    }
}
