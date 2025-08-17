package nz.ac.canterbury.seng302.homehelper.integration.controller;


import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.JobApplicationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.SendEmailService;
import nz.ac.canterbury.seng302.homehelper.service.SubscriptionService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RenovationJobControllerApplicantAcceptRejectTest {

    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Grey rat", "Lucy", "lucygreyrat@gmail.com", validUserPassword, 50L);
    private final RenovationRecord renovationRecord = new RenovationRecord("Name", "Description", validUser);
    private final Job testJob = new Job("test job", "desc", null, renovationRecord);
    private final JobPosting jobPosting = new JobPosting(testJob, 1, 1);
    private final UserProfile otherUser = new UserProfile("Greg", "Davies", "greg@taskmaster.com", validUserPassword, 50L);
    private final JobApplication jobApplication = new JobApplication(otherUser, "will you accept me? (to be your stalker)", jobPosting);

    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private JobPostingRepository jobPostingRepository;

    @Autowired
    private JobApplicationRepository jobApplicationRepository;

    @Autowired
    private RenovationService renovationService;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockBean
    private JavaMailSender javaMailSender;

    @MockBean
    private SendEmailService sendEmailService;

    @MockBean
    private SubscriptionService subscriptionService;

    @Autowired
    private JobService jobService;
    @Autowired
    private SessionValidator sessionValidator;


    private void saveUser(UserProfile user) {
        userRepository.save(user);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));
    }


    @BeforeEach
    void instantiateData() {
        saveUser(validUser);
        userRepository.save(otherUser);
        renovationRecord.setUserProfile(otherUser);
        renovationService.newRenovationRecord(renovationRecord);
        testJob.setLocation(new Location("default suburb", "default city"));
        jobRepository.save(testJob);

        List<JobApplication> applications = List.of(jobApplication);
        jobPosting.setJobApplications(applications);
        jobPostingRepository.save(jobPosting);

        when(subscriptionService.getSubscriptionByUserIdAndJobPostingId(anyLong(), anyLong()))
                .thenReturn(Optional.of(new Subscription("stub", jobPosting, otherUser)));
    }

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void testApplicantAccepted_ValidNumberOfWorkers_RedirectToJobPostingAndApplicationRemovedAndApplicantAddedToWorkers() throws Exception {

        Assertions.assertTrue(jobApplicationRepository.findById(jobApplication.getJobApplicationId()).isPresent());
        mockMvc.perform(post("/job/{jobPostingId}/{ownerId}/accept/applicant/{applicantId}/{applicationId}",
                        jobPosting.getJobPostingId(), validUser.getUid(), otherUser.getUid(),
                        jobApplication.getJobApplicationId()))
                .andExpect(status().isFound())
                .andExpect(view().name("redirect:/renovation/" + validUser.getUid() + "/job/" +
                        jobPosting.getAssociatedJob().getJobId() + "#viewApplicants"));
        JobPosting appliedJobPosting = jobPostingRepository.findById(jobPosting.getJobPostingId()).orElse(null);
        Assertions.assertNotNull(appliedJobPosting);
        Assertions.assertEquals(appliedJobPosting.getJobWorkers().getFirst().getUid(), otherUser.getUid());
        Assertions.assertTrue(jobApplicationRepository.findAll().isEmpty());
    }

    @Test
    void testApplicantRejected_ValidNumberOfWorkers_RedirectToJobPostingAndApplicationRemoved() throws Exception {
        Assertions.assertTrue(jobApplicationRepository.findById(jobApplication.getJobApplicationId()).isPresent());
        mockMvc.perform(post("/job/{jobPostingId}/{ownerId}/reject/applicant/{applicationId}",
                        jobPosting.getJobPostingId(), validUser.getUid(), jobApplication.getJobApplicationId()))
                .andExpect(status().isFound())
                .andExpect(view().name("redirect:/renovation/" + validUser.getUid() + "/job/" +
                        jobPosting.getAssociatedJob().getJobId() + "#viewApplicants" ));
        Assertions.assertTrue(jobApplicationRepository.findAll().isEmpty());
    }

    @Test
    void testApplicantRejected_InvalidNumberOfWorkers_RedirectToJobPosting() throws Exception {
        UserProfile worker = new UserProfile("First", "Last", "email@example.com", "Password123!", 50L);
        worker = userRepository.save(worker);
        jobPosting.setJobWorkers(List.of(worker));
        jobPostingRepository.save(jobPosting);

        Assertions.assertTrue(jobApplicationRepository.findById(jobApplication.getJobApplicationId()).isPresent());
        mockMvc.perform(post("/job/{jobPostingId}/{ownerId}/accept/applicant/{applicantId}/{applicationId}",
                        jobPosting.getJobPostingId(), validUser.getUid(), otherUser.getUid(),
                        jobApplication.getJobApplicationId()))
                .andExpect(status().isFound())
                .andExpect(view().name("redirect:/renovation/" + validUser.getUid() + "/job/" +
                        jobPosting.getAssociatedJob().getJobId() + "#viewApplicants"));
        Assertions.assertEquals(1, jobApplicationRepository.findAll().size());
    }

    @Test
    void testApplicantAccepted_JobNowFull_RedirectToJobDetailsUnacceptedApplicantsRemoved() throws Exception {
        UserProfile worker = new UserProfile("First", "Last", "email@example.com", "Password123!", 50L);
        worker = userRepository.save(worker);
        JobApplication newApplication = new JobApplication(worker, "message", jobPosting);
        List<JobApplication> applications = new ArrayList<>();
        applications.add(newApplication);
        jobPosting.setJobApplications(applications);
        jobPostingRepository.save(jobPosting);
        jobPosting.setRequestedPeople(1);
        mockMvc.perform(post("/job/{jobPostingId}/{ownerId}/accept/applicant/{applicantId}/{applicationId}",
                        jobPosting.getJobPostingId(), validUser.getUid(), worker.getUid(),
                        newApplication.getJobApplicationId()))
                .andExpect(status().isFound())
                .andExpect(view().name("redirect:/renovation/" + validUser.getUid() + "/job/" +
                        jobPosting.getAssociatedJob().getJobId() + "#viewApplicants"));

        JobPosting updatedJobPosting = jobPostingRepository.findById(jobPosting.getJobPostingId()).orElseThrow();
        Assertions.assertEquals(0, updatedJobPosting.getJobApplications().size());
        Assertions.assertEquals(1, updatedJobPosting.getJobWorkers().size());
    }

    @Test
    void testApplicantAccepted_ValidNumberOfWorkers_RedirectToJobPostingAndNeededWorkersDecreasesByOne() throws Exception {
        UserProfile worker = new UserProfile("First", "Last", "email@example.com", "Password123!", 50L);
        worker = userRepository.save(worker);
        int workersNeededBefore = jobPosting.getRequestedPeople() - jobPosting.getJobWorkers().size();
        jobPosting.setJobWorkers(List.of(worker));
        jobPostingRepository.save(jobPosting);
        mockMvc.perform(post("/job/{jobPostingId}/{ownerId}/accept/applicant/{applicantId}/{applicationId}",
                        jobPosting.getJobPostingId(), validUser.getUid(), otherUser.getUid(),
                        jobApplication.getJobApplicationId()))
                .andExpect(status().isFound())
                .andExpect(view().name("redirect:/renovation/" + validUser.getUid() + "/job/" +
                        jobPosting.getAssociatedJob().getJobId() + "#viewApplicants"));
        JobPosting updatedPosting = jobPostingRepository.findById(jobPosting.getJobPostingId()).orElseThrow();
        int workersNeededAfter = updatedPosting.getRequestedPeople() - updatedPosting.getJobWorkers().size();
        Assertions.assertEquals(workersNeededAfter, workersNeededBefore - 1);
    }


}
