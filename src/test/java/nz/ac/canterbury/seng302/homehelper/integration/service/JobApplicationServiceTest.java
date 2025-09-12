package nz.ac.canterbury.seng302.homehelper.integration.service;

import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.*;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class JobApplicationServiceTest {
    private static final String VALID_USER_PASSWORD = "Password123!";
    @Autowired
    JobApplicationRepository jobApplicationRepository;
    @Autowired
    JobPostingRepository jobPostingRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    JobRepository jobRepository;
    @Autowired
    RenovationService renovationService;
    @Autowired
    UserService userService;
    @Autowired
    JobService jobService;
    @Autowired
    private JobPostingService jobPostingService;
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private JobApplicationService jobApplicationService;
    @Autowired
    private RenovationRepository renovationRepository;
    private UserProfile currentUserProfile;

    public RenovationRecord saveRecord(UserProfile currentUserProfile) {
        RenovationRecord record1 = new
                RenovationRecord("Record1" + java.util.UUID.randomUUID(), "A record", currentUserProfile);
        renovationService.newRenovationRecord(record1);
        return record1;
    }


    public Job saveJob(RenovationRecord renovationRecord) {
        LocalDate today = LocalDate.now().minusDays(1L);
        return jobService.createJob("testJob", "description", new ArrayList<>(),
                String.valueOf(today), renovationRecord);
    }


    @BeforeEach
    void setup() {
        if (currentUserProfile != null &&
                currentUserProfile.getEmail() != null &&
                userRepository.findByEmail(currentUserProfile.getEmail()).isPresent()) {
            return;
        }

        String uniqueEmail = "renconallinttest+" + java.util.UUID.randomUUID() + "@gmail.com";
        currentUserProfile = userService.addUser(new UserProfile("Grey rat", "Lucy", uniqueEmail,
                VALID_USER_PASSWORD, BigDecimal.valueOf(50)));
        RenovationRecord renovationRecord = saveRecord(currentUserProfile);
        Job job = saveJob(renovationRecord);
        jobPostingService.createJobPosting(job, 1, BigDecimal.TEN);
        userService.updateUser(currentUserProfile);
        currentUserProfile = userService.getUserById(currentUserProfile.getUid()).orElse(null);
    }

    @Test
    void createApplication_persistsJobApplicationAndLinksEntities() {
        JobPosting postedJob = currentUserProfile.getRenovationRecords().getFirst().getJobs().getFirst().getJobPosting();
        Long applicationId = jobApplicationService.createApplication(
                postedJob.getAssociatedJob().getJobId(),
                "I am interested",
                currentUserProfile.getUid()
        );
        JobApplication application = jobApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new AssertionError("JobApplication was not saved"));
        assertEquals("I am interested", application.getApplicationMessage());
        assertEquals(currentUserProfile.getUid(), application.getUser().getUid());

        JobPosting refreshedPosting = jobPostingRepository.findById(postedJob.getJobPostingId())
                .orElseThrow(() -> new AssertionError("JobPosting not found"));

        assertTrue(
                refreshedPosting.getJobApplications().stream()
                        .anyMatch(apply -> apply.getJobApplicationId().equals(application.getJobApplicationId())),
                "JobPosting should contain the new application"
        );
    }

    @Test
    void createApplication_persistsJobApplicationAndError_JobNotFound() {
        long nonExistentJobPostingId = 9999L;
        Long userId = currentUserProfile.getUid();

        Exception exception = assertThrows(RuntimeException.class, () ->
                jobApplicationService.createApplication(nonExistentJobPostingId,
                        "I am interested", userId
                )
        );
        assertTrue(exception.getMessage().contains("JobPosting not found"));
    }

    @Test
    void createApplication_persistsJobApplicationAndError_UserNotFound() {
        JobPosting postedJob = currentUserProfile.getRenovationRecords().getFirst().getJobs().getFirst().getJobPosting();
        long nonExistentUserId = 9999L;
        Long jobPosted = postedJob.getJobPostingId();

        Exception exception = assertThrows(RuntimeException.class, () -> jobApplicationService.createApplication(
                        jobPosted,
                        "I am interested",
                        nonExistentUserId
                )
        );
        assertTrue(exception.getMessage().contains("User not found"));
    }

}
