package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.PasswordController;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.SendEmailService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.UUID;

import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class PasswordControllerForgotIntegrationTest {
    private static final String VALID_USER_PASSWORD = "Password123!";
    private UserProfile user;
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @MockBean
    private SendEmailService sendEmailService;

    @Autowired
    private UserValidator userValidator;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private PasswordController passwordController;

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(passwordController).build();
    }

    @BeforeEach
    void resetRepository() {
        userRepository.deleteAll();
        SecurityContextHolder.clearContext();
    }

    private void saveUser1() {
        String uniqueEmail = "passwword+" + java.util.UUID.randomUUID() +
                "@gmail.com";
        user = userService.addUser(new UserProfile("Grey rat", "Lucy", uniqueEmail, VALID_USER_PASSWORD, BigDecimal.valueOf(50)));
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(uniqueEmail,
                        VALID_USER_PASSWORD));
        SecurityContextHolder.getContext().setAuthentication(key);
    }


    @Test
    void GetForgotPasswordPage_NoParams_ReturnsForgotPassword() throws Exception {
        mockMvc.perform(get("/forgot-password"))
                .andExpect(status().isOk())
                .andExpect(view().name("forgotPassword.html"))
                .andExpect(model().attributeExists("emailSent"));
    }

    @Test
    void PostForgotPassword_WithUnregisteredEmail_ReturnsForgotPassword() throws Exception {
        userService.getUserByEmail("unknown@example.com");

        mockMvc.perform(post("/forgot-password").param("email", "unknown@example.com"))
                .andExpect(status().isOk())
                .andExpect(view().name("forgotPassword.html"));
    }

    @Test
    void ScheduledResetCodeSetNull_TimeExceeded_ResetCodeSetNull() {
        saveUser1();
        Duration delay = Duration.ofSeconds(2);
        UUID resetCode = user.getResetPasswordCode();
        Assertions.assertNotNull(userService.getUserByResetCode(resetCode));
        userService.scheduleDeletePasswordResetCode(resetCode, delay);
        await()
                .atMost(Duration.ofSeconds(5))
                .pollInterval(Duration.ofMillis(500))
                .until(() -> resetCode == null);
    }
}