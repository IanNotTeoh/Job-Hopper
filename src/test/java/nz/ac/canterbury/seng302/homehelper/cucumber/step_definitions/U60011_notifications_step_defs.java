package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.*;
import nz.ac.canterbury.seng302.homehelper.service.JobApplicationService;
import nz.ac.canterbury.seng302.homehelper.service.NotificationService;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.SubscriptionService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U60011_notifications_step_defs {
    @Autowired
    private SessionValidator sessionValidator;
    @Autowired
    private CucumberTestContext cucumberTestContext;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private NotificationsRepository notificationRepository;
    @Autowired
    private SubscriptionRepository subscriptionRepository;
    @Autowired
    private JobApplicationRepository jobApplicationRepository;
    @Autowired
    private JobPostingRepository jobPostingRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private NotificationService notificationService;
    private Notification testNotification;
    @Autowired
    private UserService userService;
    @Autowired
    private JobApplicationService jobApplicationService;

    @Autowired
    private JobPostingService jobPostingService;
    @Autowired
    private SubscriptionService subscriptionService;

    @Before("@notifications")
    public void setupMockMvc() {
        notificationRepository.deleteAll();
        subscriptionRepository.deleteAll();
        List<JobPosting> postings = jobPostingRepository.findAll();
        for (JobPosting posting : postings) {
            posting.setJobApplications(new ArrayList<>());
            jobPostingRepository.save(posting);
        }
        jobApplicationRepository.deleteAll();

        cucumberTestContext.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserAuthenticated()).thenReturn(true);
    }

    @After("@notifications")
    public void cleanupRepositories() {
        notificationRepository.deleteAll();
        subscriptionRepository.deleteAll();

        List<JobPosting> postings = jobPostingRepository.findAll();
        for (JobPosting posting : postings) {
            posting.setJobApplications(new ArrayList<>());
            jobPostingRepository.save(posting);
        }
        jobApplicationRepository.deleteAll();
    }

    // AC2
    @When("I click the bell icon in the navigation bar")
    public void i_click_the_bell_icon_in_the_navigation_bar() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(get("/notifications")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
    }

    // AC2
    @Then("I am taken to a dedicated notification page.")
    public void i_am_taken_to_a_dedicated_notification_page() {
        ModelAndView modelMap = Objects.requireNonNull(cucumberTestContext.currentMvcResult.getModelAndView());
        assertNotNull(modelMap);
        assertEquals("notifications.html", modelMap.getViewName());
    }

    // AC3, AC4, AC7
    @Given("I have notifications")
    public void i_have_notifications() {
        String notificationMessage = "Here is a notification message";
        LocalDateTime notificationDate = LocalDateTime.now();
        UserProfile recipient = cucumberTestContext.currentUser;
        UserProfile sender = cucumberTestContext.otherUser;
        JobPosting jobPosting = cucumberTestContext.postedJob;
        Notification newNotification = new Notification(notificationMessage, notificationDate, jobPosting, recipient, sender, Notification.NotificationType.APPLIED);
        testNotification = notificationRepository.save(newNotification);
        assertTrue(notificationService.getNotificationById(newNotification.getNotificationId()).isPresent());
    }

    // AC3, AC4, AC7
    @When("I am on the notifications page")
    public void i_am_on_the_notifications_page() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(get("/notifications")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
    }

    // AC3
    @Then("I can see a list of all of my notifications")
    public void i_can_see_a_list_of_all_of_my_notifications() {
        ModelAndView modelAndView = cucumberTestContext.currentMvcResult.getModelAndView();
        assertNotNull(modelAndView);
        assertEquals("notifications.html", modelAndView.getViewName());
        assertNotNull(modelAndView.getModel().get("notificationsToday"));
    }

    // AC4
    @Then("A notification includes job image, job title, notification date and the notification message")
    public void a_notification_includes_job_image_job_title_notification_date_and_the_notification_message() {
        ModelAndView modelAndView = cucumberTestContext.currentMvcResult.getModelAndView();
        assertNotNull(modelAndView);
        assertEquals("notifications.html", modelAndView.getViewName());

        List<Notification> modelNotifications = (List<Notification>) modelAndView.getModel().get("notificationsToday");
        Assertions.assertFalse(modelNotifications.isEmpty());
        Notification modelNotification = modelNotifications.get(0);

        Assertions.assertEquals(testNotification.getJobPosting().getAssociatedJob().getName(), modelNotification.getJobPosting().getAssociatedJob().getName());
        Assertions.assertEquals(testNotification.getDate().toLocalDate(), modelNotification.getDate().toLocalDate());
        Assertions.assertEquals(testNotification.getMessage(), modelNotification.getMessage());
    }

    // AC7
    @Then("I see my notifications grouped under clear labels such as \"Today\", \"Yesterday\" or \"Older\"")
    public void i_see_my_notifications_grouped_under_clear_labels() throws Exception {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertTrue(content.contains("Today"));
        assertTrue(content.contains("Yesterday"));
        assertTrue(content.contains("Older"));
    }

    // AC8
    @And("I post the job")
    public void iPostTheJob() throws Exception {
        Long ownerId = cucumberTestContext.currentUser.getUid();
        Long jobId   = cucumberTestContext.currentJob.getJobId();

        when(sessionValidator.isUserLoggedIn(ownerId)).thenReturn(true);
        when(sessionValidator.doesUserOwnThisJob(ownerId, jobId)).thenReturn(true);

        // later ensure applicant is not recognised as owner
        when(sessionValidator.isUserLoggedIn(cucumberTestContext.otherUser.getUid())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisJob(
                cucumberTestContext.otherUser.getUid(), jobId)).thenReturn(false);

        cucumberTestContext.currentMvcResult =
                cucumberTestContext.mockMvc.perform(
                                post("/job/post/{userId}/{jobId}/confirm", ownerId, jobId)
                                        .with(csrf())
                                        .sessionAttr("userId", ownerId) // since validator checks session attributes
                                        .param("jobPoints", "10")
                                        .param("numWorkers", "1")
                                        .param("suburb", "sub")
                                        .param("city", "burb")
                        )
                        .andExpect(status().is3xxRedirection())
                        .andExpect(redirectedUrl("/renovation/" + ownerId + "/job/" + jobId))
                        .andReturn();

        var subs = subscriptionService.getAllSubscriptionsByUserId(ownerId);
        assertEquals(1, subs.size(), "Owner should gain a subscription on posting");
        assertTrue(subs.stream().anyMatch(s ->
                s.getJobPosting().getAssociatedJob().getJobId().equals(jobId)));
    }

    @And("an applicant has applied for the job")
    public void anApplicantHasAppliedForTheJob() throws Exception {
        Long jobId       = cucumberTestContext.currentJob.getJobId();
        Long applicantId = cucumberTestContext.otherUser.getUid();

        // Controller “login” checks
        when(sessionValidator.isUserLoggedIn(applicantId)).thenReturn(true);
        when(sessionValidator.doesUserOwnThisJob(applicantId, jobId)).thenReturn(false);

        cucumberTestContext.mockMvc.perform(
                        post("/job/{jobId}/application/{userId}", jobId, applicantId)
                                .with(csrf())
                                .with(user(cucumberTestContext.otherUser.getEmail()).roles("USER"))
                                .sessionAttr("userId", applicantId)
                                .param("messageApplication", "I have applied for your job"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Assert existence via repository (don’t rely on the association)
        boolean hasApp = jobApplicationRepository.findAll().stream()
                .anyMatch(a -> a.getUser().getUid().equals(applicantId));
        assertTrue(hasApp, "Expected an application from the other user");
    }


    @Then("the owner receives a notification of the application")
    public void theOwnerReceivesANotificationOfTheApplication() {
        var ownerId = cucumberTestContext.currentUser.getUid();
        var ownerNotifs = notificationService.getAllNotificationsByUserId(ownerId);
        assertFalse(ownerNotifs.isEmpty());
    }

    @And("the applicant is subscribed to the job")
    public void theApplicantIsSubscribedToTheJob() {
        var subs = subscriptionService.getAllSubscriptionsByUserId(cucumberTestContext.otherUser.getUid());
        assertFalse(subs.isEmpty());
    }



    @When("the owner accepts the applicant for the job")
    public void theOwnerAcceptsTheApplicantForTheJob() throws Exception {
        Long ownerId      = cucumberTestContext.currentUser.getUid();
        Long jobPostingId = cucumberTestContext.postedJob.getJobPostingId();
        Long applicantId  = cucumberTestContext.otherUser.getUid();
        Long applicationId = latestApplicationIdForOtherUserFromRepo();

        // refresh so we see the application just created
        cucumberTestContext.postedJob = jobPostingService
                .getJobPostingById(jobPostingId)
                .orElseThrow();


        when(sessionValidator.isUserLoggedIn(ownerId)).thenReturn(true);

        cucumberTestContext.mockMvc.perform(
                        post("/job/{jobPostingId}/{ownerId}/accept/applicant/{applicantId}/{applicationId}",
                                jobPostingId, ownerId, applicantId, applicationId)
                                .with(csrf())
                                .with(user(cucumberTestContext.currentUser.getEmail()).roles("USER")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + ownerId + "/job/" + cucumberTestContext.currentJob.getJobId()));
    }


    @Then("the applicant receives a notification telling them they got accepted")
    public void theApplicantReceivesANotificationTellingThemTheyGotAccepted() {
        Long applicantId = cucumberTestContext.otherUser.getUid();
        Long jobId       = cucumberTestContext.currentJob.getJobId();

        var notifs = notificationService.getAllNotificationsByUserId(applicantId);
        assertTrue(
                notifs.stream().anyMatch(n ->
                        n.getJobPosting().getAssociatedJob().getJobId().equals(jobId)
                                && n.getType() == Notification.NotificationType.ACCEPTED),
                "Applicant should have an ACCEPTED notification for this job");
    }

    @When("the owner rejects the applicant for the job")
    public void theOwnerRejectsTheApplicantForTheJob() throws Exception {
        Long ownerId      = cucumberTestContext.currentUser.getUid();
        Long jobPostingId = cucumberTestContext.postedJob.getJobPostingId();
        Long applicantId  = cucumberTestContext.otherUser.getUid();
        Long applicationId = latestApplicationIdForOtherUserFromRepo();


        when(sessionValidator.isUserLoggedIn(ownerId)).thenReturn(true);

        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(
                        post("/job/{jobPostingId}/{ownerId}/reject/applicant/{applicationId}",
                                jobPostingId, ownerId, applicationId)
                                .with(csrf())
                                .with(user(cucumberTestContext.currentUser.getEmail()).roles("USER"))
                )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + ownerId + "/job/" + cucumberTestContext.currentJob.getJobId()))
                .andReturn();
    }




    @Then("the applicant receives a notification telling them they got rejected")
    public void theApplicantReceivesANotificationTellingThemTheyGotRejected() {
        Long applicantId = cucumberTestContext.otherUser.getUid();
        Long jobId       = cucumberTestContext.currentJob.getJobId();

        var notifs = notificationService.getAllNotificationsByUserId(applicantId);
        assertTrue(
                notifs.stream().anyMatch(n ->
                        n.getJobPosting().getAssociatedJob().getJobId().equals(jobId)
                                && n.getType() == Notification.NotificationType.REJECTED),
                "Applicant should have a REJECTED notification for this job");
    }

    @And("the applicant is no longer subscribed to the job posting")
    public void theApplicantIsNoLongerSubscribedToTheJobPosting() {
        Long applicantId = cucumberTestContext.otherUser.getUid();
        Long jobId       = cucumberTestContext.currentJob.getJobId();

        var subs = subscriptionService.getAllSubscriptionsByUserId(applicantId);
        assertTrue(subs.stream().noneMatch(s ->
                        s.getJobPosting().getAssociatedJob().getJobId().equals(jobId)),
                "Applicant should not be subscribed after rejection");
    }

    private Long latestApplicationIdForOtherUserFromRepo() {
        Long applicantId = cucumberTestContext.otherUser.getUid();
        return jobApplicationRepository.findAll().stream()
                .filter(a -> a.getUser().getUid().equals(applicantId))
                .map(JobApplication::getJobApplicationId)
                .max(Long::compareTo)
                .orElseThrow(() -> new AssertionError("No application found for other user"));
    }

}