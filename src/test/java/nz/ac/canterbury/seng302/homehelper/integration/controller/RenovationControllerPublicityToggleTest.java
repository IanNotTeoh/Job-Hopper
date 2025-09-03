package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.controller.RenovationRecordController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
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
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class RenovationControllerPublicityToggleTest {

    private static final String VALID_USER_PASSWORD = "Password123!";

    private UserProfile currentUserProfile;
    private Long userId;

    @MockBean
    private JavaMailSender javaMailSender;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RenovationRepository renovationRepository;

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


    public void saveRecords(UserProfile userProfile) {
        RenovationRecord record1 = new RenovationRecord("Record1", "A record", userProfile);
        Room room1 = new Room("room1", record1);
        Room room2 = new Room("room2", record1);
        Room room3 = new Room("room3", record1);
        List<Room> rooms = List.of(room1, room2, room3);

        record1.setRoomsList(rooms);

        renovationService.newRenovationRecord(record1);
    }

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationRecordController).build();
        if (currentUserProfile != null &&
                currentUserProfile.getEmail() != null &&
                userRepository.findByEmail(currentUserProfile.getEmail()).isPresent()) {
            return;
        }

        String uniqueEmail = "renconpubtogtest+" + java.util.UUID.randomUUID() + "@gmail.com";
        currentUserProfile = userService.addUser(new UserProfile("Grey rat", "Lucy", uniqueEmail, VALID_USER_PASSWORD, 50L));
        userId = currentUserProfile.getUid();
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(currentUserProfile.getEmail(), VALID_USER_PASSWORD));
        SecurityContextHolder.getContext().setAuthentication(key);
    }

    @Test
    @WithMockUser
    void CheckboxTicked_PublicityToggles_PersistedToDatabase() throws Exception {
        saveRecords(currentUserProfile);
        RenovationRecord mockRecord = userService.getUserById(userId).get().getRenovationRecords().get(0);
        Assertions.assertFalse(mockRecord.getPublicity());
        mockMvc.perform(post("/renovation/{userId}/view/{recordId}/publicity", userId, mockRecord.getRenovationId())
                        .with(csrf()))
                .andExpect(status().isOk());
        mockRecord = userService.getUserById(userId).get().getRenovationRecords().get(0);
        boolean repoPublicity = renovationRepository.findById(mockRecord.getRenovationId()).get().getPublicity();
        Assertions.assertTrue(mockRecord.getPublicity());
        Assertions.assertEquals(mockRecord.getPublicity(), repoPublicity);
    }
}
