package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.TempUserRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.SubscriptionService;
import nz.ac.canterbury.seng302.homehelper.service.TempUserService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.utility.GlobalModelAttributes;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.INVALID_SIGNUP_CODE;
import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.SIGNUP_CODE_ERROR_ATTRIBUTE;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest
@Import(UserAuthenticationControllerSignUpCodeIntegrationTest.NoGlobalModelAttributesConfig.class)
public class UserAuthenticationControllerSignUpCodeIntegrationTest {

    @TestConfiguration
    static class NoGlobalModelAttributesConfig {

        @MockBean
        private UserService userService;

        @MockBean
        private RenovationService renovationService;

        @Bean
        public GlobalModelAttributes globalModelAttributes(UserService userService, RenovationService renovationService, SubscriptionService subscriptionService) {
            return new GlobalModelAttributes(userService, renovationService, subscriptionService) {
                @Override
                public void addNavBarAttributes(org.springframework.ui.Model model) {
                    // Disable logic for test context
                    model.addAttribute("loggedIn", false); // Optional: mimic minimal default
                }
            };
        }
    }



    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TempUserRepository tempUserRepository;

    @Autowired
    private TempUserService tempUserService;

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

        mockMvc.perform(get("/sign-up-code"))
                .andExpect(status().isOk())
                .andExpect(view().name("signUpCode"))
                .andExpect(content().string(containsString("Verify Your Registration")));
    }

    @Test
    void PostSignupCode_ValidUniqueCode_RedirectsToLogin() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        Integer code = tempUserService.createUniqueSignupCode();
        TempUser user = new TempUser("Jhoon", "Doe", "test@gmail.com",
                "Hello1234!");
        user.setUniqueCode(code);
        user = tempUserRepository.save(user);

        mockMvc.perform(post("/sign-up-code")
                        .param("uniqueCode", code.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?userJustRegister=true"));

        UserProfile updatedUser = userRepository.findByEmail(user.getEmail()).orElseThrow();
        assertNotNull(updatedUser);
    }

    @Test
    void PostSignupCode_InvalidUniqueCodeFormat_ShowsErrorMessage() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        mockMvc.perform(post("/sign-up-code")
                        .param("uniqueCode", "not-a-valid-uuid"))
                .andExpect(status().isOk())
                .andExpect(view().name("signUpCode"))
                .andExpect(model().attribute(SIGNUP_CODE_ERROR_ATTRIBUTE, INVALID_SIGNUP_CODE));
    }

    @Test
    void PostSignupCode_UniqueCodeNotFound_ShowsErrorMessage() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        Integer code = tempUserService.createUniqueSignupCode();

        mockMvc.perform(post("/sign-up-code")
                        .param("uniqueCode", code.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("signUpCode"))
                .andExpect(model().attribute(SIGNUP_CODE_ERROR_ATTRIBUTE, INVALID_SIGNUP_CODE));
    }

    @Test
    void PostSignupCode_EmptyCode_ShowsErrorMessage() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        mockMvc.perform(post("/sign-up-code")
                        .param("uniqueCode", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("signUpCode"))
                .andExpect(model().attribute(SIGNUP_CODE_ERROR_ATTRIBUTE, INVALID_SIGNUP_CODE));
    }
}
