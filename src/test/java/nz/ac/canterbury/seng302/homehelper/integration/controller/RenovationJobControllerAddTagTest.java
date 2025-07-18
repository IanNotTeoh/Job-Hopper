package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.controller.RenovationRecordController;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.text.ParseException;
import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RenovationJobControllerAddTagTest {

    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Jane", "Doe", "janedoe@gmail.com", validUserPassword);

    private Long userId;

    @MockBean
    private JavaMailSender javaMailSender;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private JobService jobService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private RenovationService renovationService;

    @Autowired
    private RenovationRecordController renovationRecordController;

    RenovationJobControllerAddTagTest() {
    }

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
        jobService.createJob("jobName","jobDescription", rooms, "03/09/2025", record1);
    }

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationRecordController).build();
        SecurityContextHolder.clearContext();
    }

    // TODO: add paths

    /*@Test
    void testAutocomplete_withRealData() throws Exception {
        mockMvc.perform(get("/notImplementedPath")
                        .param("q", "ho"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }*/

    /*
    @ParameterizedTest
    @ValueSource(strings = {"exampleTagName", "AnotherTag$%&*&*4654784", "lowercase", "123Tag", "TAG-UPPER", "爱猫"})
    @WithMockUser
    void TagNameSubmitted_ValidInput_PersistedToDatabase(String tagName) throws Exception {
        saveRecords(saveUser());
        RenovationRecord mockRecord = userService.getUserById(userId).get().getRenovationRecords().get(0);
        Job mockJob = mockRecord.getJobs().get(0);
        // how
        mockMvc.perform(post("/notImplementedPath", userId, mockRecord.getRenovationId())
                        .param("name", tagName)
                        .with(csrf()))
                .andExpect(status().isOk());
    }*/

    /*
    @ParameterizedTest
    @ValueSource(strings = {"12345", "!!!@@@", "     ", "000", "-_-", "\uD83D\uDE00"})
    @WithMockUser
    void TagNameSubmitted_InvalidInput_NotPersistedToDatabase(String invalidTag) throws Exception {
        saveRecords(saveUser());
        RenovationRecord renovationRecord = userService.getUserById(userId).get().getRenovationRecords().get(0);
        Job job = renovationRecord.getJobs().get(0);

        mockMvc.perform(post("/notImplementedPath", userId, renovationRecord.getRenovationId())
                        .param("name", invalidTag)
                        .with(csrf()))
                .andExpect(status().isBadRequest());

        renovationRecord = userService.getUserById(userId).get().getRenovationRecords().get(0);
        job = renovationRecord.getJobs().get(0);
        Assertions.assertTrue(job.getTags().isEmpty());
    }*/

}

