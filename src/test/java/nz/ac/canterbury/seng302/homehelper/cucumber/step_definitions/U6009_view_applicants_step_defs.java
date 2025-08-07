package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.dto.JobApplicationDTO;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U6009_view_applicants_step_defs {
    @Autowired
    private SessionValidator sessionValidator;
    @Autowired
    private CucumberTestContext cucumberTestContext;

    @Before
    public void setupMockMvc() {
        when(sessionValidator.isUserLoggedInCheckinItsOwnData(anyLong())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(anyLong(), anyLong())).thenReturn(true);
    }

    @Then("I see a view applicants tab")
    public void i_see_a_view_applicants_tab() throws Exception {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("View Applicants"));
    }

    @Then("I cannot see a view applicants tab")
    public void i_cannot_see_a_view_applicants_tab() throws Exception {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, not(containsString("View Applicants")));
    }

    @When("I click on the view applicants tab")
    public void i_click_on_the_view_applicants_tab() {
        Assertions.assertTrue(true);
    }

    @When("there are no applicants for my job")
    public void there_are_no_applicants_for_my_job() {
        Assertions.assertTrue(cucumberTestContext.postedJob.getJobApplications().isEmpty());
    }

    @Then("I can see the applicant information and their application message if they provided one")
    public void i_can_see_the_applicant_information_and_message_if_they_provided_one() {
        List<JobApplicationDTO> jobApplicationDTOS = (List<JobApplicationDTO>) Objects.requireNonNull(cucumberTestContext.currentMvcResult.getModelAndView()).getModel().get("jobPostingApplicants");
        Assertions.assertNotNull(jobApplicationDTOS);
        Assertions.assertFalse(jobApplicationDTOS.isEmpty());
        JobApplicationDTO jobApplicationDTO = jobApplicationDTOS.getFirst();
        Assertions.assertEquals(cucumberTestContext.otherUser.getUid(), jobApplicationDTO.getApplicant().getUid());
        Assertions.assertEquals("I have applied for your job", jobApplicationDTO.getApplicationMessage());
    }

    @Then("a message saying that there are no applicants are shown.")
    public void no_applicants_message_is_shown() throws Exception {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("There are no applicants for this job so far."));
    }

    @Then("I can see the applicant are sorted by most recent")
    public void i_can_see_the_applicant_are_sorted_by_most_recent() {
        List<JobApplicationDTO> jobApplicationDTOS = (List<JobApplicationDTO>) Objects.requireNonNull(cucumberTestContext.currentMvcResult.getModelAndView()).getModel().get("jobPostingApplicants");
        Assertions.assertNotNull(jobApplicationDTOS);
        Assertions.assertFalse(jobApplicationDTOS.isEmpty());
        JobApplicationDTO jobApplicationDTO = jobApplicationDTOS.getFirst();
        Assertions.assertEquals(cucumberTestContext.otherUser.getUid(), jobApplicationDTO.getApplicant().getUid());
        Assertions.assertEquals("I have applied for your job most recently", jobApplicationDTO.getApplicationMessage());
    }
}
