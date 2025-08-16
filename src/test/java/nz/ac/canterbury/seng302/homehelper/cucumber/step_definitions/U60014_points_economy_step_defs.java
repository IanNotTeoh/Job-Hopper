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
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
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
public class U60014_points_economy_step_defs {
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

    @Given("I am on the job posting form for my job")
    public void on_job_posting_form() {

    }

    @Given("I have supplied a point value {int} and a requested number of people {int} for the form")
    public void supplied_point_value_and_workers_to_form(int pointValue, int numberOfWorkers) {

    }

    @Given("the total points that the job would give out is not greater than the amount of points I have")
    public void total_point_value_valid() {

    }

    @When("I try to post the job")
    public void post_job() {

    }

    @Then("the job is successfully posted")
    public void job_posted_successfully() {

    }

    @Then("the correct number of points are deducted from my total")
    public void points_deducted_correctly() {

    }

    @Given("I am a worker for a posted job")
    public void set_as_worker_for_job() {

    }

    @When("the owner of that job marks the job as 'completed'")
    public void worked_job_marked_as_completed() {

    }

    @Then("I receive the amount of points owed to me by that job")
    public void created_new_job() {

    }
}
