package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.ForgotPasswordController;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.SendEmailService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
public class ForgotPasswordControllerTest {

    @Autowired
    private ForgotPasswordController forgotPasswordController;

    private MockMvc mockMvc;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private UserService userService;

    @MockBean
    private SendEmailService sendEmailService;

    @PostConstruct // Set up MockMvc manually
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(forgotPasswordController).build();
    }

    @AfterEach
    void resetRepository() {
        userRepository.deleteAll();
    }

    @Test
    void RedirectToForgotPassword_ValidEmail_EmailSends() throws Exception {
        mockMvc.perform(post("/forgotPassword")
                        .param("email", "blah@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(view().name("forgotPassword.html"));
    }

}
