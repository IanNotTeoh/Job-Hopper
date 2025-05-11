package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.controller.RenovationRecordController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.SendEmailService;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RenovationControllerUpdateTaskIconIntegrationTest {

    private MockMvc mockMvc;

    @Autowired
    private SessionValidator sessionValidator;

    @Autowired
    private UserService userService;

    @Autowired
    private SendEmailService sendEmailService;

    @Autowired
    private RenovationRecordController renovationRecordController;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RenovationService renovationService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskRepository taskRepository;

    private UserProfile validUser;
    private RenovationRecord renovationRecord;
    private Task task;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationRecordController).build();

        validUser = userRepository.save(new UserProfile("Task", "Tester", "tasktester@example.com", "Password123!"));
        renovationRecord = renovationService.addRenovationRecord(new RenovationRecord("Test Reno", "Testing task icons", validUser));

        task = new Task("Test Task", "", null, renovationRecord);
        task = taskRepository.save(task);
    }

    @Test
    void testUpdateTaskIcon_UpdatesIconInDatabase() throws Exception {
        String newIcon = "fa-screwdriver-wrench";

        mockMvc.perform(post("/renovation/" + validUser.getUid() + "/task/icon/update/" + renovationRecord.getRenovationId())
                        .param("taskId", String.valueOf(task.getTaskId()))
                        .param("iconClass", newIcon))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/view/" + renovationRecord.getRenovationId()));

        Task updatedTask = taskRepository.findById(task.getTaskId()).orElseThrow();

        assertEquals(newIcon, updatedTask.getIconClass(), "Task icon class should be updated in the database");
    }
}

