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
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RenovationControllerViewIntegrationTest {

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

    private UserProfile validUser;
    private RenovationRecord renovationRecord;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationRecordController).build();
        validUser = userRepository.save(new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", "Password123!"));
        renovationRecord = renovationService.addRenovationRecord(new RenovationRecord("Kitchen Upgrade", "New cabinets", validUser));
        taskRepository.deleteAll();
    }

    private void populateTasks() {
        for (int i = 1; i <= 25; i++) {
            Task task = new Task("Test Task " + i, "description", null, renovationRecord);
            taskRepository.save(task);
        }
    }

    @Test
    void testViewRecord_ValidUserAndRecord_ReturnsRecordPage() throws Exception {
        populateTasks();
        when(sessionValidator.isUserLoggedIn(validUser.getUid())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(validUser.getUid(), renovationRecord.getRenovationId())).thenReturn(true);
        mockMvc.perform(get("/renovation/" + validUser.getUid() + "/view/" + renovationRecord.getRenovationId())
                        .param("pageNo", "1")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("viewRenovation"))
                .andExpect(model().attribute("name", renovationRecord.getName()))
                .andExpect(model().attribute("description", renovationRecord.getDescription()))
                .andExpect(model().attribute("userId", validUser.getUid().intValue()))
                .andExpect(model().attribute("pageNo", 1))
                .andExpect(model().attribute("userId", validUser.getUid().intValue()));
    }

    @Test
    void testViewRecord_UserNotLoggedIn_RedirectToLoginPage() throws Exception {
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(false);
        mockMvc.perform(get("/renovation/1/view/1")).andExpect(view().name("loggedInError"));
    }
    @Test
    public void testPagination_PageOutOfRange_NotFoundPage() throws Exception {
        userRepository.save(validUser);
        populateTasks();

        mockMvc.perform(get("/renovation/" + validUser.getUid() + "/view/" + renovationRecord.getRenovationId())
                        .param("pageNo", "10")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("notFound"));
    }

    @Test
    public void testPagination_InvalidNegativePage_NotFoundPage() throws Exception {
        userRepository.save(validUser);
        populateTasks();

        mockMvc.perform(get("/renovation/" + validUser.getUid() + "/view/" + renovationRecord.getRenovationId())
                        .param("pageNo", "-1")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("notFound")); // Default/fallback or handled as first page
    }
}