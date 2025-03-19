package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import nz.ac.canterbury.seng302.homehelper.controller.UserProfileController;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class UserProfileIntegrationTest {

    private MockMvc mockMvc;

    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", validUserPassword);

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private final AuthenticationManager authenticationManager;

    @Autowired
    private UserProfileController userProfileController;
    @MockBean
    private JavaMailSender javaMailSender;

    @Autowired
    public UserProfileIntegrationTest(AuthenticationManager authenticationManager, EntityManager entityManager) {
        this.authenticationManager = authenticationManager;
    }

    @BeforeEach
    void resetRepository() {
        userRepository.deleteAll();
        SecurityContextHolder.clearContext();
    }


    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(userProfileController).build();
    }

    private void saveUser1() {
        userService.addUser(validUser, validUserPassword);
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(validUser.getEmail(),
                        validUserPassword));
        SecurityContextHolder.getContext().setAuthentication(key);
    }

    @Test
    public void ViewUserProfile_NoUserLoggedIn_RedirectToLogin() throws Exception {
        mockMvc.perform(get("/redirectToUserProfile"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/login"));
    }

    @Test
    public void ViewUserProfile_UserLoggedIn_RedirectToUserProfile() throws Exception {
        System.out.println("1");
        saveUser1();

        mockMvc.perform(get("/redirectToUserProfile"))
                .andExpect(status().is3xxRedirection()) //redirect to profile 1 since it's the first user
                .andExpect(view().name("redirect:profile/1"));
    }

    @Test
    public void TryToViewUserProfile2_UserLoggedInIsNotUser2_RedirectedToErrorPage() throws Exception {
        System.out.println("2");
        saveUser1();

        String errorMessage = "Oops you're not allowed to that!";
        mockMvc.perform(get("/profile/2"))
                .andExpect(model().attribute("error", errorMessage))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/error"));
        userRepository.deleteAll();
    }

    @Test
    public void ViewUserProfile1_UserLoggedInIsUser1_User1ProfileShown() throws Exception {
        System.out.println("3");
        saveUser1();
        System.out.println(userRepository.findByEmail(SecurityContextHolder.getContext().getAuthentication().getName()).get().getUid());
        mockMvc.perform(get("/profile/1"))
                .andExpect(status().isOk())
                .andExpect(view().name(("userProfile")))
                .andExpect(model().attribute("firstName", validUser.getFirstName()))
                .andExpect(model().attribute("lastName", validUser.getLastName()))
                .andExpect(model().attribute("email", validUser.getEmail()))
                .andExpect(model().attribute("timeStamp", validUser.getCreatedTimestamp()));

    }
}


