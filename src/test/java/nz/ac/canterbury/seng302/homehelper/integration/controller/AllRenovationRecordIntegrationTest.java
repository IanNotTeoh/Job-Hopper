package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.AllRenovationRecordController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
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
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class AllRenovationRecordIntegrationTest {

    private MockMvc mockMvc;
    private final String validUserPassword_1 = "Password123!";
    private final UserProfile validUser_1 = new UserProfile("Jane", "Doe", "Jane_Doe@gmail.com", validUserPassword_1);
    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private final AuthenticationManager authenticationManager;

    @Autowired
    private AllRenovationRecordController allRenovationRecordController;

    @Autowired
    private RenovationService renovationService;

    @MockBean
    private JavaMailSender javaMailSender;

    @Autowired
    private AllRenovationRecordIntegrationTest(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @BeforeEach
    void resetRepository() {
        userRepository.deleteAll();
        SecurityContextHolder.clearContext();
    }

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(allRenovationRecordController).build();
    }

    private void saveUser1() {
        userService.addUser(validUser_1);
        // the uid of validUser_1
        userRepository.clearUniqueCode(1L);
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(validUser_1.getEmail(),
                        validUserPassword_1));
        SecurityContextHolder.getContext().setAuthentication(key);
    }

    public RenovationRecord saveRecords(UserProfile userProfile) {
        List<String> rooms = List.of("room1", "room2", "room3");
        RenovationRecord record1 = new RenovationRecord("Record1", "A record", userProfile);

        record1.setRoomsList(rooms);

        renovationService.newRenovationRecord(record1);
        return record1;
    }

    @Test
    void RedirectTooAllRenovations_UserIsInvalid_RedirectToLoginPage() throws Exception {
        mockMvc.perform(get("/redirectToAllRenovations"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void RedirectTooAllRenovations_UserIsValid_RedirectToAllRenovationsPage() throws Exception {
        saveUser1();
        mockMvc.perform(get("/redirectToAllRenovations"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("renovation/all/1"));
    }

    @Test
    void ViewAllRenovations_UserIsValid_AllRenovationPageShown() throws Exception {
        saveUser1();
        mockMvc.perform(get("/renovation/all/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("allRecords"));
    }

    @Test
    void ViewAllRenovations_UserIsInValid_AllRenovationPageShown() throws Exception {
        saveUser1();
        mockMvc.perform(get("/renovation/all/2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void ViewAllRenovations_UserHasRenovations_AllRenovationAreShown() throws Exception {
        saveUser1();
        RenovationRecord userRecord = saveRecords(validUser_1);

        // The user id 1 is the uid of valid_User1
        MvcResult result = mockMvc.perform(get("/renovation/all/1"))
                                    .andExpect(status().isOk())
                                    .andExpect(view().name("allRecords"))
                                    .andExpect(model().attribute("hasRenovations", true))
                                    .andExpect(model().attribute("userId", 1L))
                                    .andExpect(view().name("allRecords"))
                                    .andReturn();
        ModelAndView modelAndView = result.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        List<RenovationRecord> modelRecords = (List<RenovationRecord>) modelAndView.getModel().get("renovationRecords");
        Assertions.assertNotNull(modelRecords);
        Assertions.assertEquals(modelRecords.getFirst().getRenovationId(), 1L);
        Assertions.assertEquals(modelRecords.getFirst().getName(), userRecord.getName());
        Assertions.assertEquals(modelRecords.getFirst().getDescription(), userRecord.getDescription());
    }

    @Test
    void ViewAllRenovations_UserHasNoRenovations_NoRenovationAreShown() throws Exception {
        saveUser1();

        // The user id 1 is the uid of valid_User1
        MvcResult result = mockMvc.perform(get("/renovation/all/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("allRecords"))
                .andExpect(model().attribute("hasRenovations", false))
                .andExpect(model().attribute("userId", 1L))
                .andExpect(view().name("allRecords"))
                .andReturn();
        ModelAndView modelAndView = result.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        List<RenovationRecord> modelRecords = (List<RenovationRecord>) modelAndView.getModel().get("renovationRecords");
        Assertions.assertNotNull(modelRecords);
        Assertions.assertTrue(modelRecords.isEmpty());
    }
}
