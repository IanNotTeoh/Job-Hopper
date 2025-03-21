package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.AllRenovationRecordController;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.RecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class AllRenovationRecordIntegrationTest {

    private MockMvc mockMvc;
    private final String validUserPassword_1 = "Password123!";
    private final UserProfile validUser_1 = new UserProfile("Jane", "Doe", "Jane_Doe@gmail.com", validUserPassword_1);
    private final String validUserPassword_2 = "Password123!1";
    private final UserProfile validUser_2 = new UserProfile("Jhon", "Doe", "Jhon_Doe@gmail.com", validUserPassword_2);

    @Autowired
    private UserService userService;


    @Autowired
    private UserRepository userRepository;

    @Autowired
    private final AuthenticationManager authenticationManager;

    @Autowired
    private AllRenovationRecordController allRenovationRecordController;

    @Autowired
    private RecordRepository recordRepository;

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
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(validUser_1.getEmail(),
                        validUserPassword_1));
        SecurityContextHolder.getContext().setAuthentication(key);
    }


    private void saveUser2() {
        userService.addUser(validUser_2);
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(validUser_2.getEmail(),
                        validUserPassword_2));
        SecurityContextHolder.getContext().setAuthentication(key);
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
}
