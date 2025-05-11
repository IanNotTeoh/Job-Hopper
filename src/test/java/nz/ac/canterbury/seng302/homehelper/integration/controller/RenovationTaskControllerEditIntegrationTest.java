package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationTaskController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class RenovationTaskControllerEditIntegrationTest {

    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Grey rat", "Lucy", "lucygreyrat@gmail.com", validUserPassword);
    private final RenovationRecord renovationRecord = new RenovationRecord("Name", "Description", validUser);
    private final Task renovationTask = new Task("TaskName", "TaskDescription", null, renovationRecord);
    private MockMvc mockMvc;
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RenovationTaskController renovationTaskController;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private UserService userService;

    @BeforeEach
    void resetRepository() {
        userRepository.deleteAll();
        SecurityContextHolder.clearContext();
    }

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationTaskController).build();
    }

    private void saveUser() {
        // Register a user in the repository
        userRepository.save(validUser);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(validUser.getEmail(), validUserPassword));
    }

    //GET PAGE WHEN LOGGED IN
    @Test
    public void testEditTask_UserOwnsRecord_ReturnEditPage() throws Exception {
        saveUser();

        renovationService.newRenovationRecord(renovationRecord);

        Room room1 = new Room("room1", renovationRecord);
        Room room2 = new Room("room2", renovationRecord);

        renovationRecord.setRoomsList(List.of(room1, room2));
        renovationService.updateRenovationRecord(renovationRecord);

        String dueDate = "10/11/2101";

        renovationService.createTask(renovationTask.getName(), renovationTask.getDescription(), List.of(room1, room2), dueDate, renovationRecord);

        mockMvc.perform(get("/renovation/{id}/task/edit/{recordId}/{taskId}", validUser.getUid(), renovationRecord.getRenovationId(), renovationTask.getTaskId()))
                .andExpect(status().isOk())
                .andExpect(view().name("editTask.html"))
                .andExpect(model().attribute("name", renovationTask.getName()))
                .andExpect(model().attribute("description", renovationTask.getDescription()))
                .andExpect(model().attribute("rooms", Matchers.contains(
                        Matchers.hasProperty("name", is("room1")),
                        Matchers.hasProperty("name", is("room2"))
                )))
                .andExpect(model().attribute("dueDate", dueDate))
                .andExpect(model().attribute("taskId", renovationTask.getTaskId()));
    }

    //GET PAGE WHEN USER DOESN'T OWN RECORD
    @Test
    public void testEditTask_RecordNotOwnedByUser_RedirectsToAllRenovations() throws Exception {
        saveUser();
        UserProfile otherUser = new UserProfile("Markus", "Wulfhart", "huntsmarshal2518@sgmr.com", "1234Test!");
        userRepository.save(otherUser);
        renovationService.newRenovationRecord(new RenovationRecord("Other Renovation", "Description", otherUser));
        RenovationRecord otherRecord = renovationService.getRenovationRecord("Other Renovation", validUser.getUid().intValue());

        String dueDate = "10/11/2101";

        renovationService.createTask(renovationTask.getName(), renovationTask.getDescription(), List.of(), dueDate, renovationRecord);

        mockMvc.perform(get("/renovation/{id}/task/edit/{recordId}/{taskId}", validUser.getUid(), otherRecord.getRenovationId(), renovationTask.getTaskId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/redirect-all-renovations"));
    }

    //GET PAGE WHEN NO USER LOGGED IN
    @Test
    public void testEditTask_UserNotLoggedIn_RedirectsToLogin() throws Exception {
        renovationService.newRenovationRecord(new RenovationRecord("Other Renovation", "Description", validUser));
        RenovationRecord otherRecord = renovationService.getRenovationRecord("Other Renovation", validUser.getUid().intValue());

        String dueDate = "10/11/2101";

        renovationService.createTask(renovationTask.getName(), renovationTask.getDescription(), List.of(), dueDate, renovationRecord);

        mockMvc.perform(get("/renovation/{id}/task/edit/{recordId}/{taskId}", validUser.getUid(), otherRecord.getRenovationId(), renovationTask.getTaskId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    //POST TASK WHEN INPUT VALID
    @Test
    public void testEditTask_WithValidInput_RedirectsToViewPage() throws Exception {
        saveUser();
        renovationService.newRenovationRecord(renovationRecord);
        Room room = new Room("Kitchen", renovationRecord);
        renovationRecord.setRoomsList(List.of(room));
        renovationService.updateRenovationRecord(renovationRecord);

        String dueDate = "10/11/2101";

        renovationService.createTask(renovationTask.getName(), renovationTask.getDescription(), List.of(), dueDate, renovationRecord);

        mockMvc.perform(post("/renovation/{id}/task/edit/{recordId}/{taskId}", validUser.getUid(), renovationRecord.getRenovationId(), renovationTask.getTaskId())
                        .param("taskName", "Kitchen Overhaul")
                        .param("taskDescription", "Overhauling the Kitchen")
                        .param("date", "03/09/2125"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/view/" + renovationRecord.getRenovationId()));
    }

    //POST TASK WHEN INPUT INVALID
    @Test
    public void testEditTask_WithInvalidInput_ReturnsFormWithErrors() throws Exception {
        saveUser();
        renovationService.newRenovationRecord(renovationRecord);
        Room room = new Room("Kitchen", renovationRecord);
        renovationRecord.setRoomsList(List.of(room));
        renovationService.updateRenovationRecord(renovationRecord);

        String dueDate = "10/11/2101";

        renovationService.createTask(renovationTask.getName(), renovationTask.getDescription(), List.of(), dueDate, renovationRecord);

        mockMvc.perform(post("/renovation/{id}/task/edit/{recordId}/{taskId}", validUser.getUid(), renovationRecord.getRenovationId(), renovationTask.getTaskId())
                        .param("taskName", "")
                        .param("taskDescription", "Overhauling the Kitchen")
                        .param("date", "03/09/2125"))
                .andExpect(view().name("editTask.html"))
                .andExpect(model().attributeExists("taskNameErrorMessage"));
    }
}