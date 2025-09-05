package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.ModelMap;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.ModelAndView;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U6006_browse_jobs_step_defs {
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
    private UserRepository userRepository;
    @Autowired
    private RenovationRepository renovationRepository;
    private String currentPage;

    @Before("@browse-job")
    public void setupMockMvc() {
        userRepository.deleteAll();
        jobPostingRepository.deleteAll();
        jobRepository.deleteAll();
        renovationRepository.deleteAll();
        cucumberTestContext.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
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
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(get("/main"))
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
            jobService.updateJob(job);
            jobPostingService.createJobPosting(job, i, BigDecimal.valueOf(i));
        }
    }

    // AC4
    @When("I see the paginated list of jobs")
    public void that_i_see_the_paginated_list_of_jobs() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(MockMvcRequestBuilders.get("/main")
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
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(MockMvcRequestBuilders.get("/main")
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
        assertEquals((model.getModel().get("pageNo").toString()), currentPage);
    }

    // AC6
    @When("I input a page number {string} that is outside of the range of available pages")
    public void i_input_invalid_page_number(String pageNumber) throws Exception {
        currentPage = pageNumber;
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(MockMvcRequestBuilders.get("/main")
                        .param("pageNo", currentPage)
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("allJobPostings"))
                .andExpect(view().name("main.html"))
                .andReturn();
    }

    // AC6
    @Then("an error message tells me that “The page number is outside the range of available pages”")
    public void i_see_invalid_page_error_message() throws Exception {
        String paginationErrorMessage = "The page number is outside the range of available pages";
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertTrue(content.contains(paginationErrorMessage));
    }

    // AC6
    @And("I stay on the page I am currently on")
    public void i_remain_on_current_page() throws UnsupportedEncodingException {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertTrue(content.contains("<title>Home Helper Main</title>"));
        ModelAndView model = cucumberTestContext.currentMvcResult.getModelAndView();
        Assertions.assertNotNull(model);
        Assertions.assertNotNull(model.getModel().get("pageNo"));
        assertEquals((model.getModel().get("pageNo").toString()), currentPage);
    }

    // AC8
    @When("I see the list of posted jobs")
    public void i_see_the_list_of_posted_jobs() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(MockMvcRequestBuilders.get("/main"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("allJobPostings"))
                .andExpect(view().name("main.html"))
                .andReturn();
    }

    // AC8
    @Then("I should see each job's main image, name, location, due date, number of people needed, posted date, and point value")
    public void i_see_all_job_fields_on_main_page() {
        ModelAndView model = cucumberTestContext.currentMvcResult.getModelAndView();
        Assertions.assertNotNull(model);

        Page<JobPosting> jobPostings = (Page<JobPosting>) model.getModel().get("allJobPostings");
        Assertions.assertFalse(jobPostings.isEmpty());
        Assertions.assertFalse(jobPostings.getContent().isEmpty());

        JobPosting posted = jobPostings.getContent().get(0);
        Job expectedJob = cucumberTestContext.postedJob.getAssociatedJob();

        Assertions.assertEquals(expectedJob.getName(), posted.getAssociatedJob().getName());
        Assertions.assertEquals(expectedJob.getLocation().getSuburb(), posted.getAssociatedJob().getLocation().getSuburb());
        Assertions.assertEquals(expectedJob.getLocation().getCity(), posted.getAssociatedJob().getLocation().getCity());
        Assertions.assertEquals(expectedJob.getDueDate(), posted.getAssociatedJob().getDueDate());
        Assertions.assertEquals(cucumberTestContext.postedJob.getRequestedPeople(), posted.getRequestedPeople());
        Assertions.assertEquals(cucumberTestContext.postedJob.getPointValue().setScale(2, RoundingMode.UNNECESSARY), posted.getPointValue());
    }

    // AC12
    @Given("that a job posting is past its job’s due date")
    public void job_posting_is_past_due() {
        RenovationRecord renovation = new RenovationRecord("Late", "Expired", cucumberTestContext.currentUser);
        renovationService.updateRenovationRecord(renovation);
        Job job = new Job("Expired Job", "Past the due date", LocalDate.of(2020, 12, 12), renovation);
        Location location = new Location(null, "Suburb", "City", null, null);
        job.setLocation(location);
        jobService.updateJob(job);
        cucumberTestContext.postedJob = jobPostingService.createJobPosting(job, 1, BigDecimal.ONE);
    }

    // AC12
    @Then("that job posting is not visible on the page for browsing job postings")
    public void expired_job_not_on_browse_page() {
        ModelAndView model = cucumberTestContext.currentMvcResult.getModelAndView();
        Assertions.assertNotNull(model);

        Page<JobPosting> jobPostings = (Page<JobPosting>) model.getModel().get("allJobPostings");
        Assertions.assertTrue(jobPostings.isEmpty());
        Assertions.assertTrue(jobPostings.getContent().isEmpty());
    }

    @When("I am on the main page and enter a search term and click search")
    public void i_enter_a_search_term_and_click_search() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(get("/main").param("searchString", "OtherJob"))
                .andExpect(status().isOk())
                .andExpect(view().name("main.html"))
                .andReturn();
    }

    @Then("I should see all posted jobs whose title or description contains that term")
    public void i_should_see_all_posted_jobs_whose_title_or_description_contains_that_term() {
        ModelAndView modelAndView = cucumberTestContext.currentMvcResult.getModelAndView();

        Assertions.assertNotNull(modelAndView, "ModelAndView should not be null");
        Page<JobPosting> jobPostings = (Page<JobPosting>) modelAndView.getModel().get("allJobPostings");

        Assertions.assertNotNull(jobPostings, "Job postings page should be in the model");
        Assertions.assertFalse(jobPostings.isEmpty(), "No job postings were returned for the search term");

        String searchTerm = "OtherJob".toLowerCase();
        boolean allMatch = jobPostings.getContent().stream()
                .map(jp -> jp.getAssociatedJob())
                .allMatch(job -> job.getName().toLowerCase().contains(searchTerm)
                        || job.getDescription().toLowerCase().contains(searchTerm));

        Assertions.assertTrue(allMatch, "Not all returned job postings match the search term");
    }

    @And("At least one job posting has a date in the past \\(expired)")
    public void at_least_one_job_posting_has_a_date_in_the_past_expired() {
        RenovationRecord renovation = renovationService.newRenovationRecord(
                new RenovationRecord("Test Renovation with expiry day",
                        "A renovation description",
                        cucumberTestContext.otherUser)
        );

        List<Room> roomsList = new ArrayList<>();
        String dueDate = LocalDate.now().minusDays(10)
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        Job job = jobService.createJob(
                "This job is expired",
                "This is the description of an expired job",
                roomsList,
                dueDate,
                renovation
        );

        jobPostingService.createJobPosting(job, 2, BigDecimal.valueOf(3));
    }

    @When("I go to the main page, enter the title of the expired job in the search bar, and click Search")
    public void i_go_to_the_main_page_enter_the_title_of_the_expired_job_in_the_search_bar_and_click_search() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(get("/main")
                        .param("searchString", "This job is expired"))
                .andExpect(status().isOk())
                .andExpect(view().name("main.html"))
                .andReturn();
    }

    @Then("The expired job posting is not displayed in the search results")
    public void the_expired_job_posting_is_not_displayed_in_the_search_results() {
        ModelAndView modelAndView = cucumberTestContext.currentMvcResult.getModelAndView();
        Assertions.assertNotNull(modelAndView, "ModelAndView should not be null");

        Page<JobPosting> jobPostings = (Page<JobPosting>) modelAndView.getModel().get("allJobPostings");
        Assertions.assertNotNull(jobPostings, "Job postings page should be in the model");

        boolean containsExpiredJob = jobPostings.getContent().stream()
                .anyMatch(jobPosting -> jobPosting.getAssociatedJob().getName().equals(
                        "This job is expired"));

        Assertions.assertFalse(containsExpiredJob, "Expired job should not appear in search results");
    }

    @When("I click on a posted job")
    public void posted_job_clicked() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(get("/renovation/{id}/job/{jobId}",
                        cucumberTestContext.currentUser.getUid(),
                        cucumberTestContext.postedJob.getAssociatedJob().getJobId())
                        .with(csrf()))
                .andReturn();
    }

    @When("I click on that other user's posted job")
    public void other_users_posted_job_clicked() throws Exception {
        when(sessionValidator.doesUserOwnThisJob(anyLong(), anyLong()))
                .thenReturn(false);
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(get("/renovation/{id}/job/{jobId}",
                        cucumberTestContext.currentUser.getUid(),
                        cucumberTestContext.jobPostingByOtherUser.getAssociatedJob().getJobId()).param("browsePageSize", "1")
                        .with(csrf()))
                .andReturn();
    }

    @Then("I am not able to see or interact with any elements for changing the posting, such as editing the job")
    public void cannot_interact_with_job_posting() throws Exception {
        ModelAndView modelAndView = cucumberTestContext.currentMvcResult.getModelAndView();
        assertEquals("jobDetails", modelAndView.getViewName());
        ModelMap modelMap = Objects.requireNonNull(modelAndView).getModelMap();
        assertNotNull(modelMap);
        assertNotNull(modelMap.get("userOwnsJob"));
        assertEquals(false, modelMap.get("userOwnsJob"));
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertFalse(content.contains("Edit Job"));
        assertFalse(content.contains("Post Job"));
        assertFalse(content.contains("Add Tag"));
    }


    @Then("I see a button that says 'Return to Posted Jobs'")
    public void return_to_jobs_button_present() throws Exception {
        ModelAndView modelAndView = cucumberTestContext.currentMvcResult.getModelAndView();
        assertNotNull(modelAndView, "ModelAndView is null – page may not have rendered correctly.");
        ModelMap modelMap = modelAndView.getModelMap();
        assertNotNull(modelMap, "ModelMap is null – model data missing from view.");

        Object fromSearchObj = modelMap.get("fromSearch");

        assertNotNull(fromSearchObj, "Expected 'fromSearch' to be present in the model.");
        assertEquals(true, fromSearchObj, "Expected 'fromSearch' to be true but got: " + fromSearchObj);

        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertTrue(content.contains("Return to Posted Jobs"), "'Return to Posted " +
                "Jobs' button was not found in the page content.");
    }

    @Given("I am on the job details page after clicking on a browsed job on the main page")
    public void on_job_details_page_after_browse() throws Exception {
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);

        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(get("/renovation/{id}/job/{jobId}",
                        cucumberTestContext.currentUser.getUid(),
                        cucumberTestContext.oneOfManyOtherJobPosting.getAssociatedJob().getJobId())
                        .with(csrf())
                        .param("fromSearch", "true")
                        .param("browsePageNo", "1")
                        .param("browsePageSize", "10")
                        .param("searchString", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("jobDetails"))
                .andReturn();
    }

    @When("I click on the button that says 'Return to Posted Jobs'")
    public void return_to_jobs_button_clicked() throws Exception {
        cucumberTestContext.previousMvcResult = cucumberTestContext.currentMvcResult;
        ModelMap modelMap = Objects.requireNonNull(cucumberTestContext.previousMvcResult.getModelAndView()).getModelMap();
        assertNotNull(modelMap);
        assertNotNull(modelMap.get("browsePageNo"));
        assertNotNull(modelMap.get("searchString"));

        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(get("/main",
                        cucumberTestContext.otherUser.getUid(),
                        cucumberTestContext.jobPostingByOtherUser.getAssociatedJob().getJobId())
                        .with(csrf())
                        .param("pageNo", modelMap.get("browsePageNo").toString())
                        .param("searchString",
                                modelMap.get("searchString").toString()))
                .andReturn();
    }

    @Given("I am on the job details page after clicking on a searched job on the main page")
    public void on_job_details_page_after_search() throws Exception {
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);

        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(get("/renovation/{id}/job/{jobId}",
                        cucumberTestContext.currentUser.getUid(),
                        cucumberTestContext.oneOfManyOtherJobPosting.getAssociatedJob().getJobId())
                        .with(csrf())
                        .param("browsePageNo", "1")
                        .param("browsePageSize", "10")
                        .param("searchString", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("jobDetails"))
                .andReturn();
    }

    @Then("I am returned back to the main page on the same page that I was browsing")
    public void taken_back_to_same_browse_page() {
        assertEquals("main.html", cucumberTestContext.currentMvcResult.getModelAndView().getViewName());

        ModelMap modelMap = Objects.requireNonNull(cucumberTestContext.currentMvcResult.getModelAndView()).getModelMap();
        assertNotNull(modelMap);
        assertNotNull(modelMap.get("pageNo"));
        assertEquals("1", modelMap.get("pageNo").toString());
        assertNotNull(modelMap.get("searchString"));
        assertEquals("", modelMap.get("searchString").toString());
    }

    @Then("I am returned back to the main page on the same page that I was browsing, and with the same search parameters")
    public void taken_back_to_same_browse_page_with_search_params() {
        assertEquals("main.html", cucumberTestContext.currentMvcResult.getModelAndView().getViewName());

        ModelMap modelMap = Objects.requireNonNull(cucumberTestContext.currentMvcResult.getModelAndView()).getModelMap();
        assertNotNull(modelMap);
        assertNotNull(modelMap.get("pageNo"));
        assertEquals("1", modelMap.get("pageNo").toString());
        assertNotNull(modelMap.get("searchString"));
        assertEquals("1", modelMap.get("searchString").toString());
    }
}