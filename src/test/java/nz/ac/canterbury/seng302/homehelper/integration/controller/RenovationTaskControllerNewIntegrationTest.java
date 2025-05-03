package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationTaskController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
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
import static org.hamcrest.Matchers.contains;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class RenovationTaskControllerNewIntegrationTest {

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
    public void testAddTask_LoggedIn_ReturnsAddTaskPage() throws Exception {
        saveUser();
        renovationRecord.setRoomsList(List.of("room1", "room2"));
        renovationService.newRenovationRecord(renovationRecord);

        mockMvc.perform(get("/renovation/{id}/task/new/{recordId}", validUser.getUid(), renovationRecord.getRenovationId()))
                .andExpect(status().isOk())
                .andExpect(view().name("addTask.html"))
                .andExpect(model().attribute("name", renovationRecord.getName()))
                .andExpect(model().attribute("description", renovationRecord.getDescription()))
                .andExpect(model().attribute("rooms", contains("room1", "room2")))
                .andExpect(model().attribute("navProfileImage", userService.getUserProfilePicPath(validUser)))
                .andExpect(model().attribute("loggedIn", true))
                .andExpect(model().attribute("navFirstName", validUser.getFirstName()))
                .andExpect(model().attribute("userId", validUser.getUid()))
                .andExpect(model().attribute("recordId", renovationRecord.getRenovationId()));
    }
    @Test
    public void testAddTask_UnownedRecord_ReturnsAddTaskPage() throws Exception {
        saveUser();
        // Simulate a renovation created by someone else
        UserProfile userNathan = new UserProfile("Nathan", "Surname", "another@example.com", "1234Test!");
        userRepository.save(userNathan);
        renovationService.newRenovationRecord(new RenovationRecord("Nathan's Renovation", "Mine!", userNathan));
        RenovationRecord nathansRecord = renovationService.getRenovationRecord("Nathan's Renovation", userNathan.getUid().intValue());

        mockMvc.perform(get("/renovation/{id}/task/new/{recordId}", validUser.getUid(), nathansRecord.getRenovationId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/redirect-all-renovations"));
    }
}