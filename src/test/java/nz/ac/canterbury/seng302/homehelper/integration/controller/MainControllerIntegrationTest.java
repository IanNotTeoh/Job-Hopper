package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class MainControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @MockBean
    private JavaMailSender javaMailSender;

    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile(
            "Greyrat", "Lucy", "lucygreyrat@gmail.com", "D:\\Users\\Markus\\Pictures\\Skink02.png", validUserPassword
    );


    @BeforeEach
    void resetRepository() {
        userRepository.deleteAll();
        userService.addUser(validUser);
    }

    @Test
    public void ViewMain_NoUserLoggedIn_RedirectToLogin() throws Exception {
        mockMvc.perform(get("/main"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login")); // more flexible match
    }

    @Test
    @WithMockUser(username = "lucygreyrat@gmail.com", roles = {"USER"})
    public void ShowNavbar_KnownUserLoggedIn_ShowUserName() throws Exception {
        mockMvc.perform(get("/main"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("loggedIn", true))
                .andExpect(model().attribute("navFirstName", validUser.getFirstName()));
    }

    @Test
    @WithMockUser(username = "lucygreyrat@gmail.com", roles = {"USER"})
    public void ShowNavbarImage_LoggedInWithProfileImage_ImagePathwayPassed() throws Exception {
        mockMvc.perform(get("/main"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("navProfileImage", "/profilePic/Skink02.png"));
    }
}



