package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.persistence.EntityNotFoundException;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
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

import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class RenovationControllerUpdateJobIconIntegrationTest {

    private static final String VALID_USER_PASSWORD = "Password123!";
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
    private UserProfile currentUserProfile;
    private RenovationRecord renovationRecord;
    private Job job;


    public void saveRecordWithJob(UserProfile userProfile) {
        renovationRecord = new RenovationRecord("Record1", "A record", userProfile);
        Room room1 = new Room("room1", renovationRecord);
        Room room2 = new Room("room2", renovationRecord);
        Room room3 = new Room("room3", renovationRecord);
        List<Room> rooms = List.of(room1, room2, room3);

        renovationRecord.setRoomsList(rooms);

        renovationService.newRenovationRecord(renovationRecord);
        job = new Job("Test Job", "", null, renovationRecord);
        job = jobRepository.save(job);
    }


    @BeforeEach
    void setup() {
        if (currentUserProfile != null &&
                currentUserProfile.getEmail() != null &&
                userRepository.findByEmail(currentUserProfile.getEmail()).isPresent()) {
            return;
        }
        String uniqueEmail = "renconupdjobicointtest+" + java.util.UUID.randomUUID() + "@gmail.com";
        currentUserProfile = userRepository.save(new UserProfile("Job", "Tester", uniqueEmail,
                VALID_USER_PASSWORD, BigDecimal.valueOf(50)));
        saveRecordWithJob(currentUserProfile);
    }

    @Test
    void testUpdateJobIcon_UpdatesIconInDatabase() throws Exception {
        String newIcon = "fa-screwdriver-wrench";

        mockMvc.perform(post("/renovation/" + currentUserProfile.getUid() + "/job/icon/update/" + renovationRecord.getRenovationId())
                        .with(user(currentUserProfile.getEmail()))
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

        mockMvc.perform(post("/renovation/" + currentUserProfile.getUid() + "/job/icon/update/" + renovationRecord.getRenovationId())
                        .with(user(currentUserProfile.getEmail()))
                        .with(csrf())
                        .param("jobId", "20")
                        .param("iconClass", newIcon))
                .andExpect(status().isNotFound())
                .andExpect(result -> result.getResponse().getContentAsString().equals("Job not found"));

    }

    @Test
    void testUpdateJobIcon_UpdatesIconInDatabase_InternalServerError() throws Exception {
        String newIcon = "fa-screwdriver-wrench";
        Mockito.doThrow(new RuntimeException("Unexpected failure"))
                .when(mockJobService).updateIcon(Mockito.anyLong(), Mockito.anyString());

        mockMvc.perform(post("/renovation/" + currentUserProfile.getUid() + "/job/icon/update/" + renovationRecord.getRenovationId())
                        .with(user(currentUserProfile.getEmail()))
                        .with(csrf())
                        .param("jobId", "20")
                        .param("iconClass", newIcon))
                .andExpect(status().isInternalServerError())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content().string("Internal server error"));
    }
}

