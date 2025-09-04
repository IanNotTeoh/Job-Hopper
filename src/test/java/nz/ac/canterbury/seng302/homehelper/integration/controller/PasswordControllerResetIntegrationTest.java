package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.PasswordController;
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

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.UUID;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class PasswordControllerResetIntegrationTest {
    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", validUserPassword, BigDecimal.valueOf(50));
    private final UUID user1ResetCode = UUID.fromString("e44589fc-18ad-4f51-87ba-fd69dd4735c4");
    @Autowired
    private final AuthenticationManager authenticationManager;
    private MockMvc mockMvc;
    @Autowired
    private PasswordController passwordController;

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

    @Autowired
    public PasswordControllerResetIntegrationTest(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @BeforeEach
    void resetRepository() {
        userRepository.deleteAll();
        SecurityContextHolder.clearContext();
    }

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(passwordController).build();
    }

    private void saveUser1() {
        validUser.setResetPasswordCode(user1ResetCode);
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
        mockMvc.perform(get("/reset-password/{resetCode}", user1ResetCode))
                .andExpect(status().isOk())
                .andExpect(view().name("resetPassword.html"))
                .andExpect(model().attributeExists("resetSuccess"))
                .andExpect(model().attribute("resetSuccess", false));
    }

    @Test
    void PostResetPassword_ValidPasswords_PasswordResetSuccessful() throws Exception {
        saveUser1();
        String newPassword = "1234Test!";
        String newPasswordRetype = "1234Test!";

        mockMvc.perform(post("/reset-password/{resetCode}", user1ResetCode)
                        .param("newPassword", newPassword)
                        .param("newPasswordRetype", newPasswordRetype))
                .andExpect(status().isFound())
                .andExpect(view().name("redirect:/login"));
    }

    @Test
    void PostResetPassword_WeakPassword_PasswordResetFails() throws Exception {
        String newPassword = "weak";
        HashMap<String, String> errors = new HashMap<>();
        userValidator.validatePassword(newPassword, errors);
        userValidator.validatePasswordUnique(newPassword, validUser, errors);

        mockMvc.perform(post("/reset-password/{resetCode}", user1ResetCode)
                        .param("newPassword", newPassword)
                        .param("newPasswordRetype", newPassword))
                .andExpect(status().isOk())
                .andExpect(view().name("resetPassword.html"))
                .andExpect(model().attribute("resetSuccess", false))
                .andExpect(model().attribute(PASSWORD_ERROR_ATTRIBUTE, INVALID_PASSWORD_FORMAT));
    }

    @Test
    void PostResetPassword_PasswordContainsUserName_PasswordResetFails() throws Exception {
        saveUser1();
        UserProfile user = userService.getUserByResetCode(user1ResetCode).orElse(null);
        String newPassword = user.getFirstName() + "1!aA";
        HashMap<String, String> errors = new HashMap<>();
        userValidator.validatePasswordUnique(newPassword, user, errors);

        mockMvc.perform(post("/reset-password/{resetCode}", user1ResetCode)
                        .param("newPassword", newPassword)
                        .param("newPasswordRetype", newPassword))
                .andExpect(status().isOk())
                .andExpect(view().name("resetPassword.html"))
                .andExpect(model().attribute("resetSuccess", false))
                .andExpect(model().attribute(PASSWORD_ERROR_ATTRIBUTE, PASSWORD_CONTAINS_PERSONAL_INFO));
    }

    @Test
    void PostResetPassword_PasswordContainsUserEmail_PasswordResetFails() throws Exception {
        saveUser1();
        UserProfile user = userService.getUserByResetCode(user1ResetCode).orElse(null);
        String newPassword = user.getEmail().split("@")[0] + "1!aA";
        HashMap<String, String> errors = new HashMap<>();
        userValidator.validatePasswordUnique(newPassword, user, errors);

        mockMvc.perform(post("/reset-password/{resetCode}", user1ResetCode)
                        .param("newPassword", newPassword)
                        .param("newPasswordRetype", newPassword))
                .andExpect(status().isOk())
                .andExpect(view().name("resetPassword.html"))
                .andExpect(model().attribute("resetSuccess", false))
                .andExpect(model().attribute(PASSWORD_ERROR_ATTRIBUTE, PASSWORD_CONTAINS_PERSONAL_INFO));
    }
}