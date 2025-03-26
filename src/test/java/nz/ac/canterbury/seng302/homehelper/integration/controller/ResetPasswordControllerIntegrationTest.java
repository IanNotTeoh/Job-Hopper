package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.controller.ResetPasswordController;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(ResetPasswordController.class)
public class ResetPasswordControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserValidator userValidator;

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
        Mockito.doNothing().when(userValidator).validatePassword(Mockito.anyString(), Mockito.anyList());
        Mockito.doNothing().when(userValidator).confirmationPassword(Mockito.anyString(), Mockito.anyString(), Mockito.anyList());

        mockMvc.perform(post("/resetPassword")
                        .param("newPassword", "ValidPass123")
                        .param("newPasswordRetype", "ValidPass123"))
                .andExpect(status().isOk())
                .andExpect(view().name("resetPassword.html"))
                .andExpect(model().attributeExists("resetSuccess"))
                .andExpect(model().attribute("resetSuccess", true));
    }

    @Test
    void PostResetPassword_WeakPassword_PasswordResetFails() throws Exception {
        Mockito.doAnswer(invocation -> {
            ((List<String>) invocation.getArgument(1)).add("Password is too weak");
            return null;
        }).when(userValidator).validatePassword(Mockito.anyString(), Mockito.anyList());

        mockMvc.perform(post("/resetPassword")
                        .param("newPassword", "weak")
                        .param("newPasswordRetype", "weak"))
                .andExpect(status().isOk())
                .andExpect(view().name("resetPassword.html"))
                .andExpect(model().attributeExists("resetSuccess", "errorMessage"))
                .andExpect(model().attribute("resetSuccess", false))
                .andExpect(model().attribute("errorMessage", "Password is too weak"));
    }
}