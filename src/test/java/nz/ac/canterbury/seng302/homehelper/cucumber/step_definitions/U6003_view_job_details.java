package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U6003_view_job_details {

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
    private UserProfile currentUser;
    private RenovationRecord currentRenovation;
    private MvcResult mvcResult;
    private MockMvc mockMvc;

    @Before
    public void setupMockMvc() {
        userRepository.deleteAll();

        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(anyLong(), anyLong())).thenReturn(true);
    }

    @Given("I am logged in as a user with a renovation that has a job")
    public void i_am_logged_in_as_a_user_with_renovation_that_has_a_job() throws Exception {
        userRepository.deleteAll();
        SecurityContextHolder.clearContext();
        UserProfile validUser = new UserProfile("John", "Cucumber", "test@gmail.com", "1234Test!");
        this.currentUser = userService.addUser(validUser);
        SecurityContextHolder.getContext().setAuthentication(authenticationManager.authenticate(new UsernamePasswordAuthenticationToken("test@gmail.com", "1234Test!")));

        currentRenovation = new RenovationRecord("Test Renovation", "A renovation description", currentUser);
        RenovationRecord savedRenovation = renovationService.newRenovationRecord(currentRenovation);

        renovationService.updateRoomsSafely(savedRenovation, List.of("room1"));
        jobService.createJob("jobName", "description", savedRenovation.getRooms(), LocalDate.now().plusDays(1).toString(), savedRenovation);

        currentRenovation = renovationService.getAllRenovationRecords(currentUser.getUid().intValue()).getFirst();
    }

    @Given("I am on the jobs tab of my renovation")
    public void i_am_on_the_jobs_tab_of_my_renovation() throws Exception {

        mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/renovation/" + currentUser.getUid() + "/view/" + currentRenovation.getRenovationId())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Given("the renovation has at least one job")
    public void the_renovation_has_at_least_one_job() throws Exception {
        String content = mvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("aria-labelledby=\"jobs-tab\""));
        assertThat(content, containsString("id=\"jobCard\""));

        int jobsTabIndex = content.indexOf("aria-labelledby=\"jobs-tab\"");
        int jobCardIndex = content.indexOf("id=\"jobCard\"");
        assertTrue(jobsTabIndex < jobCardIndex);
    }

    @When("I click on a job")
    public void i_click_on_a_job() throws Exception {
        when(sessionValidator.doesUserOwnThisJob(anyLong(), anyLong())).thenReturn(true);

        mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/renovationjob/" + currentUser.getUid() +
                                "/" + currentRenovation.getJobs().getFirst().getJobId())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Then("I am taken to the details page of that job")
    public void i_am_taken_to_the_details_page_of_that_job() throws Exception {
        String content = mvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("<title>Job Details</title>"));
    }
}
