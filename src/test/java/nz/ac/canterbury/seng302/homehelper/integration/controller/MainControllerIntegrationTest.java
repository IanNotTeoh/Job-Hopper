package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.MainController;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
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
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class MainControllerIntegrationTest {

    private MockMvc mockMvc;
    // The reason for this being necessary is under investigation and will be found during the break
    @MockBean
    private JavaMailSender javaMailSender;

    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", validUserPassword);
    private final String validUserPassword2 = "p@s5WORD";
    private final UserProfile validUser2 = new UserProfile("Markus", "Wulfhart", "mkw15@outlook.com", "D:\\Users\\Markus\\Pictures\\Skink02.png", validUserPassword2);

    @Autowired
    private UserService userService;

    @Autowired
    private final AuthenticationManager authenticationManager;

    @Autowired
    private MainController mainController;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    public MainControllerIntegrationTest(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @BeforeEach
    void resetRepository() {
        SecurityContextHolder.clearContext();
    }

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(mainController).build();
    }

    @Test
    public void ViewMain_NoUserLoggedIn_RedirectToLogin() throws Exception {
        mockMvc.perform(get("/main"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/login"));
    }

    @Test
    public void ShowNavbar_KnownUserLoggedIn_ShowUserName() throws Exception {
        saveUser1();
        mockMvc.perform(get("/main"))
                .andExpect(model().attribute("loggedIn", true))
                .andExpect(model().attribute("firstName", validUser.getFirstName()));
    }

    @Test
    public void ShowNavbarImage_LoggedInNoProfileImage_ImagePathwayPassed() throws Exception {
        saveUser1();
        mockMvc.perform(get("/main"))
                .andExpect(model().attribute("profileImage", "/css/images/default_profile.png/"));
    }

    private void saveUser1() {
        userService.addUser(validUser);
        userRepository.clearUniqueCode(1L);
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(validUser.getEmail(),
                        validUserPassword));
        SecurityContextHolder.getContext().setAuthentication(key);
    }

    @Test
    public void ShowNavbarImage_LoggedInWithProfileImage_ImagePathwayPassed() throws Exception {
        userService.addUser(validUser2);
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(validUser2.getEmail(),
                        validUserPassword2));
        SecurityContextHolder.getContext().setAuthentication(key);
        mockMvc.perform(get("/main"))
                .andExpect(model().attribute("profileImage", "/profilePic/Skink02.png"));
    }


}


