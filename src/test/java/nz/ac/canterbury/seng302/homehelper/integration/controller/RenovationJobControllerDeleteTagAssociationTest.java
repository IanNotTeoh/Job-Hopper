package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.controller.RenovationRecordController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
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
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.text.ParseException;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RenovationJobControllerDeleteTagAssociationTest {

    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Jane", "Doe", "janedoe@gmail.com", validUserPassword);

    private Long userId;

    @MockBean
    private JavaMailSender javaMailSender;

    @MockBean
    private TagRepository tagRepository;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @MockBean
    private RenovationService renovationService;

    @MockBean
    private JobService jobService;

    @Autowired
    private RenovationRecordController renovationRecordController;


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
        jobService.createJob("jobName","jobDescription", rooms, "03/09/2025", record1);
    }

    public void createAndAssignTag(RenovationRecord renovationRecord, String tagName) {
        Tag tag = renovationService.createTag(tagName);
        tag.addRenovationRecord(renovationRecord);
        renovationService.saveTag(tag);
    }

    @BeforeEach
    void setup() {
        SecurityContextHolder.clearContext();
        saveRecords(saveUser());
        ReflectionTestUtils.setField(renovationService, "tagRepository", tagRepository);
    }

    @Test
    void deleteTagAssociationSuccess() throws Exception {
        doNothing().when(renovationService).deleteTagRecordAssociation(1L, 1L);

        mockMvc.perform(post("/renovation/tag/delete/1")
                        .param("tagId", "1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Tag association deleted successfully."));
    }



    @Test
    void deleteTagAssociationNotFound() throws Exception {
        doThrow(new IllegalStateException("No tag was found for deletion"))
                .when(renovationService).deleteTagRecordAssociation(1L, 1L);

        mockMvc.perform(post("/renovation/tag/delete/1")
                        .param("tagId", "1")
                        .with(csrf()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("No tag was found for " +
                        "deletion"));
    }
    @Test
    void deleteTagServerError() throws Exception {
        doThrow(new RuntimeException("Error deleting tag"))
                .when(renovationService).deleteTagRecordAssociation(1L, 1L);

        mockMvc.perform(post("/renovation/tag/delete/1")
                        .param("tagId", "1")
                        .with(csrf()))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Failed to delete tag association. Please try again later."));
    }
}


