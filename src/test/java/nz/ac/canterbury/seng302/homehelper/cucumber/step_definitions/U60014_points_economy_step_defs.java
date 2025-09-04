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
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.ModelMap;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.JOB_POINTS_ERROR_ATTRIBUTE;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U60014_points_economy_step_defs {
    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JobPostingService jobPostingService;
    @Autowired
    private SessionValidator sessionValidator;
    @Autowired
    private CucumberTestContext cucumberTestContext;
    @Autowired
    private JobService jobService;
    @Autowired
    private JobPostingRepository jobPostingRepository;
    @Autowired
    private JobRepository jobRepository;

    private Location location;
    private String pointNumber;
    private String numWorkers;
    private BigDecimal totalPoints;
    private String redirectUrl;
    private BigDecimal ownerPointsBeforeCompletion;

    @Before("@points-economy")
    public void setupMockMvc() {
        jobPostingRepository.deleteAll();
        jobRepository.deleteAll();


        cucumberTestContext.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(anyLong(), anyLong())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisJob(anyLong(), anyLong())).thenReturn(true);
    }

    @After("@points-economy")
    public void cleanUpJobEntities() {
        jobPostingRepository.deleteAll();
        jobRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Given("I am on the job posting form for my job")
    public void on_job_posting_form() {
        //Irrelevant for implementation, present only for readability
    }

    @Given("I have supplied a point value {int} and a requested number of people {int} for the form, as well as a valid location")
    public void supplied_point_value_and_workers_to_form(int pointValue, int numberOfWorkers) {
        this.pointNumber = String.valueOf(pointValue);
        this.numWorkers = Integer.toString(numberOfWorkers);
        this.location = new Location("Suburb1", " City 1");
    }

    @Given("the total points that the job would give out is not greater than the amount of points I have")
    public void total_point_value_valid() {
        BigDecimal userPoints = cucumberTestContext.currentUser.getPoints();
        this.totalPoints = new BigDecimal(this.pointNumber).multiply(new BigDecimal(this.numWorkers));
        Assertions.assertFalse(userPoints.compareTo(this.totalPoints) < 0);
    }

    @When("I try to post the job")
    public void post_job() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(post("/job/post/{userId}/{jobId}/confirm",
                        cucumberTestContext.currentUser.getUid(),
                        cucumberTestContext.currentJob.getJobId())
                        .with(csrf())
                        .param("jobPoints", this.pointNumber)
                        .param("numWorkers", this.numWorkers)
                        .param("suburb", this.location.getSuburb())
                        .param("city", this.location.getCity())
                        .param("jobDate", LocalDate.now().plusDays(10).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                )
                .andExpect(status().is3xxRedirection()).andReturn();

        redirectUrl = cucumberTestContext.currentMvcResult.getResponse().getRedirectedUrl();
        Assertions.assertEquals(userService.getUserById(cucumberTestContext.currentUser.getUid()).get().getUid(), cucumberTestContext.currentUser.getUid());
        Optional<Job> displayJob = jobService.getOneJob(cucumberTestContext.currentJob.getJobId());
        Assertions.assertTrue(displayJob.isPresent());
    }

    @Then("the job is successfully posted")
    public void job_posted_successfully() throws Exception {
        MvcResult getResult = cucumberTestContext.mockMvc.perform(get(redirectUrl).with(csrf()))
                .andExpect(status().isOk())
                .andReturn();

        String content = getResult.getResponse().getContentAsString();
        ModelMap modelMap = Objects.requireNonNull(getResult.getModelAndView()).getModelMap();

        Assertions.assertEquals("jobDetails", getResult.getModelAndView().getViewName());

        Assertions.assertTrue(content.contains("Job Posted"));
        Assertions.assertEquals(true, modelMap.getAttribute("isPosted"));
        Assertions.assertTrue(jobPostingService.getJobPostingByJobId(cucumberTestContext.currentJob.getJobId()).isPresent());
    }

    @Then("the correct number of points are deducted from my total")
    public void points_deducted_correctly() {
        BigDecimal currentUserPoints = cucumberTestContext.currentUser.getPoints();
        Optional<UserProfile> newUser = userService.getUserById(cucumberTestContext.currentUser.getUid());
        Assertions.assertTrue(newUser.isPresent());
        Assertions.assertNotSame(currentUserPoints, newUser.get().getPoints());

        Assertions.assertEquals(0, currentUserPoints.subtract(this.totalPoints).compareTo(newUser.get().getPoints()));
    }

    @Given("there is a worker for my job")
    public void set_as_worker_for_job() {
        UserProfile worker = new UserProfile("Greg", "Davies", "greg@taskmaster.com", "123!Jeff", BigDecimal.valueOf(50));
        cucumberTestContext.otherUser = userService.addUser(worker);

        List<UserProfile> workerList = new ArrayList<>();
        workerList.add(cucumberTestContext.otherUser);

        cucumberTestContext.postedJob.setJobWorkers(workerList);
        cucumberTestContext.postedJob = jobPostingService.updateJobPosting(cucumberTestContext.postedJob);
    }

    @When("I mark the job as 'completed'")
    public void worked_job_marked_as_completed() throws Exception {
        Long ownerId = cucumberTestContext.currentUser.getUid();
        ownerPointsBeforeCompletion = userService.getUserById(ownerId).orElseThrow().getPoints();
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(post("/job/complete/{userId}/{jobId}", ownerId,
                        cucumberTestContext.postedJob.getAssociatedJob().getJobId())
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + cucumberTestContext.currentUser.getUid() + "/job/" + cucumberTestContext.currentJob.getJobId()))
                .andReturn();
        Optional<Job> job = jobService.getOneJob(cucumberTestContext.currentJob.getJobId());
        Assertions.assertTrue(job.isPresent());
        Assertions.assertTrue(job.get().getCompleted());
    }

    @Then("the worker receives the amount of points owed to them by my job")
    public void worker_receives_points() {
        Optional<UserProfile> gottenWorker = userService.getUserById(cucumberTestContext.otherUser.getUid());
        Assertions.assertTrue(gottenWorker.isPresent());
        Assertions.assertNotEquals(cucumberTestContext.otherUser.getPoints(), gottenWorker.get().getPoints());
        Assertions.assertEquals(0, cucumberTestContext.otherUser.getPoints().add(cucumberTestContext.postedJob.getPointValue()).compareTo(gottenWorker.get().getPoints()));
    }

    @And("the total points that the job would give out is greater than the amount of points I have")
    public void job_payout_exceeds_user_points() {
        BigDecimal userPoints = cucumberTestContext.currentUser.getPoints();
        this.totalPoints = new BigDecimal(this.pointNumber).multiply(new BigDecimal(this.numWorkers));
        Assertions.assertTrue(userPoints.compareTo(this.totalPoints) < 0);
    }

    @When("I try to verify the job I want to post")
    public void verify_post_job() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(post("/job/post/{userId}/{jobId}",
                        cucumberTestContext.currentUser.getUid(),
                        cucumberTestContext.currentJob.getJobId())
                        .with(csrf())
                        .param("jobPoints", this.pointNumber)
                        .param("numWorkers", this.numWorkers)
                        .param("suburb", this.location.getSuburb())
                        .param("city", this.location.getCity()))
                .andExpect(status().isOk()).andReturn();
    }

    @Then("an error message tells me that {string}")
    public void user_sees_error_message(String expected) throws Exception {
        MvcResult result = cucumberTestContext.currentMvcResult;
        ModelAndView mav = result.getModelAndView();
        Object msg = mav.getModel().get(JOB_POINTS_ERROR_ATTRIBUTE);
        assertThat(String.valueOf(msg), containsString(expected));
        String html = result.getResponse().getContentAsString();
        assertThat(html, containsString(expected));
    }

    @And("I still haven't complete the number of requested workers")
    public void not_all_workers_slot_field() {
        JobPosting jp = jobPostingService
                .getJobPostingById(cucumberTestContext.postedJob.getJobPostingId())
                .orElseThrow();
        jp.setRequestedPeople(3);
        jobPostingService.updateJobPosting(jp);
        assertTrue(jp.getJobWorkers().size() < jp.getRequestedPeople());
    }

    @And("the owner gets refunded the points not used")
    public void refund_owner_not_used_points() {
        JobPosting jp = jobPostingService
                .getJobPostingByJobId((cucumberTestContext.currentJob.getJobId()))
                .orElseThrow();

        int actualWorkers = jp.getJobWorkers().size();
        BigDecimal pp = jp.getPointValue();

        BigDecimal expectedFinal =
                ownerPointsBeforeCompletion.add(BigDecimal.valueOf(jp.getRequestedPeople() - actualWorkers).multiply(pp));
        BigDecimal actualFinal = userService.getUserById(cucumberTestContext.currentUser.getUid())
                .orElseThrow().getPoints();

        assertEquals(0, expectedFinal.compareTo(actualFinal));
    }
}
