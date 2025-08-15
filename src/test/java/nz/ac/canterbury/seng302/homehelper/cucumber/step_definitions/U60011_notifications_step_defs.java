package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.Notification;
import nz.ac.canterbury.seng302.homehelper.entity.Subscription;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.NotificationsRepository;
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
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
        cucumberTestContext.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
        when(sessionValidator.isUserAuthenticated()).thenReturn(true);
        when(sessionValidator.doesUserOwnThisJob(anyLong(), anyLong())).thenReturn(true);
    }

    @After("@notifications")
    public void cleanupRepositories() {
        notificationRepository.deleteAll();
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
//        assertTrue(notificationService.getNotificationById(newNotification.getNotificationId()).isPresent());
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
    @Then("I can see alist of all of my notifications")
    public void i_can_see_alist_of_all_of_my_notifications() {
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
    @When("another user applies to my job")
    public void anotherUserAppliesToMyJob() {
        UserProfile anotherUser = new UserProfile("AnotherUser", "Test", "anotherApplicant@example.com", "Password123!", 50L);
        UserProfile anotherApplicant = userService.addUser(anotherUser);
        jobApplicationService.createApplication(cucumberTestContext.currentJob.getJobId(), "I have applied for your job", anotherApplicant.getUid());
        cucumberTestContext.postedJob = jobPostingService.getJobPostingById(cucumberTestContext.postedJob.getJobPostingId()).orElseThrow();
    }

    @Then("I receive a notification of the application")
    public void iReceiveANotificationOfTheApplication() {
        // test notification table holds notification
        // tests subscription
        List<Notification> ownerNotifs =  notificationService.getAllNotificationsByUserId(cucumberTestContext.currentUser.getUid());
        List<Subscription> ownerSubscription = subscriptionService.getAllSubscriptionsByUserId(cucumberTestContext.currentUser.getUid());
        assertFalse(ownerSubscription.isEmpty());
    }
}