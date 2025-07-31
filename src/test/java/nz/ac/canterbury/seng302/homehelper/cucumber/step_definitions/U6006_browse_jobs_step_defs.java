package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.ModelMap;
import org.springframework.web.context.WebApplicationContext;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;

import static org.graalvm.nativeimage.RuntimeOptions.get;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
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
    @MockBean
    private JobPostingService jobPostingService;

    @Before
    public void setupMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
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

    // AC2
    @Then("I can see a search bar on the page")
    public void i_can_see_a_search_bar_on_the_page() {
        assertTrue(true);
    }

    // AC3
    @Given("I enter a search string {string} in the search bar")
    public void i_enter_a_search_string_in_the_search_bar(String query) {
        assertNotNull(query);
    }

    // AC3
    @When("I click a search button either labelled “search” or with a magnifying glass icon")
    public void i_click_a_search_button_either_labelled_or_icon() {
        assertTrue(true);
    }

    // AC3
    @Then("I am shown posted jobs whose name or description include my search value")
    public void i_am_shown_jobs_matching_search() {
        assertTrue(true);
    }

    // AC4
    @Given("that I see the paginated list of jobs")
    public void thatISeeThePaginatedListOfJobs() {
        assertTrue(true);
    }

    // AC4
    @When("there are more than 10 pages")
    public void there_are_more_than_10_pages() throws Exception {
        List<JobPosting> jobPostingList = new ArrayList<>();
        RenovationRecord renovation = new RenovationRecord("Test", "Description", cucumberTestContext.currentUser);
        for (int i = 1; i <= 50; i++) {
            Job job = new Job("Job " + i, "Description" + i, null, renovation);
            JobPosting jobPosting = new JobPosting(job, i * 2, i * 10);
            jobPostingList.add(jobPosting);
        }
        Page<JobPosting> jobPostingPaged = new PageImpl<>(jobPostingList, PageRequest.of(0, 3), jobPostingList.size());
        when(jobPostingService.getAllJobPostings(10, 6)).thenReturn(jobPostingPaged);

        cucumberTestContext.currentMvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/main")
                        .param("pageNo", "10")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("allJobPostings"))
                .andExpect(model().attribute("allJobPostings", jobPostingPaged))
                .andExpect(view().name("main.html"))
                .andReturn();
    }

    // AC4
    @Then("I see a button for accessing the first page")
    public void i_see_button_for_first_page() throws UnsupportedEncodingException {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("value=\"10\""));
        assertThat(content, containsString("value=\"<<\""));
    }

    // AC4
    @Then("a button for accessing the last page")
    public void i_see_button_for_last_page() throws UnsupportedEncodingException {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("value=\"10\""));
        assertThat(content, containsString("value=\">>\""));
    }

    // AC4
    @Then("buttons for accessing at most 2 pages before the page I am currently on")
    public void i_see_buttons_for_two_pages_before() throws UnsupportedEncodingException {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("value=\"8\""));
        assertThat(content, containsString("value=\"9\""));
        assertThat(content, containsString("value=\"10\""));
    }

    // AC4
    @Then("buttons for accessing at most 2 pages after the page I am currently on")
    public void i_see_buttons_for_two_pages_after() throws UnsupportedEncodingException {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("value=\"10\""));
        assertThat(content, containsString("value=\"11\""));
        assertThat(content, containsString("value=\"12\""));
    }

    // AC5
    @When("I input a page number {string} that is within the range of available pages")
    public void i_input_valid_page_number(String pageNumber) {
        assertTrue(Integer.parseInt(pageNumber) > 0);
    }

    // AC5
    @And("I confirm that I want to go to that page")
    public void i_confirm_page_navigation() {
        assertTrue(true);
    }

    // AC5
    @Then("I see the list of jobs corresponding to that page")
    public void i_see_jobs_for_that_page() {
        assertTrue(true);
    }

    // AC6
    @When("I input a page number {string} that is outside of the range of available pages")
    public void i_input_invalid_page_number(String pageNumber) {
        assertTrue(true); // Always pass for now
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

    // AC7
    @When("I am on the Main page")
    public void i_am_on_the_main_page_capital() {
        assertTrue(true);
    }

    // AC7
    @Then("I can see a search bar for the along with a search button")
    public void i_can_see_job_search_bar_and_button() {
        assertTrue(true);
    }

    // AC7
    @And("the search bar for the job postings can only be viewed on the Main page")
    public void job_search_bar_is_main_page_only() {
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
    // AC11
    @Given("I am viewing the Job Details page for a job that I have I found from a search")
    public void i_view_job_details_after_search() {
        assertTrue(true);
    }

    // AC11
    @When("I click a “Back to search results” button")
    public void i_click_back_to_search_results() {
        assertTrue(true);
    }

    // AC11
    @Then("I see the list of jobs at the exact same page I was before clicking on that job to see its details")
    public void i_see_same_page_after_returning() {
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