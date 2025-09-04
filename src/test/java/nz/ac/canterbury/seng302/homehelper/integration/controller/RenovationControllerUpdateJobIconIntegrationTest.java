package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.persistence.EntityNotFoundException;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RenovationControllerUpdateJobIconIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JavaMailSender javaMailSender;


    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RenovationService renovationService;

    @MockBean
    private JobService mockJobService;


    @Autowired
    private JobRepository jobRepository;

    private UserProfile validUser;
    private RenovationRecord renovationRecord;
    private Job job;

    @BeforeEach
    void setup() {
        validUser = userRepository.save(new UserProfile("Job", "Tester", "jobtester@example.com", "Password123!", BigDecimal.valueOf(50)));
        renovationRecord = renovationService.addRenovationRecord(new RenovationRecord("Test Reno", "Testing job icons", validUser));

        job = new Job("Test Job", "", null, renovationRecord);
        job = jobRepository.save(job);
    }

    @Test
    void testUpdateJobIcon_UpdatesIconInDatabase() throws Exception {
        String newIcon = "fa-screwdriver-wrench";

        mockMvc.perform(post("/renovation/" + validUser.getUid() + "/job/icon/update/" + renovationRecord.getRenovationId())
                        .with(user(validUser.getEmail()))
                        .with(csrf())
                        .param("jobId", String.valueOf(job.getJobId()))
                        .param("iconClass", newIcon))
                .andExpect(status().isOk())
                .andExpect(result -> result.getResponse().getContentAsString().equals("OK"));

    }

    @Test
    void testUpdateJobIcon_UpdatesIconInDatabase_BadRequest() throws Exception {
        String newIcon = "fa-screwdriver-wrench";
        Mockito.doThrow(new EntityNotFoundException("Job not found"))
                .when(mockJobService).updateIcon(Mockito.anyLong(), Mockito.anyString());

        mockMvc.perform(post("/renovation/" + validUser.getUid() + "/job/icon/update/" + renovationRecord.getRenovationId())
                        .with(user(validUser.getEmail()))
                        .with(csrf())
                        .param("jobId", "20")
                        .param("iconClass", newIcon))
                .andExpect(status().isNotFound())
                .andExpect(result -> result.getResponse().getContentAsString().equals("Job not found"));

    }

    @Test
    void testUpdateJobIcon_UpdatesIconInDatabase_InternalServerError() throws Exception {
        String newIcon = "fa-screwdriver-wrench";

        // Simulate unexpected error
        Mockito.doThrow(new RuntimeException("Unexpected failure"))
                .when(mockJobService).updateIcon(Mockito.anyLong(), Mockito.anyString());

        mockMvc.perform(post("/renovation/" + validUser.getUid() + "/job/icon/update/" + renovationRecord.getRenovationId())
                        .with(user(validUser.getEmail()))
                        .with(csrf())
                        .param("jobId", "20")
                        .param("iconClass", newIcon))
                .andExpect(status().isInternalServerError())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content().string("Internal server error"));
    }

}

