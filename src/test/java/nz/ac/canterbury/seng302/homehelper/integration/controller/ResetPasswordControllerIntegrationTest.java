package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.ResetPasswordController;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc(addFilters = false)
@SpringBootTest
public class ResetPasswordControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ResetPasswordController resetPasswordController;

    @Autowired
    private UserValidator userValidator;

    @MockBean
    private JavaMailSender javaMailSender;

    @PostConstruct // Set up MockMvc manually
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(resetPasswordController).build();
    }

    @Test
    void GetResetPasswordPage_NoParams_ReturnsResetPasswordView() throws Exception {
        mockMvc.perform(get("/resetPassword"))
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

        mockMvc.perform(post("/resetPassword")
                        .param("newPassword", "1234Test!")
                        .param("newPasswordRetype", "1234Test!"))
                .andExpect(status().isOk())
                .andExpect(view().name("resetPassword.html"))
                .andExpect(model().attributeExists("resetSuccess"))
                .andExpect(model().attribute("resetSuccess", true));
    }

    @Test
    void PostResetPassword_WeakPassword_PasswordResetFails() throws Exception {
        String newPassword = "weak";
        List<String> errors = new ArrayList<>();
        userValidator.validatePassword(newPassword, errors);

        mockMvc.perform(post("/resetPassword")
                        .param("newPassword", "weak")
                        .param("newPasswordRetype", "weak"))
                .andExpect(status().isOk())
                .andExpect(view().name("resetPassword.html"))
                .andExpect(model().attribute("resetSuccess", false))
                .andExpect(model().attribute("errorMessage", String.join(", ", errors)));
    }
}