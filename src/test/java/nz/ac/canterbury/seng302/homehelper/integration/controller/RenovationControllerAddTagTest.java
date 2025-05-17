package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.controller.RenovationRecordController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.LocationService;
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

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RenovationControllerAddTagTest {

    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Jane", "Doe", "janedoe@gmail.com", validUserPassword);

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
    private RenovationRecordController renovationRecordController;

    RenovationControllerAddTagTest () {
    }

    private UserProfile saveUser() {
        UserProfile savedUser = userService.addUser(validUser);
        this.userId = savedUser.getUid();
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(validUser.getEmail(), validUserPassword));
        SecurityContextHolder.getContext().setAuthentication(key);
        return savedUser;
    }

    public void saveRecords(UserProfile userProfile) {
        RenovationRecord record1 = new RenovationRecord("Record1", "A record", userProfile);
        Room room1    = new Room("room1",record1);
        Room room2 = new Room("room2",record1);
        Room room3 = new Room("room3",record1);
        List<Room> rooms = List.of(room1, room2, room3);

        record1.setRoomsList(rooms);

        renovationService.newRenovationRecord(record1);
    }

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationRecordController).build();
        SecurityContextHolder.clearContext();
    }
    @Test
    void testAutocomplete_withRealData() throws Exception {
        mockMvc.perform(get("/renovation/1/task/edit/2/tags")
                        .param("q", "ho"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @ParameterizedTest
    @ValueSource(strings = {"exampleTagName", "AnotherTag$%&*&*4654784", "lowercase", "123Tag", "TAG-UPPER", "爱猫"})
    @WithMockUser
    void TagNameSubmitted_ValidInput_PersistedToDatabase(String tagName) throws Exception {
        saveRecords(saveUser());
        RenovationRecord mockRecord = userService.getUserById(userId).get().getRenovationRecords().get(0);

        mockMvc.perform(post("/renovation/{id}/tag/{recordId}", userId, mockRecord.getRenovationId())
                        .param("name", tagName)
                        .with(csrf()))
                .andExpect(status().isFound());

        mockRecord = userService.getUserById(userId).get().getRenovationRecords().get(0);
        Tag repoTag = tagRepository.findById(mockRecord.getTags().get(0).getTagId()).get();
        Assertions.assertEquals(tagName.toLowerCase(), mockRecord.getTags().get(0).getName());
        Assertions.assertEquals(mockRecord.getTags().get(0).getTagId(), repoTag.getTagId());
    }

    @ParameterizedTest
    @ValueSource(strings = {"12345", "!!!@@@", "     ", "000", "-_-", "\uD83D\uDE00"})
    @WithMockUser
    void TagNameSubmitted_InvalidInput_NotPersistedToDatabase(String invalidTag) throws Exception {
        saveRecords(saveUser());
        RenovationRecord record = userService.getUserById(userId).get().getRenovationRecords().get(0);

        mockMvc.perform(post("/renovation/{id}/tag/{recordId}", userId, record.getRenovationId())
                        .param("name", invalidTag)
                        .with(csrf()))
                .andExpect(status().isOk());

        record = userService.getUserById(userId).get().getRenovationRecords().get(0);
        Assertions.assertTrue(record.getTags().isEmpty());
    }

    @Test
    @WithMockUser
    void TagNameSubmitted_MaxTagsExceeded_NotPersistedToDatabase() throws Exception {
        saveRecords(saveUser());
        RenovationRecord record = userService.getUserById(userId).get().getRenovationRecords().get(0);

        for (int i = 1; i <= 5; i++) {
            mockMvc.perform(post("/renovation/{id}/tag/{recordId}", userId, record.getRenovationId())
                            .param("name", "tag" + i)
                            .with(csrf()))
                    .andExpect(status().isFound());
        }

        mockMvc.perform(post("/renovation/{id}/tag/{recordId}", userId, record.getRenovationId())
                        .param("name", "sixthTag")
                        .with(csrf()))
                .andExpect(status().isOk());

        record = userService.getUserById(userId).get().getRenovationRecords().get(0);
        Assertions.assertEquals(5, record.getTags().size());
    }




}

