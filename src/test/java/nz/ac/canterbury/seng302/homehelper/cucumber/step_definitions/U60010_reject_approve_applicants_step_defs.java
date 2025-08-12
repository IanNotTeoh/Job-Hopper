package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;


@Tag("reject-accept-applicant")
@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U60010_reject_approve_applicants_step_defs {

    @Autowired
    private SessionValidator sessionValidator;
    @Autowired
    private CucumberTestContext cucumberTestContext;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @Before
    public void setupMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
        when(sessionValidator.isUserAuthenticated()).thenReturn(true);
    }

    @Then("I can see buttons on each applicant's entry for accepting or rejecting each one")
    public void i_can_see_buttons_on_each_applicant_s_entry_for_accepting_or_rejecting_each_one() throws Exception {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("Approve"));
        assertThat(content, containsString("Reject"));
    }

    @When("I click the reject button for an applicant")
    public void i_click_the_reject_button_for_an_applicant() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("I can see a confirmation popup asking me whether I want to reject their application")
    public void i_can_see_a_confirmation_popup_asking_me_whether_i_want_to_reject_their_application() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("I can see reject and cancel buttons")
    public void i_can_see_reject_button_and_cancel_buttons() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @When("I click the reject button as confirmation")
    public void i_click_the_reject_button_as_confirmation() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("the applicant is removed from the list of applicants")
    public void the_popup_is_closed_and_the_applicant_is_removed_from_the_list_of_applicants() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @When("I click the cancel button on reject confirmation")
    public void i_click_the_cancel_button_on_reject_confirmation() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("the popup is closed")
    public void the_popup_is_closed() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @When("I click the approve button for an applicant")
    public void i_click_the_approve_button_for_an_applicant() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("I can see a confirmation popup asking me whether I want to accept their application")
    public void i_can_see_a_confirmation_popup_asking_me_whether_i_want_to_accept_their_application() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("I can see accept and cancel buttons")
    public void i_can_see_accept_button_and_cancel_buttons() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Given("the job still needs more workers")
    public void the_job_still_needs_more_workers() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @When("I click the accept button as confirmation")
    public void i_click_the_accept_button_as_confirmation() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("the accepted worker is highlighted as selected")
    public void the_accepted_worker_is_highlighted_as_selected() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("the remaining applicants stay in the list of applicants")
    public void the_remaining_applicants_stay_in_the_list_of_applicants() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @When("I click the cancel button on approve confirmation")
    public void i_click_the_cancel_button_on_approve_confirmation() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

}
