package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.controller.RenovationRecordController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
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
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.servlet.ModelAndView;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class RenovationControllerAllIntegrationTest {

    private static final String VALID_USER_PASSWORD = "Password123!";
    @Autowired
    private final AuthenticationManager authenticationManager;
    private UserProfile currentUserProfile;
    private Long userId;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RenovationRecordController renovationRecordController;
    @Autowired
    private RenovationService renovationService;
    @MockBean
    private JavaMailSender javaMailSender;

    @Autowired
    private RenovationControllerAllIntegrationTest(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @BeforeEach
    void setup() {
        if (currentUserProfile != null &&
                currentUserProfile.getEmail() != null &&
                userRepository.findByEmail(currentUserProfile.getEmail()).isPresent()) {
            return;
        }

        String uniqueEmail = "renconallinttest+" + java.util.UUID.randomUUID() + "@gmail.com";
        currentUserProfile = userService.addUser(new UserProfile("Grey rat", "Lucy", uniqueEmail, VALID_USER_PASSWORD, BigDecimal.valueOf(50)));
        userId = currentUserProfile.getUid();
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(currentUserProfile.getEmail(), VALID_USER_PASSWORD));
        SecurityContextHolder.getContext().setAuthentication(key);
    }

    public RenovationRecord saveRecords(UserProfile userProfile) {
        RenovationRecord record1 = new RenovationRecord("Record1" + java.util.UUID.randomUUID(),
                "A record", userProfile);
        List<Room> rooms = List.of(new Room("room1", record1), new Room("room2", record1),
                new Room("room3", record1));

        record1.setRoomsList(rooms);

        renovationService.newRenovationRecord(record1);
        return record1;
    }

    @Test
    void RedirectTooAllRenovations_UserIsValid_RedirectToAllRenovationsPage() throws Exception {
        mockMvc.perform(get("/redirect-all-renovations"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("renovation/all/" + userId));
    }

    @Test
    void ViewAllRenovations_UserIsValid_AllRenovationPageShown() throws Exception {
        mockMvc.perform(get("/renovation/all/" + userId))
                .andExpect(status().isOk())
                .andExpect(view().name("allRenovations"));
    }

    @Test
    void ViewAllRenovations_UserIsInValid_AllRenovationPageShown() throws Exception {
        mockMvc.perform(get("/renovation/all/2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void ViewAllRenovations_UserHasRenovations_AllRenovationAreShown() throws Exception {
        RenovationRecord userRecord = saveRecords(currentUserProfile);

        // The user id 1 is the uid of valid_User1
        MvcResult result = mockMvc.perform(get("/renovation/all/" + userId)
                        .param("pageNo", "4")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("allRenovations"))
                .andExpect(model().attribute("hasRenovations", true))
                .andExpect(model().attribute("userId", userId))
                .andExpect(model().attribute("pageNo", 4))
                .andReturn();
        ModelAndView modelAndView = result.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        List<RenovationRecord> modelRecords = (List<RenovationRecord>) modelAndView.getModel().get("navRenovationRecords");
        Assertions.assertNotNull(modelRecords);
        Assertions.assertEquals(userRecord.getRenovationId(), modelRecords.getFirst().getRenovationId());
        Assertions.assertEquals(modelRecords.getFirst().getName(), userRecord.getName());
        Assertions.assertEquals(modelRecords.getFirst().getDescription(), userRecord.getDescription());
    }

    @Test
    void ViewAllRenovations_UserHasNoRenovations_NoRenovationAreShown() throws Exception {
        MvcResult result = mockMvc.perform(get("/renovation/all/" + userId))
                .andExpect(status().isOk())
                .andExpect(view().name("allRenovations"))
                .andExpect(model().attribute("hasRenovations", false))
                .andExpect(model().attribute("userId", userId))
                .andReturn();
        ModelAndView modelAndView = result.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        List<RenovationRecord> modelRecords = (List<RenovationRecord>) modelAndView.getModel().get("navRenovationRecords");
        Assertions.assertNotNull(modelRecords);
        Assertions.assertTrue(modelRecords.isEmpty());
    }

    @Test
    void RedirectTooAllRenovations_UserIsInvalid_RedirectToLoginPage() throws Exception {
        SecurityContextHolder.clearContext();
        mockMvc.perform(get("/redirect-all-renovations"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login")); // HAS TO BE
        // LIKE THIS AS THE SECURITY IS REDIRECTING NOT THE CONTROLLER
    }
}