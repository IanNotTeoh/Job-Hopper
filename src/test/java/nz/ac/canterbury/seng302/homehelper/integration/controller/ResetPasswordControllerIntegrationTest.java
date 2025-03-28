package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.ResetPasswordController;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.TempUserRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.TempUserService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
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
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class ResetPasswordControllerIntegrationTest {
    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", validUserPassword);
    private final AuthenticationManager authenticationManager;
    private final UUID user1ResetCode = UUID.fromString("e44589fc-18ad-4f51-87ba-fd69dd4735c4");

    private MockMvc mockMvc;

    @Autowired
    private ResetPasswordController resetPasswordController;

    @Autowired
    private UserRepository userRepository;

    @MockBean
    private TempUserRepository tempUserRepository;

    @MockBean
    private TempUserService tempUserService;

    @Autowired
    private UserValidator userValidator;

    @Autowired
    private UserService userService;

    @MockBean
    private JavaMailSender javaMailSender;

    @BeforeEach
    void resetRepository() {
        userRepository.deleteAll();
        SecurityContextHolder.clearContext();
    }

    @Autowired
    public ResetPasswordControllerIntegrationTest(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(resetPasswordController).build();
    }

    private void saveUser1() {
        UserProfile user = userService.addUser(validUser);
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(validUser.getEmail(),
                        validUserPassword));
        SecurityContextHolder.getContext().setAuthentication(key);
    }

    @Test
    void GetResetPasswordPage_ValidUser_ReturnsResetPasswordView() throws Exception {
        saveUser1();
        Assertions.assertNotNull(userService.getUserByResetCode(user1ResetCode));
        mockMvc.perform(get("/resetPassword/{resetCode}", user1ResetCode))
                .andExpect(status().isOk())
                .andExpect(view().name("resetPassword.html"))
                .andExpect(model().attributeExists("resetSuccess"))
                .andExpect(model().attribute("resetSuccess", false));
    }

    @Test
    void PostResetPassword_ValidPasswords_PasswordResetSuccessful() throws Exception {
        String newPassword = "1234Test!";
        String newPasswordRetype = "1234Test!";
        List<String> errors = new ArrayList<>();
        userValidator.validatePassword(newPassword, errors);
        userValidator.confirmationPassword(newPassword, newPasswordRetype, errors);

        mockMvc.perform(post("/resetPassword/{resetCode}", user1ResetCode)
                        .param("newPassword", "1234Test!")
                        .param("newPasswordRetype", "1234Test!"))
                .andExpect(status().isFound())
                .andExpect(view().name("redirect:/login"));
    }

    @Test
    void PostResetPassword_WeakPassword_PasswordResetFails() throws Exception {
        String newPassword = "weak";
        List<String> errors = new ArrayList<>();
        userValidator.validatePassword(newPassword, errors);

        mockMvc.perform(post("/resetPassword/{resetCode}", user1ResetCode)
                        .param("newPassword", "weak")
                        .param("newPasswordRetype", "weak"))
                .andExpect(status().isOk())
                .andExpect(view().name("resetPassword.html"))
                .andExpect(model().attribute("resetSuccess", false))
                .andExpect(model().attribute("errorMessage", String.join(", ", errors)));
    }

//    @Test
//    void PostResetPassword_PasswordContainsUserName_PasswordResetFails() throws Exception {
//        saveUser1();
//        Optional<UserProfile> user = userService.getUserByResetCode(user1ResetCode);
//        String newPassword = user.get().getFirstName() + "1!aA";
//        List<String> errors = new ArrayList<>();
//        userValidator.validatePasswordUnique(newPassword, user, errors);
//
//        mockMvc.perform(post("/resetPassword/{resetCode}", user1ResetCode)
//                        .param("newPassword", newPassword)
//                        .param("newPasswordRetype", newPassword))
//                .andExpect(status().isOk())
//                .andExpect(view().name("resetPassword.html"))
//                .andExpect(model().attribute("resetSuccess", false))
//                .andExpect(model().attribute("errorMessage", String.join(", ", errors)));
//    }
//
//    @Test
//    void PostResetPassword_PasswordContainsUserEmail_PasswordResetFails() throws Exception {
//        saveUser1();
//        Optional<UserProfile> user = userService.getUserByResetCode(user1ResetCode);
//        String newPassword = user.get().getEmail().split("@")[0] + "1!aA";
//        List<String> errors = new ArrayList<>();
//        userValidator.validatePasswordUnique(newPassword, user, errors);
//
//        mockMvc.perform(post("/resetPassword/{resetCode}", user1ResetCode)
//                        .param("newPassword", newPassword)
//                        .param("newPasswordRetype", newPassword))
//                .andExpect(status().isOk())
//                .andExpect(view().name("resetPassword.html"))
//                .andExpect(model().attribute("resetSuccess", false))
//                .andExpect(model().attribute("errorMessage", String.join(", ", errors)));
//    }
}