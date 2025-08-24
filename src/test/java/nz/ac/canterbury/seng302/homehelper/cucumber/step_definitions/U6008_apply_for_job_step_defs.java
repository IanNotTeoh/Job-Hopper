package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.repository.JobApplicationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.JOB_ALREADY_APPLIED;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U6008_apply_for_job_step_defs {
    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private RenovationService renovationService;
    @Autowired
    private JobApplicationRepository jobApplicationRepository;
    @Autowired
    private JobPostingRepository jobPostingRepository;
    @Autowired
    private SessionValidator sessionValidator;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private CucumberTestContext cucumberTestContext;

    @Before("@post-application")
    public void setupMockMvc() {
        userRepository.deleteAll();
        cucumberTestContext.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(anyLong(), anyLong())).thenReturn(true);
    }

    @After("@post-application")
    public void cleanUpApplication() {
        List<JobPosting> postings = jobPostingRepository.findAll();
        for (JobPosting posting : postings) {
            posting.setJobApplications(new ArrayList<>());
            jobPostingRepository.save(posting);
        }
        jobApplicationRepository.deleteAll();
    }

    @Given("I navigate to the job posting page")
    public void iAmOnTheJobPostingPage() throws Exception {
        when(sessionValidator.doesUserOwnThisJob(anyLong(), anyLong())).thenReturn(true);

        cucumberTestContext.mockMvc.perform(MockMvcRequestBuilders.get(
                        "/renovation/" + cucumberTestContext.otherUser.getUid() +
                                "/job/" + cucumberTestContext.jobPostingByOtherUser.getAssociatedJob().getJobId()
                ).with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
    }

    @When("I submit an application with a message longer than 150 characters")
    public void iSubmitAnApplicationWithAMessageLongerThan150Characters() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(MockMvcRequestBuilders.post(
                                "/job/" + cucumberTestContext.jobPostingByOtherUser.getAssociatedJob().getJobId() +
                                        "/application/" + cucumberTestContext.currentUser.getUid()
                        ).param("messageApplication", "I want to help with this job!".repeat(150))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Then("I see an error message in Json {string}")
    public void iSeeAnErrorMessageInJson(String expectedMessage) throws Exception {

        String jsonResponse = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(jsonResponse);
        JsonNode errorsNode = root.path("errors").path("jobApplicationMessageError");
        String actualMessage = errorsNode.asText();
        Assertions.assertEquals(expectedMessage, actualMessage,
                "Expected error message does not match actual.");
    }

    @Given("I have already applied for a job")
    public void i_have_already_applied_for_a_job() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(MockMvcRequestBuilders.post(
                                "/job/" + cucumberTestContext.jobPostingByOtherUser.getAssociatedJob().getJobId() +
                                        "/application/" + cucumberTestContext.currentUser.getUid()
                        ).param("messageApplication", "I can help!")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
    }

    @When("I attempt to apply again")
    public void i_attempt_to_apply_again() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(MockMvcRequestBuilders.post(
                                "/job/" + cucumberTestContext.jobPostingByOtherUser.getAssociatedJob().getJobId() +
                                        "/application/" + cucumberTestContext.currentUser.getUid()
                        ).param("messageApplication", "Let me apply again!")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Then("I cannot apply again and am shown an already applied error message")
    public void i_cannot_apply_again() throws UnsupportedEncodingException {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, containsString(JOB_ALREADY_APPLIED));
    }
}
