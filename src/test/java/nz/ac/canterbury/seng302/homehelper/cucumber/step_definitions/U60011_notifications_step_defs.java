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
    @When("I post the job")
    public void iPostTheJob() throws Exception {
        cucumberTestContext.ownerId =  cucumberTestContext.currentUser.getUid();
        Long jobId   = cucumberTestContext.currentJob.getJobId();

        when(sessionValidator.isUserLoggedIn(cucumberTestContext.ownerId)).thenReturn(true);
        when(sessionValidator.doesUserOwnThisJob(cucumberTestContext.ownerId, jobId)).thenReturn(true);

        // later ensure applicant is not recognised as owner
        when(sessionValidator.isUserLoggedIn(cucumberTestContext.otherUser.getUid())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisJob(
                cucumberTestContext.otherUser.getUid(), jobId)).thenReturn(false);

        assertEquals(0, subscriptionService.getAllSubscriptionsByUserId(cucumberTestContext.ownerId).size());

        cucumberTestContext.currentMvcResult =
                cucumberTestContext.mockMvc.perform(
                                post("/job/post/{userId}/{jobId}/confirm", cucumberTestContext.ownerId, jobId)
                                        .with(csrf())
                                        .sessionAttr("userId", cucumberTestContext.ownerId) // since validator checks session attributes
                                        .param("jobPoints", "10")
                                        .param("numWorkers", "1")
                                        .param("suburb", "sub")
                                        .param("city", "burb")
                        )
                        .andExpect(status().is3xxRedirection())
                        .andExpect(redirectedUrl("/renovation/" + cucumberTestContext.ownerId + "/job/" + jobId))
                        .andReturn();

        Long jobPostingId = jobPostingService.getJobPostingByJobId(jobId).get().getJobPostingId();
        cucumberTestContext.postedJob = jobPostingService.getJobPostingById(jobPostingId).get();
        assertTrue(subscriptionService.getSubscriptionByUserIdAndJobPostingId(cucumberTestContext.ownerId, jobPostingId).isPresent());
    }

    @And("an applicant has applied for the job")
    public void anApplicantHasAppliedForTheJob() throws Exception {
        Long jobId       = cucumberTestContext.currentJob.getJobId();
        cucumberTestContext.applicantId = cucumberTestContext.otherUser.getUid();

        when(sessionValidator.isUserLoggedIn(cucumberTestContext.applicantId)).thenReturn(true);
        when(sessionValidator.doesUserOwnThisJob(cucumberTestContext.applicantId, jobId)).thenReturn(false);

        cucumberTestContext.mockMvc.perform(
                        post("/job/{jobId}/application/{userId}", jobId, cucumberTestContext.applicantId)
                                .with(csrf())
                                .with(user(cucumberTestContext.otherUser.getEmail()).roles("USER"))
                                .sessionAttr("userId", cucumberTestContext.applicantId)
                                .param("messageApplication", "I have applied for your job"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Then("the owner receives a notification of the application")
    public void theOwnerReceivesANotificationOfTheApplication() {
        Long jobPostingId = cucumberTestContext.postedJob.getJobPostingId();
        List<Notification> ownerNotifs = notificationService.getAllNotificationsByUserId(cucumberTestContext.ownerId);

        boolean hasExpectedNotif = ownerNotifs.stream().anyMatch(n ->
                n.getJobPosting() != null &&
                        n.getJobPosting().getJobPostingId().equals(jobPostingId) &&
                        n.getType() == Notification.NotificationType.APPLIED &&
                        Objects.equals(n.getRecipient().getUid(), cucumberTestContext.ownerId)
        );
        assertTrue(hasExpectedNotif);
    }

    @And("the applicant is subscribed to the job")
    public void theApplicantIsSubscribedToTheJob() {
        Long jobPostingId = cucumberTestContext.postedJob.getJobPostingId();
        assertTrue(subscriptionService.getSubscriptionByUserIdAndJobPostingId(cucumberTestContext.applicantId, jobPostingId).isPresent());
    }

    @And("the owner accepts the applicant for the job")
    public void theOwnerAcceptsTheApplicantForTheJob() throws Exception {
        Long jobId = cucumberTestContext.currentJob.getJobId();
        Long jobPostingId = cucumberTestContext.postedJob.getJobPostingId();
        Long applicationId = latestApplicationIdForOtherUserFromRepo();

        when(sessionValidator.isUserLoggedIn(cucumberTestContext.ownerId)).thenReturn(true);

        cucumberTestContext.mockMvc.perform(
                        post("/job/{jobPostingId}/{ownerId}/accept/applicant/{applicantId}/{applicationId}",
                                jobPostingId, cucumberTestContext.ownerId, cucumberTestContext.applicantId, applicationId)
                                .with(csrf())
                                .with(user(cucumberTestContext.currentUser.getEmail()).roles("USER")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + cucumberTestContext.ownerId
                        + "/job/" + jobId + "#viewApplicants"));
    }

    @Then("the applicant receives a notification telling them they got accepted")
    public void theApplicantReceivesANotificationTellingThemTheyGotAccepted() {
        Long jobPostingId = cucumberTestContext.postedJob.getJobPostingId();
        List<Notification> applicantNotifs = notificationService.getAllNotificationsByUserId(cucumberTestContext.applicantId);

        boolean hasExpectedNotif = applicantNotifs.stream().anyMatch(n ->
                n.getJobPosting() != null &&
                        n.getJobPosting().getJobPostingId().equals(jobPostingId) &&
                        n.getType() == Notification.NotificationType.ACCEPTED &&
                        Objects.equals(n.getRecipient().getUid(), cucumberTestContext.applicantId)
        );
        assertTrue(hasExpectedNotif);
    }

    @When("the owner rejects the applicant for the job")
    public void theOwnerRejectsTheApplicantForTheJob() throws Exception {
        Long jobId = cucumberTestContext.currentJob.getJobId();
        Long jobPostingId = cucumberTestContext.postedJob.getJobPostingId();
        Long applicationId = latestApplicationIdForOtherUserFromRepo();

        when(sessionValidator.isUserLoggedIn(cucumberTestContext.ownerId)).thenReturn(true);

        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(
                        post("/job/{jobPostingId}/{ownerId}/reject/applicant/{applicationId}",
                                jobPostingId, cucumberTestContext.ownerId, applicationId)
                                .with(csrf())
                                .with(user(cucumberTestContext.currentUser.getEmail()).roles("USER")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + cucumberTestContext.ownerId
                        + "/job/" + jobId + "#viewApplicants"))
                .andReturn();
    }

    @And("the applicant receives a notification telling them they got rejected")
    public void theApplicantReceivesANotificationTellingThemTheyGotRejected() {
        Long jobPostingId = cucumberTestContext.postedJob.getJobPostingId();
        List<Notification> applicantNotifs = notificationService.getAllNotificationsByUserId(cucumberTestContext.applicantId);

        boolean hasExpectedNotif = applicantNotifs.stream().anyMatch(n ->
                n.getJobPosting() != null &&
                        n.getJobPosting().getJobPostingId().equals(jobPostingId) &&
                        n.getType() == Notification.NotificationType.REJECTED &&
                        Objects.equals(n.getRecipient().getUid(), cucumberTestContext.applicantId)
        );
        assertTrue(hasExpectedNotif);
    }

    @And("the applicant is no longer subscribed to the job posting")
    public void theApplicantIsNoLongerSubscribedToTheJobPosting() {
        Long jobPostingId = cucumberTestContext.postedJob.getJobPostingId();
        assertTrue(subscriptionService.getSubscriptionByUserIdAndJobPostingId(cucumberTestContext.applicantId, jobPostingId).isEmpty());
    }

    /**
     * Helper function to retrieve applicationId for applicant
     */
    private Long latestApplicationIdForOtherUserFromRepo() {
        return jobApplicationRepository.findAll().stream()
                .filter(a -> a.getUser().getUid().equals(cucumberTestContext.applicantId))
                .findFirst()
                .map(JobApplication::getJobApplicationId)
                .orElseThrow(() -> new AssertionError("Couldn't find application id for applicant"));
    }
}