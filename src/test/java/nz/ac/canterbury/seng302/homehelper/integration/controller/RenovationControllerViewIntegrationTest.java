package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.controller.RenovationRecordController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RenovationControllerViewIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JavaMailSender javaMailSender;

    @MockBean
    private SessionValidator sessionValidator;

    @Autowired
    private RenovationRecordController renovationRecordController;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private RenovationService renovationService;
    private final String validUserPassword = "Password123!";
    UserProfile validUser = new UserProfile("Grey rat", "Lucy", "lucygreyrat@gmail.com", validUserPassword);
    private RenovationRecord renovationRecord;
    UserProfile savedUser;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationRecordController).build();
    }

    @BeforeEach
    void resetRepository() {
        SecurityContextHolder.clearContext();
    }

    private void saveUser() {
        // Register a user in the repository
        savedUser = userRepository.save(validUser);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(savedUser.getEmail(), "Password123!"));
    }

    private RenovationRecord saveRecordForUserWithTasks() {
        saveUser();
        renovationRecord = new RenovationRecord("Name", "Description", savedUser);
        RenovationRecord savedRenovation = renovationService.newRenovationRecord(renovationRecord);
        for (int i = 1; i <= 25; i++) {
            Task task = new Task("Test Task " + i, "description", null, savedRenovation);
            Task savedTask = taskRepository.save(task);
            savedRenovation.addTask(savedTask);
        }
        renovationService.updateRenovationRecord(savedRenovation);
        return savedRenovation;
    }

    @Test
    @Transactional
    void testViewRecord_ValidUserAndRecord_ReturnsRecordPage() throws Exception {
        saveUser();
        RenovationRecord savedRenovation = saveRecordForUserWithTasks();
        when(sessionValidator.isUserLoggedIn(savedUser.getUid())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(savedUser.getUid(), savedRenovation.getRenovationId())).thenReturn(true);
        mockMvc.perform(get("/renovation/" + savedUser.getUid() + "/view/" + savedRenovation.getRenovationId())
                        .param("pageNo", "1")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("viewRenovation"))
                .andExpect(model().attribute("name", savedRenovation.getName()))
                .andExpect(model().attribute("description", savedRenovation.getDescription()))
                .andExpect(model().attribute("userId", savedUser.getUid().intValue()))
                .andExpect(model().attribute("pageNo", 1))
                .andExpect(model().attribute("userId", savedUser.getUid().intValue()));
    }

    @Test
    void testViewRecord_UserNotLoggedIn_RedirectToLoginPage() throws Exception {
        saveUser();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(false);
        mockMvc.perform(get("/renovation/1/view/1")).andExpect(view().name("loggedInError"));
    }

    @Test
    @Transactional
    public void testPagination_PageOutOfRange_NotFoundPage() throws Exception {
        saveUser();
        when(sessionValidator.isUserLoggedIn(savedUser.getUid())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(eq(savedUser.getUid()), anyLong()))
                .thenReturn(true);
        RenovationRecord savedRenovation = saveRecordForUserWithTasks();
        mockMvc.perform(get("/renovation/" + savedUser.getUid() + "/view/" + savedRenovation.getRenovationId())
                        .param("pageNo", "10")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("notFound"));
    }

    @Test
    @Transactional
    public void testPagination_InvalidNegativePage_NotFoundPage() throws Exception {
        saveUser();
        when(sessionValidator.isUserLoggedIn(savedUser.getUid())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(eq(savedUser.getUid()), anyLong()))
                .thenReturn(true);
        RenovationRecord savedRenovation = saveRecordForUserWithTasks();
        mockMvc.perform(get("/renovation/" + savedUser.getUid() + "/view/" + savedRenovation.getRenovationId())
                        .param("pageNo", "-1")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("notFound"));
    }
}