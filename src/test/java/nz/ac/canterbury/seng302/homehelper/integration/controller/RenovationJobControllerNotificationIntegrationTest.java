package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationJobController;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.*;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.NotificationService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import nz.ac.canterbury.seng302.homehelper.websockets.JobNotifType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@Transactional
class RenovationJobControllerNotificationIntegrationTest {

    @Autowired
    private NotificationsRepository notificationRepository;
    @Autowired
    private JobApplicationRepository jobApplicationRepository;
    @Autowired
    private JobPostingRepository jobPostingRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RenovationJobController renovationJobController;
    @Autowired
    private JobPostingService jobPostingService;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private JobService jobService;
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private JobRepository jobRepository;

    @MockBean
    private SessionValidator sessionValidator;

    private MockMvc mockMvc;
    private UserProfile owner;
    private UserProfile applicant;
    private Long ownerId;
    private Long applicantId;
    private Long jobId;
    private Long jobPostingId;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationJobController).build();

        notificationRepository.deleteAll();
        jobApplicationRepository.deleteAll();
        jobPostingRepository.deleteAll();
        userRepository.deleteAll();

        owner = new UserProfile("Owner", "bob", "owner@gmail.com", "Password123!", BigDecimal.valueOf(50));
        applicant = new UserProfile("Applicant", "petunia", "applicant@gmail.com", "Password123!", BigDecimal.valueOf(50));
        userRepository.save(owner);
        userRepository.save(applicant);

        ownerId = owner.getUid();
        applicantId = applicant.getUid();

        RenovationRecord record = new RenovationRecord("reno", "descriptio", owner);
        renovationService.newRenovationRecord(record);

        Job job = new Job("Slay!", "slay job", LocalDate.now().plusDays(7), record);
        jobService.updateJob(job);
        jobId = job.getJobId();

        when(sessionValidator.isUserAuthenticated()).thenReturn(true);
    }

    protected void postJobAsOwner() throws Exception {
        when(sessionValidator.isUserLoggedIn(ownerId)).thenReturn(true);
        when(sessionValidator.doesUserOwnThisJob(ownerId, jobId)).thenReturn(true);
        when(sessionValidator.isUserLoggedIn(applicantId)).thenReturn(true);
        when(sessionValidator.doesUserOwnThisJob(applicantId, jobId)).thenReturn(false);

        mockMvc.perform(post("/job/post/{userId}/{jobId}/confirm", ownerId, jobId)
                        .with(csrf())
                        .sessionAttr("userId", ownerId)
                        .param("jobPoints", "10")
                        .param("numWorkers", "1")
                        .param("suburb", "sub")
                        .param("city", "burbia")
                        .param("jobDate", "31/12/2080"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + ownerId + "/job/" + jobId));

        jobPostingId = jobPostingService.getJobPostingByJobId(jobId).get().getJobPostingId();
    }

    protected void applicantAppliesSuccessfully() throws Exception {
        when(sessionValidator.isUserLoggedIn(applicantId)).thenReturn(true);
        when(sessionValidator.doesUserOwnThisJob(applicantId, jobId)).thenReturn(false);

        mockMvc.perform(post("/job/{jobId}/application/{userId}", jobId, applicantId)
                        .with(csrf())
                        .sessionAttr("userId", applicantId)
                        .param("messageApplication", "Please consider me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    protected Long latestApplicationIdFor(Long uid) {
        return jobApplicationRepository.findAll().stream()
                .filter(a -> a.getUser().getUid().equals(uid))
                .max(Comparator.comparing(JobApplication::getJobApplicationId))
                .map(JobApplication::getJobApplicationId).get();
    }

    @Test
    void ownerPostsJob_ApplicantApplies_ownerReceivesAppliedNotification() throws Exception {
        postJobAsOwner();
        applicantAppliesSuccessfully();

        var ownerNotifs = notificationService.getAllNotificationsByUserId(ownerId);
        assertTrue(ownerNotifs.stream().anyMatch(n ->
                n.getJobPosting() != null &&
                        n.getJobPosting().getJobPostingId().equals(jobPostingId) &&
                        n.getType() == JobNotifType.APPLIED &&
                        Objects.equals(n.getRecipient().getUid(), ownerId)
        ));
    }

    @Test
    void acceptApplicant_sendsAcceptedNotification_ApplicantRecieved() throws Exception {
        postJobAsOwner();
        applicantAppliesSuccessfully();

        when(sessionValidator.isUserLoggedIn(ownerId)).thenReturn(true);
        Long applicationId = latestApplicationIdFor(applicantId);

        mockMvc.perform(post("/job/{jobPostingId}/{ownerId}/accept/applicant/{applicantId}/{applicationId}",
                        jobPostingId, ownerId, applicantId, applicationId)
                        .with(csrf())
                        .with(user(owner.getEmail()).roles("USER")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + ownerId + "/job/" + jobId + "#viewApplicants"));

        List<Notification> applicantNotifs = notificationService.getAllNotificationsByUserId(applicantId);
        assertTrue(applicantNotifs.stream().anyMatch(n ->
                n.getJobPosting() != null &&
                        n.getJobPosting().getJobPostingId().equals(jobPostingId) &&
                        n.getType() == JobNotifType.ACCEPTED &&
                        Objects.equals(n.getRecipient().getUid(), applicantId)
        ));
    }
}
