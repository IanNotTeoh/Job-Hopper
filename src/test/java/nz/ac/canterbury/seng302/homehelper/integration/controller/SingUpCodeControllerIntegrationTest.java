package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.TempUserRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
public class SingUpCodeControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TempUserRepository tempUserRepository;

    @MockBean
    private JavaMailSender mailSender;

    private MockMvc mockMvc;

    @AfterEach
    public void cleanUp() {
        userRepository.deleteAll();
        tempUserRepository.deleteAll();
    }

    @Test
    void GetSignupCode_ReturnsSignupCodePage() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        mockMvc.perform(get("/signupcode"))
                .andExpect(status().isOk())
                .andExpect(view().name("signUpCode"))
                .andExpect(content().string(containsString("Verify Your Registration")));
    }

    @Test
    void PostSignupCode_ValidUUID_RedirectsToLogin() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        UUID code = UUID.randomUUID();
        TempUser user = new TempUser("Jhoon", "Doe", "test@gmail.com",
                "Hello1234!");
        user.setUniqueCode(code);
        user = tempUserRepository.save(user);

        mockMvc.perform(post("/signupcode")
                        .param("uniqueCode", code.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?userJustRegister=Your+account+has+been+activated%2C+please+log+in"));

        UserProfile updatedUser = userRepository.findByEmail(user.getEmail()).orElseThrow();
        assertNotNull(updatedUser);
    }

    @Test
    void PostSignupCode_InvalidUUIDFormat_ShowsErrorMessage() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        mockMvc.perform(post("/signupcode")
                        .param("uniqueCode", "not-a-valid-uuid"))
                .andExpect(status().isOk())
                .andExpect(view().name("signUpCode"))
                .andExpect(model().attribute("errorMessage", "Signup code invalid"));
    }

    @Test
    void PostSignupCode_UUIDNotFound_ShowsErrorMessage() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        mockMvc.perform(post("/signupcode")
                        .param("uniqueCode", UUID.randomUUID().toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("signUpCode"))
                .andExpect(model().attribute("errorMessage", "Signup code invalid"));
    }

    @Test
    void PostSignupCode_EmptyCode_ShowsErrorMessage() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        mockMvc.perform(post("/signupcode")
                        .param("uniqueCode", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("signUpCode"))
                .andExpect(model().attribute("errorMessage", "Signup code invalid"));
    }


}
