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
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@CucumberContextConfiguration
@SpringBootTest
public class u13_add_task_to_record_step_defs {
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

    @Given("I am logged in with email {string} and password {string}")
    public void i_am_logged_in_with_email_and_password(String email, String password) {
        currentUser = new UserProfile("TestUser", "Test", email, password);
        userService.addUser(currentUser);

        var authToken = new UsernamePasswordAuthenticationToken(currentUser.getEmail(), password);
        var authentication = authenticationManager.authenticate(authToken);
        SecurityContextHolder.getContext().setAuthentication(authentication);

    }
    @Given("I have a renovation record {string} with rooms {string} and {string}")
    public void i_have_a_renovation_record_with_rooms_and(String recordName, String roomName1, String roomName2) throws Exception {
        currentRenovation = new RenovationRecord("Test Renovation", "A renovation description", currentUser);
        renovationService.newRenovationRecord(currentRenovation);
        List<Room> roomsList = new ArrayList<>();
        roomsList.add(new Room(roomName1, currentRenovation));
        roomsList.add(new Room(roomName2, currentRenovation));
    }
    @Given("I am on a renovation record details page for a renovation record I own")
    public void i_am_on_a_renovation_record_details_page_for_a_renovation_record_i_own() {
        // Caught above
    }
    @When("I click the “Add task\" button")
    public void i_click_the_add_task_button() throws ParseException {
        String taskName = "Test Task";
        String taskDescription = "Test task description";
        String dueDate = LocalDate.now().plusDays(10).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        List<Room> roomsList = currentRenovation.getRooms();
    }
    @Then("I see an add task form.")
    public void i_see_an_add_task_form() {
        // Manual tested
    }

}
