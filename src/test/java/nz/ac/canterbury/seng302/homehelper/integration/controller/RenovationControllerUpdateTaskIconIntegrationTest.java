package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.mail.internet.MimeMessage;
import jakarta.persistence.EntityNotFoundException;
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
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RenovationControllerUpdateTaskIconIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SessionValidator sessionValidator;

    @Autowired
    private UserService userService;

    @Autowired
    private SendEmailService sendEmailService;

    @MockBean
    private JavaMailSender javaMailSender;

    @Autowired
    private RenovationRecordController renovationRecordController;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RenovationService renovationService;

    @MockBean
    private TaskService mocktaskService;
    @Autowired
    private TaskService taskService;


    @Autowired
    private TaskRepository taskRepository;

    private UserProfile validUser;
    private RenovationRecord renovationRecord;
    private Task task;

    @BeforeEach
    void setup() {
        validUser = userRepository.save(new UserProfile("Task", "Tester", "tasktester@example.com", "Password123!"));
        renovationRecord = renovationService.addRenovationRecord(new RenovationRecord("Test Reno", "Testing task icons", validUser));

        task = new Task("Test Task", "", null, renovationRecord);
        task = taskRepository.save(task);
    }

    @Test
    void testUpdateTaskIcon_UpdatesIconInDatabase() throws Exception {
        String newIcon = "fa-screwdriver-wrench";

        mockMvc.perform(post("/renovation/" + validUser.getUid() + "/task/icon/update/" + renovationRecord.getRenovationId())
                        .with(user(validUser.getEmail()))
                        .with(csrf())
                        .param("taskId", String.valueOf(task.getTaskId()))
                        .param("iconClass", newIcon))
                .andExpect(status().isOk())
                .andExpect(result -> result.getResponse().getContentAsString().equals("OK"));

    }

    @Test
    void testUpdateTaskIcon_UpdatesIconInDatabase_BadRequest() throws Exception {
        String newIcon = "fa-screwdriver-wrench";
        Mockito.doThrow(new EntityNotFoundException("Task not found"))
                .when(mocktaskService).updateIcon(Mockito.anyLong(), Mockito.anyLong(), Mockito.anyString());

        mockMvc.perform(post("/renovation/" + validUser.getUid() + "/task/icon/update/" + renovationRecord.getRenovationId())
                        .with(user(validUser.getEmail()))
                        .with(csrf())
                        .param("taskId", "20")
                        .param("iconClass", newIcon))
                .andExpect(status().isNotFound())
                .andExpect(result -> result.getResponse().getContentAsString().equals("Task not found"));

    }

    @Test
    void testUpdateTaskIcon_UpdatesIconInDatabase_InternalServerError() throws Exception {
        String newIcon = "fa-screwdriver-wrench";

        // Simulate unexpected error
        Mockito.doThrow(new RuntimeException("Unexpected failure"))
                .when(mocktaskService).updateIcon(Mockito.anyLong(), Mockito.anyLong(), Mockito.anyString());

        mockMvc.perform(post("/renovation/" + validUser.getUid() + "/task/icon/update/" + renovationRecord.getRenovationId())
                        .with(user(validUser.getEmail()))
                        .with(csrf())
                        .param("taskId", "20")
                        .param("iconClass", newIcon))
                .andExpect(status().isInternalServerError())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content().string("Internal server error"));
    }

}

