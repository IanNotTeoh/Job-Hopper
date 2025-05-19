package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import io.cucumber.spring.CucumberContextConfiguration;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationTaskController;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.*;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@CucumberContextConfiguration
@SpringBootTest
public class U14_edit_renovation_task_step_defs {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private SendEmailService sendEmailService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RenovationTaskController renovationTaskController;
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private RoomRepository roomRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private TaskService taskService;
    @Autowired
    private LocationService locationService;
    @Autowired
    private AuthenticationManager authenticationManager;

    private UserProfile currentUser;
    private RenovationRecord currentRenovation;
    private Task currentTask;
    private MvcResult mvcResult;

    private MockMvc mockMvc;

    @MockBean
    private SessionValidator sessionValidator;

    @Before
    public void setupMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(anyLong(), anyLong())).thenReturn(true);
    }


    @Given("I am logged in as a user with renovation tasks")
    public void i_am_logged_in_as_a_user_with_renovation_and_tasks() throws Exception {
        currentUser = new UserProfile("TestUser", "Test", "test@example.com", "Password123!");
        userService.addUser(currentUser);

        var authToken = new UsernamePasswordAuthenticationToken(currentUser.getEmail(), "Password123!");
        var authentication = authenticationManager.authenticate(authToken);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        currentRenovation = new RenovationRecord("Test Renovation", "A renovation description", currentUser);
        renovationService.newRenovationRecord(currentRenovation);

        List<Room> roomsList = new ArrayList<>();

        String taskName = "Test Task";
        String taskDescription = "Test task description";
        String dueDate = LocalDate.now().plusDays(10).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        currentTask = taskService.createTask(taskName, taskDescription, roomsList, dueDate, currentRenovation);
    }


    @When("I view the renovation record details page")
    public void i_view_the_renovation_record_details_page() throws Exception {
        System.out.println("Tasks returned: " + taskRepository.findAllTasksByRecord(currentRenovation.getRenovationId()));
        mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/renovation/" + currentUser.getUid() + "/view/" + currentRenovation.getRenovationId())
                    .with(csrf())
                    .param("pageNo", "0")
                    .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Then("I see the list of tasks with name, default image, description and due date")
    public void i_see_tasks_with_correct_details() throws Exception {
        String content = mvcResult.getResponse().getContentAsString();
        assertThat(content, containsString(currentTask.getName()));
        assertThat(content, containsString("css/images/default_profile.png"));
        assertThat(content, containsString(currentTask.getDescription()));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM uuuu", Locale.ENGLISH);
        String expectedDate = currentTask.getDueDate().format(formatter);
        assertThat(content, containsString(expectedDate));
    }

    @When("I click the Edit task button for the task")
    public void i_click_edit_task_button() throws Exception {
        mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/renovation/" + currentUser.getUid() + "/task/edit/"
                        + currentRenovation.getRenovationId() + "/" + currentTask.getTaskId()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("taskName", currentTask.getName()))
                .andExpect(model().attribute("taskDescription", currentTask.getDescription()))
                .andReturn();
    }

    @When("I submit the edit task form with valid data name {string}, description {string}, and due date {string}")
    public void i_submit_edit_task_form_valid(String name, String description, String dueDate) throws Exception {
        mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/renovation/" + currentUser.getUid() + "/task/edit/"
                                + currentRenovation.getRenovationId() + "/" + currentTask.getTaskId())
                        .param("taskName", name)
                        .param("taskDescription", description)
                        .param("date", dueDate))
                .andReturn();
    }

    @Then("I am redirected back to the renovation record details page")
    public void i_am_redirected_to_renovation_record_details() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/renovation/" + currentUser.getUid() + "/view/" + currentRenovation.getRenovationId()))
                .andExpect(status().isOk());
    }

    @When("I submit the edit task form with invalid name {string}")
    public void i_submit_edit_task_form_invalid_name(String invalidName) throws Exception {
        mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/renovation/" + currentUser.getUid() + "/task/edit/"
                                + currentRenovation.getRenovationId() + "/" + currentTask.getTaskId())
                        .param("taskName", invalidName)
                        .param("taskDescription", "Valid description")
                        .param("date", LocalDate.now().plusDays(1).toString()))
                .andReturn();
    }

    @Then("I see an error message {string} for the task name")
    public void i_see_error_message_for_task_name(String errorMessage) throws Exception {
        String content = mvcResult.getResponse().getContentAsString();
        assertThat(content, containsString(errorMessage));
    }

    // Additional steps can be added similarly for description validation, due date format, past date checks, etc.
}