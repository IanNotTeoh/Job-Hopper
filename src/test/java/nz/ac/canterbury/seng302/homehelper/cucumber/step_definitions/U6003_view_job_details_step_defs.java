package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.SubscriptionRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U6003_view_job_details_step_defs {

    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private UserService userService;
    @Autowired
    private JobService jobService;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private SessionValidator sessionValidator;
    @Autowired
    private CucumberTestContext cucumberTestContext;
    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Before("@job-details")
    public void setupMockMvc() {
        subscriptionRepository.deleteAll();
        userRepository.deleteAll();

        cucumberTestContext.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(anyLong(), anyLong())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisJob(anyLong(), anyLong())).thenReturn(true);
    }

    @After("@job-details")
    public void cleanUp() {
        subscriptionRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Given("I am logged in as a user with a renovation that has a job")
    public void i_am_logged_in_as_a_user_with_renovation_that_has_a_job() throws Exception {
        userRepository.deleteAll();
        SecurityContextHolder.clearContext();
        UserProfile validUser = new UserProfile("John", "Cucumber", "test@gmail.com", "1234Test!", 50L);
        cucumberTestContext.currentUser = userService.addUser(validUser);
        SecurityContextHolder.getContext().setAuthentication(authenticationManager.authenticate(new UsernamePasswordAuthenticationToken("test@gmail.com", "1234Test!")));

        cucumberTestContext.currentRenovation = new RenovationRecord("Test Renovation", "A renovation description", cucumberTestContext.currentUser);
        RenovationRecord savedRenovation = renovationService.newRenovationRecord(cucumberTestContext.currentRenovation);

        renovationService.updateRoomsSafely(savedRenovation, List.of("room1"));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String dueDate = LocalDate.now().plusDays(1).format(formatter);
        cucumberTestContext.currentJob = jobService.createJob("jobName", "description", savedRenovation.getRooms(), dueDate, savedRenovation);
        cucumberTestContext.currentJob.setLocation(new Location(null, "suburbTest", "cityTest", null, null));
        jobService.updateJob(cucumberTestContext.currentJob);

        cucumberTestContext.currentRenovation = renovationService.getAllRenovationRecords(cucumberTestContext.currentUser.getUid().intValue()).getFirst();
    }

    @Given("I am on the jobs tab of my renovation")
    public void i_am_on_the_jobs_tab_of_my_renovation() throws Exception {

        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(MockMvcRequestBuilders.get("/renovation/" + cucumberTestContext.currentUser.getUid() + "/view/" + cucumberTestContext.currentRenovation.getRenovationId())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Given("the renovation has at least one job")
    public void the_renovation_has_at_least_one_job() throws Exception {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("aria-labelledby=\"jobs-tab\""));
        assertThat(content, containsString("id=\"jobCard\""));

        int jobsTabIndex = content.indexOf("aria-labelledby=\"jobs-tab\"");
        int jobCardIndex = content.indexOf("id=\"jobCard\"");
        assertTrue(jobsTabIndex < jobCardIndex);
    }

    @When("I am on the job details page")
    public void i_am_on_the_job_details_page() throws Exception {
        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(MockMvcRequestBuilders.get("/renovation/" + cucumberTestContext.currentUser.getUid() +
                                "/job/" + cucumberTestContext.currentJob.getJobId())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Then("I am taken to the details page of that job")
    public void i_am_taken_to_the_details_page_of_that_job() throws Exception {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("<title>Job Details</title>"));
    }

    @Then("I can see the job name, job rooms, icon, due date, location and optionally an image, if supplied")
    public void then_i_can_see_the_job_name_job_rooms_icon_due_date_location_and_optionally_an_image_if_supplied() throws Exception {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, containsString(cucumberTestContext.currentJob.getName() + " Details"));
        assertThat(content, containsString(cucumberTestContext.currentJob.getRooms().getFirst().getName()));
        assertThat(content, containsString(cucumberTestContext.currentJob.getName() + " Details"));
        assertThat(content, containsString("suburbTest"));
        assertThat(content, containsString("cityTest"));
        assertThat(content, containsString((cucumberTestContext.currentJob.getIconClass() == null) ? "hammer" : cucumberTestContext.currentJob.getIconClass()));
        assertThat(content, containsString(cucumberTestContext.currentJob.getDueDate().format(DateTimeFormatter.ofPattern("d MMM uuuu", Locale.ENGLISH))));
        assertThat(content, containsString("default_profile.png"));
    }

    @Then("I can see an ‘Edit’ button that brings me to a form for editing the job")
    public void i_can_see_an_edit_button_that_brings_me_to_a_form_for_editing_the_job() throws Exception {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("Edit Job"));

        when(sessionValidator.doesUserOwnThisJob(anyLong(), anyLong())).thenReturn(true);

        cucumberTestContext.currentMvcResult = cucumberTestContext.mockMvc.perform(MockMvcRequestBuilders.get("/renovation/" + cucumberTestContext.currentUser.getUid() +
                                "/job/edit/" + cucumberTestContext.currentRenovation.getRenovationId() + "/" + cucumberTestContext.currentJob.getJobId())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Then("I can see the name and the icon of the user who the job belongs to")
    public void i_can_see_the_name_and_the_icon_of_the_user_who_the_job_belongs_to() throws Exception {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("bi-hammer"));
        assertThat(content, containsString(cucumberTestContext.currentUser.getFirstName()));
        assertThat(content, containsString(cucumberTestContext.currentUser.getLastName()));
    }

    @Then("I can see a list of my jobs each showing an image \\(or a default one if missing), the job name, due date, and an icon")
    public void i_can_see_a_list_of_my_jobs_each_showing_an_image_or_a_default_one_if_missing_the_job_name_due_date_and_an_icon() throws Exception {
        String content = cucumberTestContext.currentMvcResult.getResponse().getContentAsString();
        assertThat(content, containsString(cucumberTestContext.currentJob.getName()));
        assertThat(content, containsString("default_profile.png"));
        assertThat(content, containsString(cucumberTestContext.currentJob.getDueDate().format(DateTimeFormatter.ofPattern("d MMM uuuu", Locale.ENGLISH))));
        assertThat(content, containsString("bi-hammer"));
    }
}
