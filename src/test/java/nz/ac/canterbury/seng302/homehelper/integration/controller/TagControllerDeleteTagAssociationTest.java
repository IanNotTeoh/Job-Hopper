package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.controller.TagController;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.text.ParseException;
import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class TagControllerDeleteTagAssociationTest {

    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Jane", "Doe", "janedoe@gmail.com", validUserPassword, BigDecimal.valueOf(50));
    private Long userId;

    @MockBean
    private JavaMailSender javaMailSender;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private RenovationService renovationService;

    @Autowired
    private JobService jobService;

    @Autowired
    private TagController tagController;
    private Job createdJob;


    private UserProfile saveUser() {
        UserProfile savedUser = userService.addUser(validUser);
        this.userId = savedUser.getUid();
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(validUser.getEmail(), validUserPassword));
        SecurityContextHolder.getContext().setAuthentication(key);
        return savedUser;
    }

    public void saveRecords(UserProfile userProfile) throws ParseException {
        RenovationRecord record1 = new RenovationRecord("Record1", "A record", userProfile);
        Room room1 = new Room("room1", record1);
        Room room2 = new Room("room2", record1);
        Room room3 = new Room("room3", record1);
        List<Room> rooms = List.of(room1, room2, room3);

        record1.setRoomsList(rooms);
        renovationService.newRenovationRecord(record1);
        renovationService.newRenovationRecord(record1);
        createdJob = jobService.createJob("jobName", "jobDescription", rooms, "03/09/2025", record1);
    }

    @BeforeEach
    void setup() throws ParseException {
        SecurityContextHolder.clearContext();
        mockMvc = MockMvcBuilders.standaloneSetup(tagController).build();
    }

    @Test
    void deleteTagAssociationSuccess() throws Exception {
        saveRecords(saveUser());
        Tag tag = jobService.createTag("tag with id 1");
        Tag newlyAddedTag = jobService.saveTag(tag);
        jobService.addTagToJob(newlyAddedTag, createdJob);

        mockMvc.perform(post("/job/delete-tag/{id}/{jobId}", userId, createdJob.getJobId())
                        .param("tagId", "1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Tag association deleted successfully."));
        Job reloadedJob = jobService.getOneJob(createdJob.getJobId()).orElseThrow();
        Assertions.assertTrue(reloadedJob.getTags().isEmpty());
    }


    @Test
    void deleteTagAssociationNotFound() throws Exception {
        saveRecords(saveUser());
        Tag tag = jobService.createTag("tag with id 1");
        Tag newlyAddedTag = jobService.saveTag(tag);
        jobService.addTagToJob(newlyAddedTag, createdJob);
        String incorrectTagId = "2";
        mockMvc.perform(post("/job/delete-tag/{id}/{jobId}", userId, createdJob.getJobId())
                        .param("tagId", incorrectTagId)
                        .with(csrf()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("No tag was found for " +
                        "deletion"));
        Assertions.assertFalse(jobService.getAllTagFromJob(createdJob.getJobId()).isEmpty());
    }
}


