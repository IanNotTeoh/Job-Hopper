package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.dto.JobApplicationDTO;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.Objects;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U6009_view_applicants_step_defs {
    @Autowired
    private SessionValidator sessionValidator;
    @Autowired
    private CucumberTestContext cucumberTestContext;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private UserRepository userRepository;

    @Before("@view-applicants")
    public void setupMockMvc() {
        cucumberTestContext.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).apply(springSecurity()).build();

        when(sessionValidator.isUserLoggedIn(anyLong())).thenAnswer(invocation -> {
            Long id = invocation.getArgument(0);
            return id.equals(cucumberTestContext.currentUser.getUid());
        });
        when(sessionValidator.isUserAuthenticated()).thenReturn(true);
        when(sessionValidator.doesUserOwnThisJob(anyLong(), anyLong())).thenReturn(true);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        cucumberTestContext.currentUser.getEmail(),
                        "Password123!", // or whatever dummy value you use
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))
                )
        );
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

    @And("I click on the applicant’s information")
    public void i_click_on_the_applicant_information() throws Exception {
//        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(false);
        String refererUrl = "/local/renovation/job/"
                + cucumberTestContext.postedJob.getAssociatedJob().getJobId()
                + "#viewApplicants";
        System.out.println("current user: " + cucumberTestContext.currentUser.getUid());
        System.out.println("other user: " + cucumberTestContext.otherUser.getUid());
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(
                        MockMvcRequestBuilders.get("/profile/{id}", cucumberTestContext.otherUser.getUid())
                                .with(csrf())
                                .header("Referer", refererUrl))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Then("I am taken to the applicant’s profile page without being able to edit it")
    public void i_am_taken_to_the_applicant_profile_page_without_being_able_to_edit_it() {
        ModelAndView model = cucumberTestContext.currentMvcResult.getModelAndView();
        Assertions.assertNotNull(model);
        System.out.println(model.getViewName());
        System.out.println(model.getModel().get("myProfile").getClass());
        Assertions.assertEquals(false, model.getModel().get("myProfile"));
        Assertions.assertEquals(model.getModel().get("firstName"), cucumberTestContext.otherUser.getFirstName());
        Assertions.assertEquals(model.getModel().get("lastName"), cucumberTestContext.otherUser.getLastName());
        Assertions.assertEquals(model.getModel().get("email"), cucumberTestContext.otherUser.getEmail());
        Assertions.assertEquals(true, model.getModel().get("fromJobDetail"));
    }

    @Then("I am taken to the applicant’s profile page with a button to return to the job’s “View Applicants” section")
    public void i_am_taken_to_the_applicant_profile_page_with_button_return_to_job_view_applicants_section() {
        ModelAndView model = cucumberTestContext.currentMvcResult.getModelAndView();
        Assertions.assertNotNull(model);
        Assertions.assertEquals(false, model.getModel().get("myProfile"));
        Assertions.assertEquals(model.getModel().get("firstName"), cucumberTestContext.otherUser.getFirstName());
        Assertions.assertEquals(model.getModel().get("lastName"), cucumberTestContext.otherUser.getLastName());
        Assertions.assertEquals(model.getModel().get("email"), cucumberTestContext.otherUser.getEmail());
        Assertions.assertEquals(true, model.getModel().get("fromJobDetail"));
        Assertions.assertEquals(
                "/local/renovation/job/" + cucumberTestContext.postedJob.getAssociatedJob().getJobId() + "#viewApplicants",
                model.getModel().get("backLink")
        );

    }
}
