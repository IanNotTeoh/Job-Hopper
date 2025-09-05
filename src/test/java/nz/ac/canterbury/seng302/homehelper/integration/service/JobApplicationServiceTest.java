package nz.ac.canterbury.seng302.homehelper.integration.service;

import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.*;
import nz.ac.canterbury.seng302.homehelper.service.JobApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class JobApplicationServiceTest {
    @Autowired
    JobApplicationRepository jobApplicationRepository;
    @Autowired
    JobPostingRepository jobPostingRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    JobRepository jobRepository;
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private JobApplicationService jobApplicationService;
    @Autowired
    private RenovationRepository renovationRepository;


    private UserProfile userProfile;
    private RenovationRecord renovationRecord;
    private Job postableJob1;
    private JobPosting postedJob;

    @BeforeEach
    void setup() {
        userProfile = userRepository.save(
                new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", "Password123!", BigDecimal.valueOf(50))
        );
        renovationRecord = new RenovationRecord("Kitchen Upgrade", "New cabinets", userProfile);
        renovationRecord = renovationRepository.save(renovationRecord);
        LocalDate today = LocalDate.now().minusDays(1L);
        postableJob1 = new Job("testJob", "description", today, renovationRecord);
        postableJob1 = jobRepository.save(postableJob1);
        postedJob = new JobPosting();
        postedJob.setAssociatedJob(postableJob1);
        postedJob.setRequestedPeople(1);
        postedJob.setPointValue(BigDecimal.TEN);
        postedJob = jobPostingRepository.save(postedJob);
    }

    @Test
    void createApplication_persistsJobApplicationAndLinksEntities() {
        Long applicationId = jobApplicationService.createApplication(
                postedJob.getJobPostingId(),
                "I am interested",
                userProfile.getUid()
        );
        JobApplication application = jobApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new AssertionError("JobApplication was not saved"));
        assertEquals("I am interested", application.getApplicationMessage());
        assertEquals(userProfile.getUid(), application.getUser().getUid());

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
        Long nonExistentJobPostingId = 9999L;
        Long userId = userProfile.getUid();

        Exception exception = assertThrows(RuntimeException.class, () ->
                jobApplicationService.createApplication(nonExistentJobPostingId,
                        "I am interested", userId
                )
        );
        assertTrue(exception.getMessage().contains("JobPosting not found"));
    }

    @Test
    void createApplication_persistsJobApplicationAndError_UserNotFound() {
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
