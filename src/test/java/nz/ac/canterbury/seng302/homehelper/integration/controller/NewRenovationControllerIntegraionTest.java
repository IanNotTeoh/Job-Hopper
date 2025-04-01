package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.NewRenovationRecordController;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class NewRenovationControllerIntegraionTest {

    private MockMvc mockMvc;
    @MockBean
    private JavaMailSender javaMailSender;
    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", validUserPassword);
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NewRenovationRecordController newRenovationRecordController;

    public NewRenovationControllerIntegraionTest() {}

    @BeforeEach
    void resetRepository() {
        userRepository.deleteAll();
        SecurityContextHolder.clearContext();
    }

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(newRenovationRecordController).build();
    }

    private void saveUser(){
        // Register a user in the repository
        userRepository.save(validUser);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(validUser.getEmail(), validUserPassword));
    }

    @Test
    public void testNewRecord_NotLoggedIn_RedirectToLogin() throws Exception {
        mockMvc.perform(get("/renovation/new"))
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    public void testNewRecord_LoggedIn_ReturnsNewRecordPage() throws Exception {
        saveUser();
        mockMvc.perform(get("/renovation/new"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("new/" + validUser.getUid()));
    }

    @Test
    public void testDisplayNewRecord_ValidUser_ReturnsNewRecordPage() throws Exception {
        saveUser();
        mockMvc.perform(get("/renovation/new/" + validUser.getUid()))
                .andExpect(status().isOk())
                .andExpect(view().name("newRecord.html"));
    }

    @Test
    public void testSubmitRecord_SuccessfulCreation_RedirectsToView() throws Exception {
        saveUser();
        mockMvc.perform(post("/renovation/new/" + validUser.getUid())
                        .param("name", "Kitchen Renovation")
                        .param("description", "Complete kitchen overhaul")
                        .param("rooms", "kitchen, living room"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/view/1"));
    }
}