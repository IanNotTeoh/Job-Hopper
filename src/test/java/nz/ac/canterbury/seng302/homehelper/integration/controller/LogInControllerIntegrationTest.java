package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.controller.LoginController;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class LogInControllerIntegrationTest {

    private MockMvc mockMvc;

    @MockBean
    private JavaMailSender javaMailSender;

    @Autowired
    private LoginController loginController; // Real controller


    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(loginController).build();
    }

    @Test
    void LoggingIn_NoErrors_ReturnLoginHtml() throws Exception {
        mockMvc.perform(get("/login").param("error", "false"))
                .andExpect(status().isOk())
                .andExpect(view().name("login.html"))
                .andExpect(model().attributeDoesNotExist("loginError"))
        ;
    }

    @Test
    void LoggingIn_BadCredentials_ErrorCaughtAndDisplayed() throws Exception {
        HttpSession session = Mockito.mock(HttpSession.class);
        when(session.getAttribute("SPRING_SECURITY_LAST_EXCEPTION"))
                .thenReturn(new BadCredentialsException("Invalid username or password"));

        mockMvc.perform(get("/login")
                        .param("error", "true")
                        .sessionAttr("SPRING_SECURITY_LAST_EXCEPTION", new BadCredentialsException("Invalid username or password")))
                .andExpect(status().isOk())
                .andExpect(view().name("login.html"))
                .andExpect(model().attribute("loginError", "Invalid username or password"));
    }


    @Test
    void LoggingIn_NoError_LoginHtmlReturned() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login.html"))
                .andExpect(model().attributeDoesNotExist("loginError"));
    }

    @Test
    void LoggingIn_LongErrorMessage_MessageDisplayed() throws Exception {
        String longMessage = "Invalid".repeat(100);
        mockMvc.perform(get("/login")
                        .param("error", "true")
                        .sessionAttr("SPRING_SECURITY_LAST_EXCEPTION", new BadCredentialsException(longMessage)))
                .andExpect(status().isOk())
                .andExpect(view().name("login.html"))
                .andExpect(model().attribute("loginError", longMessage));
    }


    @Test
    void LoggingIn_MultipleExceptions_OnlyBadCredentialsShown() throws Exception {
        mockMvc.perform(get("/login")
                        .param("error", "true")
                        .sessionAttr("SPRING_SECURITY_LAST_EXCEPTION",
                                new BadCredentialsException("Bad credentials 1"))
                        .sessionAttr("SOME_OTHER_EXCEPTION",
                                new RuntimeException("Another error")))
                .andExpect(status().isOk())
                .andExpect(view().name("login.html"))
                .andExpect(model().attribute("loginError", "Bad credentials 1")); // Only the right one should be used
    }

    @Test
    void LoggingIn_UserNotCodeRegister_NotRegisterConfirmError() throws Exception {
        mockMvc.perform(get("/login")
                        .param("error", "true")
                        .sessionAttr("SPRING_SECURITY_LAST_EXCEPTION",
                                new BadCredentialsException("User not registered, please try again")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/sign-up-code"));
    }

    @Test
    void LoggingIn_UrlFalse_NoMessage() throws Exception {
        mockMvc.perform(get("/login")
                        .param("userJustRegister", "false")
                        .param("error", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("login.html"))
                .andExpect(model().attributeDoesNotExist("signUpCodeSuccess"));
    }

    @Test
    void LoggingIn_UrlTrue_ShowsActivationMessage() throws Exception {
        mockMvc.perform(get("/login")
                        .param("userJustRegister", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("login.html"))
                .andExpect(model().attribute("signUpCodeSuccess", "Your account has been activated, please log in"));
    }

    @Test
    void LoggingIn_UrlRandom_NoMessage() throws Exception {
        mockMvc.perform(get("/login")
                        .param("userJustRegister", "kdjfkdUFDK12342")
                        .param("error", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("login.html"))
                .andExpect(model().attributeDoesNotExist("signUpCodeSuccess"));
    }


}
