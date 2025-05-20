package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationTaskController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class RenovationTaskControllerEditIntegrationTest {

    public static final String ROOM_1 = "room1";
    public static final String ROOM_2 = "room2";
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
    private RoomRepository roomRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private TaskService taskService;


    @BeforeEach
    void resetRepository() {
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

    private RenovationRecord saveRecordForUserWithRooms() {
        RenovationRecord savedRenovation = renovationService.newRenovationRecord(renovationRecord);

        Room room1 = roomRepository.save(new Room(ROOM_1, savedRenovation));
        Room room2 = roomRepository.save(new Room(ROOM_2, savedRenovation));

        savedRenovation.setRoomsList(List.of(room1, room2));
        renovationService.updateRenovationRecord(savedRenovation);
        return savedRenovation;
    }

    @Test
    @Transactional
    public void testEditTask_UserOwnsRecord_ReturnEditPage() throws Exception {
        saveUser();
        RenovationRecord savedRenovation = saveRecordForUserWithRooms();

        String dueDate = "10/11/2101";
        Task createdTask = taskService.createTask(renovationTask.getName(),
                renovationTask.getDescription(), renovationService.getRoomsByRenovationId(savedRenovation.getRenovationId()).get(), dueDate, savedRenovation);

        mockMvc.perform(get("/renovation/{id}/task/edit/{recordId}/{taskId}", validUser.getUid(), renovationRecord.getRenovationId(), createdTask.getTaskId()))
                .andExpect(status().isOk())
                .andExpect(view().name("editTask.html"))
                .andExpect(model().attribute("taskName", renovationTask.getName()))
                .andExpect(model().attribute("taskDescription", renovationTask.getDescription()))
                .andExpect(model().attribute("rooms", Matchers.contains(
                        Matchers.hasProperty("name", is("room1")),
                        Matchers.hasProperty("name", is("room2"))
                )))
                .andExpect(model().attribute("taskDate", "2101-11-10"));
    }

    @Test
    @Transactional
    public void testEditTask_RecordNotOwnedByUser_RedirectsToAllRenovations() throws Exception {
        saveUser();
        RenovationRecord user1Record = saveRecordForUserWithRooms();
        UserProfile user2 = userRepository.save(new UserProfile("Markus", "Wulfhart", "huntsmarshal2518@sgmr.com", "1234Test!"));
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(user2.getEmail(), "1234Test!"));
        String dueDate = "10/11/2101";

        Task user1Task = taskService.createTask(renovationTask.getName(),
                renovationTask.getDescription(), new ArrayList<Room>(), dueDate, user1Record);

        mockMvc.perform(get("/renovation/{id}/task/edit/{recordId}/{taskId}", user2.getUid(), user1Record.getRenovationId(), user1Task.getTaskId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/redirect-all-renovations"));
    }

    @Test
    public void testEditTask_UserNotLoggedIn_RedirectsToLogin() throws Exception {
        saveUser();
        renovationService.newRenovationRecord(renovationRecord);
        SecurityContextHolder.clearContext();

        int someoneElseRecordId = 5;
        String dueDate = "10/11/2101";

        Task createdTask = taskService.createTask(renovationTask.getName(),
                renovationTask.getDescription(), new ArrayList<>(), dueDate, renovationRecord);

        mockMvc.perform(get("/renovation/{id}/task/edit/{recordId}/{taskId}", validUser.getUid(), someoneElseRecordId, createdTask.getTaskId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    //POST TASK WHEN INPUT VALID
    @Test
    @Transactional
    public void testEditTask_WithValidInput_RedirectsToViewPage() throws Exception {
        saveUser();
        RenovationRecord user1Record = saveRecordForUserWithRooms();

        String dueDate = "10/11/2101";

        Task user1Task = taskService.createTask(renovationTask.getName(),
                renovationTask.getDescription(), List.of(), dueDate, user1Record);

        mockMvc.perform(post("/renovation/{id}/task/edit/{recordId}/{taskId}", validUser.getUid(), user1Record.getRenovationId(), user1Task.getTaskId())
                        .param("taskName", "Kitchen Overhaul")
                        .param("taskDescription", "Overhauling the Kitchen")
                        .param("date", "03/09/2125"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/view/" + user1Record.getRenovationId()));
    }

    //POST TASK WHEN INPUT INVALID
    @Test
    @Transactional
    public void testEditTask_WithInvalidInput_ReturnsFormWithErrors() throws Exception {
        saveUser();
        RenovationRecord user1Record = saveRecordForUserWithRooms();

        String dueDate = "10/11/2101";

        Task user1Task = taskService.createTask(renovationTask.getName(),
                renovationTask.getDescription(), List.of(), dueDate, user1Record);

        mockMvc.perform(post("/renovation/{id}/task/edit/{recordId}/{taskId}", validUser.getUid(), user1Record.getRenovationId(), user1Task.getTaskId())
                        .param("taskName", "")
                        .param("taskDescription", "Overhauling the Kitchen")
                        .param("date", "03/09/2125"))
                .andExpect(view().name("editTask.html"))
                .andExpect(model().attributeExists("taskNameErrorMessage"));
    }
}