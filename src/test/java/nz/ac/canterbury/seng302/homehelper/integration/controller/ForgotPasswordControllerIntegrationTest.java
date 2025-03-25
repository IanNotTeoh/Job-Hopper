package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.controller.ForgotPasswordController;
import nz.ac.canterbury.seng302.homehelper.service.SendEmailService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.*;
import java.util.Optional;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(ForgotPasswordController.class)class ForgotPasswordControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private SendEmailService sendEmailService;

    @MockBean
    private UserValidator userValidator;

    @Test
    void testGetForgotPasswordPage() throws Exception {
        mockMvc.perform(get("/forgotPassword"))
                .andExpect(status().isOk())
                .andExpect(view().name("forgotPassword.html"))
                .andExpect(model().attributeExists("emailSent"));
    }

    @Test
    void testPostForgotPassword_WithUnregisteredEmail() throws Exception {
        when(userService.getUserByEmail("unknown@example.com")).thenReturn(Optional.empty());

        mockMvc.perform(post("/forgotPassword").param("email", "unknown@example.com"))
                .andExpect(status().isOk())
                .andExpect(view().name("forgotPassword.html"))
                .andExpect(model().attributeExists("emailError"))
                .andExpect(model().attribute("emailError", "Email is not registered"));
    }
}
