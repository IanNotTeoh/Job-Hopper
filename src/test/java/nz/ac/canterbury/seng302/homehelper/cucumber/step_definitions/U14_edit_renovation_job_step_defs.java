package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationJobController;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.*;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


public class U14_edit_renovation_job_step_defs {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private SendEmailService sendEmailService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RenovationJobController renovationJobController;
    @Autowired
    private JobRepository jobRepository;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private RoomRepository roomRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private JobService jobService;
    @Autowired
    private LocationService locationService;
    @Autowired
    private AuthenticationManager authenticationManager;

    private UserProfile currentUser;
    private RenovationRecord currentRenovation;
    private Job currentJob;
    private MvcResult mvcResult;

    private MockMvc mockMvc;

    @Autowired
    private SessionValidator sessionValidator;


    @Before
    public void setupMockMvc() {
        userRepository.deleteAll();

        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(anyLong(), anyLong())).thenReturn(true);
    }


    @Given("I am logged in as a user with renovation jobs")
    public void i_am_logged_in_as_a_user_with_renovation_and_jobs() throws Exception {
        currentUser = new UserProfile("TestUser", "Test", "test@example.com", "Password123!");
        userService.addUser(currentUser);

        var authToken = new UsernamePasswordAuthenticationToken(currentUser.getEmail(), "Password123!");
        var authentication = authenticationManager.authenticate(authToken);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        currentRenovation = new RenovationRecord("Test Renovation", "A renovation description", currentUser);
        renovationService.newRenovationRecord(currentRenovation);

        List<Room> roomsList = new ArrayList<>();

        String jobName = "Test Job";
        String jobDescription = "Test job description";
        String dueDate = LocalDate.now().plusDays(10).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        currentJob = jobService.createJob(jobName, jobDescription, roomsList, dueDate, currentRenovation);
    }


    @When("I view the renovation record details page")
    public void i_view_the_renovation_record_details_page() throws Exception {
        System.out.println("Jobs returned: " + jobRepository.findAllJobsByRecord(currentRenovation.getRenovationId()));
        mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/renovation/" + currentUser.getUid() + "/view/" + currentRenovation.getRenovationId())
                        .with(csrf())
                        .param("pageNo", "0")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Then("I see the list of jobs with name, default image, description and due date")
    public void i_see_jobs_with_correct_details() throws Exception {
        String content = mvcResult.getResponse().getContentAsString();
        assertThat(content, containsString(currentJob.getName()));
        assertThat(content, containsString("css/images/default_profile.png"));
        assertThat(content, containsString(currentJob.getDescription()));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMM uuuu", Locale.ENGLISH);
        String expectedDate = currentJob.getDueDate().format(formatter);
        assertThat(content, containsString(expectedDate));
    }

    @Then("I see the edit job form pre-filled with current job name and description")
    public void i_see_edit_job_form_prefilled() throws Exception {
        String content = mvcResult.getResponse().getContentAsString();
        assertThat(content, containsString(currentJob.getName()));
        assertThat(content, containsString(currentJob.getDescription()));
    }


    @When("I click the Edit job button for the job")
    public void i_click_edit_job_button() throws Exception {
        mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/renovation/" + currentUser.getUid() + "/job/edit/"
                        + currentRenovation.getRenovationId() + "/" + currentJob.getJobId()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("jobName", currentJob.getName()))
                .andExpect(model().attribute("jobDescription", currentJob.getDescription()))
                .andReturn();
    }

    @When("I submit the edit job form with valid data name {string}, description {string}, and due date {string}")
    public void i_submit_edit_job_form_valid(String name, String description, String dueDate) throws Exception {
        mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/renovation/" + currentUser.getUid() + "/job/edit/"
                                + currentRenovation.getRenovationId() + "/" + currentJob.getJobId())
                        .param("jobName", name)
                        .param("jobDescription", description)
                        .param("date", dueDate))
                .andReturn();
    }

    @Then("I am redirected back to the renovation record details page")
    public void i_am_redirected_to_renovation_record_details() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/renovation/" + currentUser.getUid() + "/view/" + currentRenovation.getRenovationId())
                        .with(csrf()))
                .andExpect(status().isOk());
    }

    @When("I submit the edit job form with invalid name {string}")
    public void i_submit_edit_job_form_invalid_name(String invalidName) throws Exception {
        mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/renovation/" + currentUser.getUid() + "/job/edit/"
                                + currentRenovation.getRenovationId() + "/" + currentJob.getJobId())
                        .param("jobName", invalidName)
                        .param("jobDescription", "Valid description")
                        .param("date", LocalDate.now().plusDays(1).toString()))
                .andReturn();
    }

    @Then("I see an error message {string} for the job name")
    public void i_see_error_message_for_job_name(String errorMessage) throws Exception {
        String content = mvcResult.getResponse().getContentAsString();
        assertThat(content, containsString(errorMessage));
    }

    @When("I submit the edit job form with description {string}")
    public void i_submit_edit_job_form_invalid_description(String description) throws Exception {
        mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/renovation/" + currentUser.getUid() + "/job/edit/"
                                + currentRenovation.getRenovationId() + "/" + currentJob.getJobId())
                        .param("jobName", "Valid Name")
                        .param("jobDescription", description)
                        .param("date", LocalDate.now().plusDays(1).toString()))
                .andReturn();
    }

    @When("I submit the edit job form with due date {string}")
    public void i_submit_edit_job_form_invalid_due_date(String date) throws Exception {
        mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/renovation/" + currentUser.getUid() + "/job/edit/"
                                + currentRenovation.getRenovationId() + "/" + currentJob.getJobId())
                        .param("jobName", "Valid Name")
                        .param("jobDescription", "Valid Description")
                        .param("date", date))
                .andReturn();
    }

    @Then("I see an error message {string} for the due date")
    public void i_see_error_message_for_due_date(String errorMessage) throws Exception {
        String content = mvcResult.getResponse().getContentAsString();
        assertThat(content, containsString(errorMessage));
    }

    @When("I submit the edit job form with name {string}, description of 513 characters, and due date {string}")
    public void i_submit_edit_form_with_long_description(String name, String dueDate) throws Exception {
        String longDescription = "a".repeat(513);
        mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/renovation/" + currentUser.getUid() + "/job/edit/"
                                + currentRenovation.getRenovationId() + "/" + currentJob.getJobId())
                        .param("jobName", name)
                        .param("jobDescription", longDescription)
                        .param("date", dueDate))
                .andReturn();
    }

    @Then("I see an error message {string} for the job description")
    public void i_see_error_message_for_job_description(String errorMessage) throws Exception {
        String content = mvcResult.getResponse().getContentAsString();
        assertThat(content, containsString(errorMessage));
    }

    @Then("I see a description character counter")
    public void i_see_description_character_counter() throws Exception {
        String content = mvcResult.getResponse().getContentAsString();
        assertThat(content, containsString("id=\"counter\""));
        assertThat(content, containsString("/ 512"));
    }

    @Then("I see only the rooms related to the renovation")
    public void i_see_only_renovation_rooms() throws Exception {
        String content = mvcResult.getResponse().getContentAsString();
        for (Room room : currentRenovation.getRooms()) {
            assertThat(content, containsString(room.getName()));
        }
    }

    @When("I click Cancel button")
    public void i_click_cancel_button() throws Exception {
        mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/renovation/" + currentUser.getUid() + "/view/" + currentRenovation.getRenovationId())
                        .with(csrf()))
                .andReturn();
    }

    @Then("the job is not updated")
    public void the_job_is_not_updated() {
        Job fetchedJob = jobRepository.findById(currentJob.getJobId()).get();
        assertThat(fetchedJob.getName(), containsString(currentJob.getName()));
        assertThat(fetchedJob.getDescription(), containsString(currentJob.getDescription()));
    }


}