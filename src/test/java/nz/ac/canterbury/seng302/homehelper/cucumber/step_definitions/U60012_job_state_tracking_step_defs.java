package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.service.*;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.ModelMap;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.ModelAndView;

import java.io.UnsupportedEncodingException;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U60012_job_state_tracking_step_defs {
    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private JobService jobService;
    @Autowired
    private JobPostingService jobPostingService;
    @Autowired
    private SessionValidator sessionValidator;
    @Autowired
    private CucumberTestContext cucumberTestContext;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private JobPostingRepository jobPostingRepository;
    @Autowired
    private JobRepository jobRepository;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private SubscriptionService subscriptionService;

    private String redirectUrl;

    @Before("@mark-completed")
    public void setupMockMvc() {
        jobPostingRepository.deleteAll();
        jobRepository.deleteAll();

        cucumberTestContext.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(anyLong(), anyLong())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisJob(anyLong(), anyLong())).thenReturn(true);
    }

    @After("@mark-completed")
    public void cleanUpJobEntities() {
        jobPostingRepository.deleteAll();
        jobRepository.deleteAll();
    }

    @Given("I have created a new job with valid information")
    public void created_new_job() {
        RenovationRecord renovation = new RenovationRecord("Test", "Description", cucumberTestContext.currentUser);
        Job job = new Job("Job", "Description", LocalDate.of(2030, 12, 12), renovation);
        Location location = new Location(null, "Suburb", "City", null, null);
        job.setLocation(location);

        cucumberTestContext.currentRenovation = renovationService.updateRenovationRecord(renovation);
        cucumberTestContext.currentJob = jobService.updateJob(job);
    }

    @Then("the page does not say that the job has been completed")
    public void job_does_not_display_as_completed() throws Exception {
        MvcResult getPageResult = cucumberTestContext.currentMvcResult;

        String content = getPageResult.getResponse().getContentAsString();
        ModelAndView modelAndView = getPageResult.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        ModelMap modelMap = modelAndView.getModelMap();
        Assertions.assertNotNull(modelMap);

        Assertions.assertFalse(content.contains("Job Completed"));
        Assertions.assertNotNull(modelMap.getAttribute("isCompleted"));
        Assertions.assertEquals(false, modelMap.getAttribute("isCompleted"));
    }

    @Given("I have a posted job")
    public void posted_job_is_owned() {
        RenovationRecord renovation = new RenovationRecord("Test", "Description", cucumberTestContext.currentUser);
        renovationService.updateRenovationRecord(renovation);
        Job job = new Job("Job", "Description", LocalDate.of(2030, 12, 12), renovation);
        Location location = new Location(null, "Suburb", "City", null, null);
        job.setLocation(location);
        jobService.updateJob(job);

        JobPosting jobPosting = jobPostingService.createJobPosting(job, 1, 1);

        cucumberTestContext.currentRenovation = renovationService.updateRenovationRecord(renovation);
        cucumberTestContext.currentJob = jobService.updateJob(job);
        cucumberTestContext.postedJob = jobPostingService.updateJobPosting(jobPosting);
        // This implementation is essentially the same as the "There is a posted job" step definition, but is redefined here in order to use a different name for clarity
    }

    @And("that job has not been marked as completed")
    public void job_not_marked_as_completed() {
        cucumberTestContext.currentJob.setCompleted(false);
    }

    @When("I view the details page for that job")
    public void view_job_details_page() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(MockMvcRequestBuilders.get("/renovation/" + cucumberTestContext.currentUser.getUid() +
                                "/job/" + cucumberTestContext.currentJob.getJobId())
                        .with(csrf()))
                .andExpect(view().name("jobDetails"))
                .andReturn();
        // This implementation is the same as the "I am on the job details page" step definition, but is redefined here in order to use a different name for clarity
    }

    @When("I view the details page for that other user's job")
    public void view_other_job_details_page() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(MockMvcRequestBuilders.get("/renovation/" + cucumberTestContext.currentUser.getUid() +
                                "/job/" + cucumberTestContext.jobPostingByOtherUser.getAssociatedJob().getJobId())
                        .with(csrf()))
                .andExpect(view().name("jobDetails"))
                .andReturn();
        // This implementation is the same as the "I am on the job details page" step definition, but is redefined here in order to use a different name for clarity
    }

    @Then("I see a button that says 'Mark as Completed'")
    public void mark_completed_button_displayed() throws Exception {
        MvcResult getPageResult = cucumberTestContext.currentMvcResult;

        String content = getPageResult.getResponse().getContentAsString();
        ModelAndView modelAndView = getPageResult.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        ModelMap modelMap = modelAndView.getModelMap();
        Assertions.assertNotNull(modelMap);

        Assertions.assertTrue(content.contains("Mark as Completed"));
        Assertions.assertTrue(content.contains("id=\"completeJobButton\""));
        Assertions.assertNotNull(modelMap.getAttribute("isCompleted"));
        Assertions.assertEquals(false, modelMap.getAttribute("isCompleted"));
        Assertions.assertEquals(true, modelMap.getAttribute("isPosted"));
        Assertions.assertEquals(true, modelMap.getAttribute("userOwnsJob"));
    }

    @Given("I am viewing the details page for my non-completed posted job")
    public void view_non_completed_posted_job_details_page() throws Exception {
        RenovationRecord renovation = new RenovationRecord("Test", "Description", cucumberTestContext.currentUser);
        renovationService.updateRenovationRecord(renovation);
        Job job = new Job("Job", "Description", LocalDate.of(2030, 12, 12), renovation);
        Location location = new Location(null, "Suburb", "City", null, null);
        job.setLocation(location);
        jobService.updateJob(job);

        cucumberTestContext.currentRenovation = renovationService.updateRenovationRecord(renovation);
        cucumberTestContext.currentJob = jobService.updateJob(job);
        cucumberTestContext.postedJob = jobPostingService.createJobPosting(job, 1, 1);

        cucumberTestContext.mockMvc.perform(MockMvcRequestBuilders.get("/renovation/" + cucumberTestContext.currentUser.getUid() +
                                "/job/" + cucumberTestContext.currentJob.getJobId())
                        .with(csrf()))
                .andExpect(status().isOk());
    }

    @And("I see a confirmation modal for my action with a confirm and cancel button")
    public void iSeeAConfirmationModalForMyActionWithAConfirmAndCancelButton() {
        // Unfortunately, can only be covered by assumption when it comes to Cucumber - no relevant callable backend state
    }

    @When("I click on the button for confirming that I want to mark my job as complete")
    public void completed_modal_click_confirm() throws Exception {
        MvcResult getResult = cucumberTestContext.mockMvc.perform(MockMvcRequestBuilders.post("/job/complete/" + cucumberTestContext.currentUser.getUid() +
                                "/" + cucumberTestContext.currentJob.getJobId())
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + cucumberTestContext.currentUser.getUid() + "/job/" + cucumberTestContext.currentJob.getJobId()))
                .andReturn();
        redirectUrl = getResult.getResponse().getRedirectedUrl();
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(get(redirectUrl).with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Then("I can see an element on the page telling me that the job has been completed")
    public void job_displays_as_completed() throws Exception {
        MvcResult getPageResult = cucumberTestContext.currentMvcResult;

        String content = getPageResult.getResponse().getContentAsString();
        ModelAndView modelAndView = getPageResult.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        ModelMap modelMap = modelAndView.getModelMap();
        Assertions.assertNotNull(modelMap);


        Assertions.assertNotNull(modelMap.getAttribute("isCompleted"));
        Assertions.assertEquals(true, modelMap.getAttribute("isCompleted"));
        Assertions.assertTrue(content.contains("id=\"isCompleted\""));
        Assertions.assertTrue(content.contains("Job Completed"));

        cucumberTestContext.currentMvcResult = getPageResult;
    }

    @And("I can no longer see the 'Mark as Completed' button on the details page")
    public void mark_completed_button_not_displayed() throws Exception {
        MvcResult getPageResult = cucumberTestContext.currentMvcResult;

        String content = getPageResult.getResponse().getContentAsString();
        ModelAndView modelAndView = getPageResult.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        ModelMap modelMap = modelAndView.getModelMap();
        Assertions.assertNotNull(modelMap);

        Assertions.assertFalse(content.contains("Mark as Completed"));
        Assertions.assertFalse(content.contains("id=\"completeJobButton\""));
        Assertions.assertNotNull(modelMap.getAttribute("isCompleted"));
        Assertions.assertEquals(true, modelMap.getAttribute("isCompleted"));
        Assertions.assertEquals(true, modelMap.getAttribute("isPosted"));
        Assertions.assertEquals(true, modelMap.getAttribute("userOwnsJob"));
    }

    @And("that job has been marked as completed")
    public void thatJobHasBeenMarkedAsCompleted() {
        cucumberTestContext.jobPostingByOtherUser.getAssociatedJob().setCompleted(true);
        jobService.updateJob(cucumberTestContext.jobPostingByOtherUser.getAssociatedJob());
    }

    @When("I navigate to the browse jobs page")
    public void navigate_to_browse_jobs_page() throws Exception {
        String jobName = cucumberTestContext.jobPostingByOtherUser.getAssociatedJob().getName();
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(get("/main")
                        .param("searchString", jobName))
                .andExpect(status().isOk())
                .andExpect(view().name("main.html"))
                .andReturn();
    }

    @Then("the completed job does not appear on the browse jobs page")
    public void completed_job_does_not_appear_on_browse_jobs_page() throws UnsupportedEncodingException {
        long jobId = cucumberTestContext.jobPostingByOtherUser.getAssociatedJob().getJobId();
        String html = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        Assertions.assertFalse(html.contains("/job/" + jobId));
    }

    @Then("each worker receives an email notification about the job completion")
    public void each_worker_receives_an_email_notification_about_the_job_completion() {
        // Not testable
    }

    @Then("there is a notification in their notification center")
    public void there_is_a_notification_in_their_notification_center() {
        String expectedMessage = "Hi " + cucumberTestContext.otherUser.getFirstName() + ",\n\nThanks for helping " +
                cucumberTestContext.currentUser.getFirstName() + " complete " +
                cucumberTestContext.postedJob.getAssociatedJob().getName() +
                ".\nYour point balance has been updated and a ticket added to your account." +
                "\n\n– The HomeHelper Team";

        Assertions.assertFalse(notificationService.getAllNotificationsByUserId(
                cucumberTestContext.otherUser.getUid()).isEmpty(), "No notifications found for worker");
        Assertions.assertEquals(expectedMessage, notificationService.getAllNotificationsByUserId(
                cucumberTestContext.otherUser.getUid()).get(0).getMessage());
    }
}
