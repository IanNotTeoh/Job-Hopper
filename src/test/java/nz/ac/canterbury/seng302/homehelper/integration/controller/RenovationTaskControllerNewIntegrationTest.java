package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationTaskController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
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

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RenovationTaskControllerNewIntegrationTest {

    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Grey rat", "Lucy", "lucygreyrat@gmail.com", validUserPassword);
    private final RenovationRecord renovationRecord = new RenovationRecord("Name", "Description", validUser);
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

    @Test
    void testAddTask_LoggedIn_ReturnsAddTaskPage() throws Exception {
        saveUser();

        renovationService.newRenovationRecord(renovationRecord);

        Room room1 = new Room("room1", renovationRecord);
        Room room2 = new Room("room2", renovationRecord);

        renovationRecord.setRoomsList(List.of(room1, room2));
        renovationService.updateRenovationRecord(renovationRecord);

        mockMvc.perform(get("/renovation/{id}/task/new/{recordId}", validUser.getUid(), renovationRecord.getRenovationId()))
                .andExpect(status().isOk())
                .andExpect(view().name("addTask.html"))
                .andExpect(model().attribute("name", renovationRecord.getName()))
                .andExpect(model().attribute("description", renovationRecord.getDescription()))
                .andExpect(model().attribute("rooms", Matchers.contains(
                        Matchers.hasProperty("name", is("room1")),
                        Matchers.hasProperty("name", is("room2"))
                )))
                .andExpect(model().attribute("recordId", renovationRecord.getRenovationId()));
    }


    @Test
    void testAddTask_UnownedRecord_ReturnsAddTaskPage() throws Exception {
        saveUser();
        UserProfile userNathan = new UserProfile("Nathan", "Surname", "another@example.com", "1234Test!");
        userRepository.save(userNathan);
        renovationService.newRenovationRecord(new RenovationRecord("Nathan's Renovation", "Mine!", userNathan));
        RenovationRecord nathansRecord = renovationService.getRenovationRecord("Nathan's Renovation", userNathan.getUid().intValue());

        mockMvc.perform(get("/renovation/{id}/task/new/{recordId}", validUser.getUid(), nathansRecord.getRenovationId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/redirect-all-renovations"));
    }

    @Test
    void testCreateTask_WithValidInput_RedirectsToViewPage() throws Exception {
        saveUser();
        renovationService.newRenovationRecord(renovationRecord);
        Room room = new Room("cocina", renovationRecord);
        renovationRecord.setRoomsList(List.of(room));
        renovationService.updateRenovationRecord(renovationRecord);

        mockMvc.perform(post("/renovation/{id}/task/new/{recordId}", validUser.getUid(), renovationRecord.getRenovationId())
                        .param("taskName", "limpiar")
                        .param("taskDescription", "Limpiar cocina")
                        .param("date", "03/09/2025"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/view/" + renovationRecord.getRenovationId()));
    }

    @Test
    void testCreateTask_WithInvalidInput_ReturnsFormWithErrors() throws Exception {
        saveUser();
        renovationService.newRenovationRecord(renovationRecord);
        Room room = new Room("cocina", renovationRecord);
        renovationRecord.setRoomsList(List.of(room));
        renovationService.updateRenovationRecord(renovationRecord);
        mockMvc.perform(post("/renovation/{id}/task/new/{recordId}", validUser.getUid(), renovationRecord.getRenovationId())
                        .param("taskName", "")
                        .param("taskDescription", "Limpiar cocina")
                        .param("date", "03/09/2025"))
                .andExpect(view().name("addTask.html"))
                .andExpect(model().attributeExists("taskNameErrorMessage"));
    }

    @Test
    void testCreateTask_WithInvalidNameLength_ReturnsFormWithErrors() throws Exception {
        saveUser();
        LocalDate today = LocalDate.now();
        renovationService.newRenovationRecord(renovationRecord);
        Room room = new Room("cocina", renovationRecord);
        renovationRecord.setRoomsList(List.of(room));
        renovationService.updateRenovationRecord(renovationRecord);
        mockMvc.perform(post("/renovation/{id}/task/new/{recordId}", validUser.getUid(), renovationRecord.getRenovationId())
                        .param("taskName", "HHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHH")
                        .param("taskDescription", "Limpiar cocina")
                        .param("date", today.plusDays(1).toString()))
                .andExpect(view().name("addTask.html"))
                .andExpect(model().attributeExists("taskNameErrorMessage"));
    }
}