package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@Tag("@reject-accept-applicant")
@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U60010_reject_approve_applicants_step_defs {

    @Autowired
    private SessionValidator sessionValidator;
    @Autowired
    private CucumberTestContext cucumberTestContext;
    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private JobService jobService;
    @Autowired
    private JobPostingService jobPostingService;


    private MockMvc mockMvc;

    @Before("@reject-accept-applicant")
    public void setupMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
        when(sessionValidator.isUserAuthenticated()).thenReturn(true);
        when(sessionValidator.doesUserOwnThisJob(anyLong(), anyLong())).thenReturn(true);
    }

    @Then("I can see buttons on each applicant's entry for accepting or rejecting each one")
    public void i_can_see_buttons_on_each_applicant_s_entry_for_accepting_or_rejecting_each_one() throws Exception {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("Approve"));
        assertThat(content, containsString("Reject"));
    }

    @When("I click the reject button for an applicant")
    public void i_click_the_reject_button_for_an_applicant() throws Exception {
        // Can't click the button since it runs JS not a request, so I checked the wiring up is correct.
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("data-bs-toggle=\"modal\""));
        assertThat(content, containsString("data-bs-target=\"#rejectModal-"));
        assertThat(content, containsString("id=\"rejectModal-"));
    }

    @Then("I can see a confirmation popup asking me whether I want to reject their application")
    public void i_can_see_a_confirmation_popup_asking_me_whether_i_want_to_reject_their_application() throws Exception {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("id=\"rejectModal"));
        assertThat(content, containsString("Reject Applicant</h5>"));
    }

    @Then("I can see reject and cancel buttons")
    public void i_can_see_reject_button_and_cancel_buttons() throws Exception {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("type=\"submit\">Reject</button>"));
        assertThat(content, containsString("type=\"button\">Cancel"));
    }

    @When("I click the reject button as confirmation")
    public void i_click_the_reject_button_as_confirmation() throws Exception {
        cucumberTestContext.currentJob = jobService.getOneJob(cucumberTestContext.currentJob.getJobId()).orElseThrow();
        cucumberTestContext.postedJob = jobPostingService.getJobPostingByJobId(cucumberTestContext.postedJob.getJobPostingId()).orElseThrow();
        String request = "/job/{jobPostingId}/{ownerId}/reject/applicant/{applicationId}";
        cucumberTestContext.currentMvcResult = mockMvc.perform(MockMvcRequestBuilders.post(request,
                                cucumberTestContext.postedJob.getJobPostingId(),
                                cucumberTestContext.currentUser.getUid(),
                                cucumberTestContext.postedJob.getJobApplications().getFirst().getJobApplicationId())
                        .with(csrf()))
                .andExpect(status().isFound())
                .andReturn();
    }

    @Then("the applicant is removed from the list of applicants")
    public void the_popup_is_closed_and_the_applicant_is_removed_from_the_list_of_applicants() {
        cucumberTestContext.currentJob = jobService.getOneJob(cucumberTestContext.currentJob.getJobId()).orElseThrow();
        cucumberTestContext.postedJob = jobPostingService.getJobPostingByJobId(cucumberTestContext.postedJob.getJobPostingId()).orElseThrow();
        Assertions.assertEquals(0, cucumberTestContext.currentJob.getJobPosting().getJobApplications().size());
    }

    @When("I click the cancel button on reject confirmation")
    public void i_click_the_cancel_button_on_reject_confirmation() {
        // Not testable with MockMVC (JavaScript running required)
    }

    @Then("the popup is closed")
    public void the_popup_is_closed() {
        // Not testable with MockMVC (JavaScript running required)
    }

    @When("I click the approve button for an applicant")
    public void i_click_the_approve_button_for_an_applicant() throws Exception {
        // Can't click the button since it runs JS not a request, so I checked the wiring up is correct.
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("data-bs-toggle=\"modal\""));
        assertThat(content, containsString("data-bs-target=\"#approveModal-"));
        assertThat(content, containsString("id=\"approveModal-"));
    }

    @Then("I can see a confirmation popup asking me whether I want to accept their application")
    public void i_can_see_a_confirmation_popup_asking_me_whether_i_want_to_accept_their_application() throws Exception {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("id=\"approveModal"));
        assertThat(content, containsString("Accept Applicant</h5>"));
    }

    @Then("I can see accept and cancel buttons")
    public void i_can_see_accept_button_and_cancel_buttons() throws Exception {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("type=\"submit\">Accept</button>"));
        assertThat(content, containsString("type=\"button\">Cancel"));
    }


    @Given("the job still needs more workers")
    public void the_job_still_needs_more_workers() {
        cucumberTestContext.currentJob = jobService.getOneJob(cucumberTestContext.currentJob.getJobId()).orElseThrow();
        cucumberTestContext.postedJob = jobPostingService.getJobPostingByJobId(cucumberTestContext.postedJob.getJobPostingId()).orElseThrow();
        Assertions.assertTrue(cucumberTestContext.postedJob.getRequestedPeople() > cucumberTestContext.postedJob.getJobWorkers().size());
    }

    @When("I click the accept button as confirmation")
    public void i_click_the_accept_button_as_confirmation() throws Exception {
        cucumberTestContext.currentJob = jobService.getOneJob(cucumberTestContext.currentJob.getJobId()).orElseThrow();
        cucumberTestContext.postedJob = jobPostingService.getJobPostingByJobId(cucumberTestContext.postedJob.getJobPostingId()).orElseThrow();
        String request = "/job/{jobPostingId}/{ownerId}/accept/applicant/{applicantId}/{applicationId}";
        cucumberTestContext.currentMvcResult = mockMvc.perform(MockMvcRequestBuilders.post(request,
                                cucumberTestContext.postedJob.getJobPostingId(),
                                cucumberTestContext.currentUser.getUid(),
                                cucumberTestContext.otherUser.getUid(),
                                cucumberTestContext.postedJob.getJobApplications().getFirst().getJobApplicationId())
                        .with(csrf()))
                .andExpect(status().isFound())
                .andReturn();

        String redirectedUrl = cucumberTestContext.currentMvcResult.getResponse().getRedirectedUrl();
        if (redirectedUrl != null) {
            cucumberTestContext.currentMvcResult = mockMvc.perform(MockMvcRequestBuilders.get(redirectedUrl).with(csrf()))
                    .andExpect(status().isOk())
                    .andReturn();
        }
    }


    @Then("the accepted worker is highlighted as selected in the applicants list")
    public void the_accepted_worker_is_highlighted_as_selected_in_the_applicants_list() throws Exception {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("accepted-applicant"));
    }

    @Then("the remaining applicants stay in the list of applicants")
    public void the_remaining_applicants_stay_in_the_list_of_applicants() {
        cucumberTestContext.currentJob = jobService.getOneJob(cucumberTestContext.currentJob.getJobId()).orElseThrow();
        cucumberTestContext.postedJob = jobPostingService.getJobPostingByJobId(cucumberTestContext.postedJob.getJobPostingId()).orElseThrow();
        Assertions.assertEquals(1, cucumberTestContext.postedJob.getJobApplications().size());
    }

    @When("I click the cancel button on approve confirmation")
    public void i_click_the_cancel_button_on_approve_confirmation() {
        // Not testable with MockMVC (JavaScript running required)
    }
}
