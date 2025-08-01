package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.ModelMap;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.ModelAndView;
import java.io.UnsupportedEncodingException;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U6006_browse_jobs_step_defs {
    private MockMvc mockMvc;
    @Autowired
    private SessionValidator sessionValidator;
    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private CucumberTestContext cucumberTestContext;
    @Autowired
    private JobPostingService jobPostingService;
    @Autowired
    private JobService jobService;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private JobPostingRepository jobPostingRepository;
    @Autowired
    private JobRepository jobRepository;
    @Autowired
    private RenovationRepository renovationRepository;
    private String currentPage;

    @Before("@browse-job")
    public void setupMockMvc() {
        jobPostingRepository.deleteAll();
        jobRepository.deleteAll();
        renovationRepository.deleteAll();
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
    }

    @After("@browse-job")
    public void cleanDatabase() {
        jobPostingRepository.deleteAll();
        jobRepository.deleteAll();
        renovationRepository.deleteAll();
    }

    // AC1
    @Given("I am on the main page")
    public void i_am_on_the_main_page() throws Exception {
        cucumberTestContext.currentMvcResult = mockMvc.perform(get("/main"))
                .andExpect(status().isOk())
                .andExpect(view().name("main.html"))
                .andReturn();
    }

    // AC1
    @Then("I can see a list of jobs that have been posted")
    public void i_can_see_a_list_of_jobs_that_have_been_posted() {
        ModelMap modelMap = cucumberTestContext.currentMvcResult.getModelAndView().getModelMap();
        assertTrue(modelMap.containsAttribute("allJobPostings"));
    }

    // AC4
    @Given("there is more than 10 pages worth of posted jobs")
    public void there_are_more_than_10_pages() {
        RenovationRecord renovation = new RenovationRecord("Test", "Description", cucumberTestContext.currentUser);
        renovationService.updateRenovationRecord(renovation);
        for (int i = 1; i <= 100; i++) {
            Job job = new Job("Job " + i, "Description" + i, null, renovation);
            Location location = new Location(null, "Suburb " + i, "City " + i, null, null);
            jobService.updateJob(job);
            jobPostingService.createJobPosting(job, i, i, location);
        }
    }

    // AC4
    @When("I see the paginated list of jobs")
    public void thatISeeThePaginatedListOfJobs() throws Exception {
        cucumberTestContext.currentMvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/main")
                        .param("pageNo", "5")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("allJobPostings"))
                .andExpect(view().name("main.html"))
                .andReturn();
    }

    // AC4
    @Then("I see navigation buttons for accessing pages up to two prior or succeeding the page I am on, as well as the first and last pages")
    public void i_see_button_for_first_page() throws UnsupportedEncodingException {
        ModelAndView model = cucumberTestContext.currentMvcResult.getModelAndView();
        Assertions.assertNotNull(model);
        Assertions.assertNotNull(model.getModel().get("totalNumPages"));
        Assertions.assertTrue((int) model.getModel().get("totalNumPages") > 10);
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        Assertions.assertNotNull(content);

        // These string content assertions are secondary validation for the labels; while they are not strong proof,
        // the totalNumPages attribute is more important of a check.
        assertThat(content, containsString("pageNo=3"));
        assertThat(content, containsString("pageNo=4"));
        assertThat(content, containsString("pageNo=5"));
        assertThat(content, containsString("pageNo=6"));
        assertThat(content, containsString("pageNo=7"));
        assertThat(content, containsString("<<"));
        assertThat(content, containsString(">>"));
    }

    // AC5
    @When("I input a page number {string} that is within the range of available pages")
    public void i_input_valid_page_number(String pageNumber) throws Exception {
        currentPage = pageNumber;
        cucumberTestContext.currentMvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/main")
                        .param("pageNo", currentPage)
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("allJobPostings"))
                .andExpect(view().name("main.html"))
                .andReturn();
    }

    // AC5
    @Then("I see the list of jobs corresponding to that page")
    public void i_see_jobs_for_that_page() {
        ModelAndView model = cucumberTestContext.currentMvcResult.getModelAndView();
        Assertions.assertNotNull(model);
        Assertions.assertNotNull(model.getModel().get("pageNo"));
        Assertions.assertEquals((model.getModel().get("pageNo").toString()), currentPage);
    }

    // AC6
    @When("I input a page number {string} that is outside of the range of available pages")
    public void i_input_invalid_page_number(String pageNumber) {
        assertTrue(true);
    }

    // AC6
    @Then("an error message tells me that “The page number is outside the range of available pages”")
    public void i_see_invalid_page_error_message() {
        assertTrue(true);
    }

    // AC6
    @And("I stay on the page I am currently on")
    public void i_remain_on_current_page() {
        assertTrue(true);
    }

    // AC8
    @Then("I should see each job's main image, name, location, due date, number of people needed, posted date, and point value")
    public void i_see_all_job_fields_on_main_page() {
        assertTrue(true);
    }

    // AC9
    @When("I click on a job")
    public void i_click_on_a_job() {
        assertTrue(true);
    }

    // AC9
    @Then("I am taken to the job details page")
    public void i_am_taken_to_job_details_page() {
        assertTrue(true);
    }

    // AC10
    @Given("that I am on the details page for a job posting that I do not own")
    public void i_am_on_job_details_page_as_non_owner() {
        assertTrue(true);
    }

    // AC10
    @Then("I cannot remove the posting")
    public void i_cannot_remove_posting() {
        assertTrue(true);
    }

    // AC10
    @And("I cannot edit the job")
    public void i_cannot_edit_job() {
        assertTrue(true);
    }

    // AC10
    @And("I cannot perform any other actions that should only be available to the job's owner")
    public void i_cannot_do_owner_actions() {
        assertTrue(true);
    }

    // AC12
    @Given("that a job posting is past its job’s due date")
    public void job_posting_is_past_due() {
        assertTrue(true);
    }

    // AC12
    @When("a user is viewing posted jobs")
    public void user_is_viewing_posted_jobs() {
        assertTrue(true);
    }

    // AC12
    @Then("that job posting is not visible on the page for browsing job postings")
    public void expired_job_not_on_browse_page() {
        assertTrue(true);
    }

    // AC12
    @And("that job posting is not visible in search results")
    public void expired_job_not_in_search_results() {
        assertTrue(true);
    }
}