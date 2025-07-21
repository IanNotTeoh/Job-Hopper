package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.LocationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.validator.LocationValidator;
import nz.ac.canterbury.seng302.homehelper.validator.RenovationValidator;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.ModelMap;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U600_4_post_job {
    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JobService jobService;
    @Autowired
    private SessionValidator sessionValidator;
    @Autowired
    private CucumberTestContext cucumberTestContext;
    @Autowired
    private RenovationValidator renovationValidator;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private LocationValidator locationValidator;
    @Autowired
    private JobPostingRepository jobPostingRepository;
    @Autowired
    private JobRepository jobRepository;

    private RenovationRecord savedRenovation;
    private String dueDate;
    private Job job;
    private MvcResult mvcResult;
    private MockMvc mockMvc;
    private String suburb;
    @Autowired
    private LocationRepository locationRepository;

    @Before
    public void setupMockMvc() {
        jobRepository.deleteAll();
        jobPostingRepository.deleteAll();
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(anyLong(), anyLong())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisJob(anyLong(), anyLong())).thenReturn(true);
    }
    @After
    public void cleanUpJobEntities() {
        jobPostingRepository.deleteAll();
        jobRepository.deleteAll();
    }
    @Given("I created a job and I am viewing its profile")
    public void iAmViewingMyOwnJob() throws Exception {
        savedRenovation = renovationService.newRenovationRecord(cucumberTestContext.currentRenovation);
        renovationService.updateRenovationRecord(savedRenovation);

        LocalDate futureDate = LocalDate.now().plusDays(5);
        dueDate = futureDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        job = jobService.createJob("job1", "jobDetails", new ArrayList<>(), dueDate, savedRenovation);

        mockMvc.perform(get("/renovation/{userId}/job/{jobId}",
                        cucumberTestContext.currentUser.getUid(),
                        job.getJobId())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("jobDetails"))
                .andExpect(model().attribute("jobName", "job1"))
                .andExpect(model().attribute("jobDescription", "jobDetails"));
    }

    @Given("I click on the “Post Job” button")
    public void iClickOnTheJobButton() {
        // Simulated by next step
    }

    @Then("I am asked to provide the number of people wanted for the job,the point value of the job,location")
    public void iShouldBePromptedToProvideRequiredFields() throws Exception {
        mockMvc.perform(post("/job/post/{userId}/{recordId}/{jobId}",
                        cucumberTestContext.currentUser.getUid(),
                        savedRenovation.getRenovationId(),
                        job.getJobId())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("cityErrorMessage"))
                .andExpect(model().attributeExists("pointsErrorMessage"))
                .andExpect(model().attributeExists("numWorkersErrorMessage"))
                .andExpect(view().name("jobDetails"));
    }

    @Given("I have supplied a {string} for a job location")
    public void i_have_supplied_a_suburb_for_a_job_location(String suburb) {
        this.suburb = suburb;
    }

    @When("the {string} contains non-valid characters")
    public void the_suburb_contains_non_valid_characters(String suburb) {
        locationValidator.validFormatLocation(null, suburb, null, null, null, new HashMap<>());
    }

    @Then("an error message \"Suburb contains invalid characters.\" displays and the form is not saved.")
    public void an_error_message_displays_and_form_is_not_saved() throws Exception {
        MvcResult mvcResult = mockMvc.perform(post("/job/post/{userId}/{recordId}/{jobId}",
                        cucumberTestContext.currentUser.getUid(),
                        cucumberTestContext.currentRenovation.getRenovationId(),
                        cucumberTestContext.currentJob.getJobId())
                        .with(csrf())
                        .param("suburb", suburb))
                .andExpect(status().isOk())
                .andReturn();

        String content = mvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("Suburb contains invalid characters."));
        Assertions.assertNull(cucumberTestContext.currentJob.getLocation());
    }

    @Given("complete the form with correct values and click next and post job")
    public void completeFormWithCorrectValuesAndPostJob() throws Exception {
        String url = "/job/post/" + cucumberTestContext.currentUser.getUid() + "/" + job.getJobId() + "/confirm";

        mockMvc.perform(post(url)
                        .with(csrf())
                        .param("jobPoints", "3")
                        .param("numWorkers", "2")
                        .param("city", "christchurch"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + cucumberTestContext.currentUser.getUid() + "/job/" + job.getJobId()));
    }


    @Then("the job should be successfully marked as {string}")
    public void theJobShouldBeSuccessfullyMarkedAs(String expectedStatus) throws Exception {
        mockMvc.perform(get("/renovation/{userId}/job/{jobId}",
                        cucumberTestContext.currentUser.getUid(),
                        job.getJobId())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("isPosted", expectedStatus.equals("Posted")));
    }

    @Given("the job to post already has a city {string} and suburb {string}")
    public void the_job_to_post_already_has_a_city_and_suburb(String city, String suburb) {
        cucumberTestContext.currentJob.setLocation(new Location(null, suburb, city, null, null));
        jobService.updateJob(cucumberTestContext.currentJob);
    }

    @When("I navigate to the job posting form")
    public void i_navigate_to_the_job_posting_form() throws Exception {
        mvcResult = mockMvc.perform(get("/renovation/{userId}/job/{jobId}",
                        cucumberTestContext.currentUser.getUid(),
                        cucumberTestContext.currentJob.getJobId())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Then("the job posting location will be defaulted and prefilled to the job's city {string} and suburb {string}")
    public void the_job_posting_location_will_be_defaulted_and_prefilled_to_the_job_s_city_and_suburb(String city, String suburb) {
        ModelMap modelMap = mvcResult.getModelAndView().getModelMap();
        assertEquals(city, modelMap.get("city"));
        assertEquals(suburb, modelMap.get("suburb"));
    }
}
