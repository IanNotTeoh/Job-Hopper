package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.UpdatePasswordController;
import nz.ac.canterbury.seng302.homehelper.controller.UserProfileController;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class UpdatePasswordControllerIntegrationTest {
    private MockMvc mockMvc;

    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", validUserPassword);

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private final AuthenticationManager authenticationManager;

    @Autowired
    private UpdatePasswordController updatePasswordController;

    @Autowired
    private final PasswordEncoder passwordEncoder;

    @MockBean
    private JavaMailSender javaMailSender;

        @Autowired
        public UpdatePasswordControllerIntegrationTest(AuthenticationManager authenticationManager, PasswordEncoder passwordEncoder) {
            this.authenticationManager = authenticationManager;
            this.passwordEncoder = passwordEncoder;
        }

        @BeforeEach
        void resetRepository() {
            userRepository.deleteAll();
            SecurityContextHolder.clearContext();
        }

        @PostConstruct
        public void setup() {
            mockMvc = MockMvcBuilders.standaloneSetup(updatePasswordController).build();
        }

        private void saveUser1() {
            userService.addUser(validUser);
            // the uid of validUser_1
            userRepository.clearUniqueCode(1L);
            Authentication key = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(validUser.getEmail(),
                            validUserPassword));
            SecurityContextHolder.getContext().setAuthentication(key);
        }

        @Test
        public void ViewUpdatePassword_NoUserLoggedIn_RedirectToLogin() throws Exception {
            mockMvc.perform(get("/redirectUpdatePassword"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(view().name("redirect:/login"));
        }

        @Test
        public void ViewUpdatePassword_UserLoggedIn_RedirectToViewUpdatePassword() throws Exception {
            saveUser1();

            mockMvc.perform(get("/redirectUpdatePassword"))
                    .andExpect(status().is3xxRedirection()) //redirect to profile 1 since it's the first user
                    .andExpect(view().name("redirect:/profile/editProfile/updatePassword/" + 1));
        }

        @Test
        public void TryToViewUser2UpdatePassword_UserLoggedInIsNotUser2_RedirectedToErrorPage() throws Exception {
            saveUser1();

            String errorMessage = "Oops, you're not allowed to access this!";
            mockMvc.perform(get("/profile/editProfile/updatePassword/" + 2))
                    .andExpect(model().attribute("error", errorMessage))
                    .andExpect(status().isOk())
                    .andExpect(forwardedUrl("/error"));
            userRepository.deleteAll();
        }

        @Test
        public void ViewUser1UpdatePassword_UserLoggedInIsUser1_User1UpdatePasswordShown() throws Exception {
            saveUser1();
            System.out.println(userRepository.findByEmail(SecurityContextHolder.getContext().getAuthentication().getName()).get().getUid());
            mockMvc.perform(get("/profile/editProfile/updatePassword/" + 1))
                    .andExpect(status().isOk())
                    .andExpect(view().name(("updatePassword.html")));
        }

        @Test
        public void SubmitUpdatePasswordForm_UserIsLoggedIn_UserPasswordIsChanged() throws Exception {
            SecurityContextHolder.clearContext();
            saveUser1();
            mockMvc.perform(post("/profile/editProfile/updatePassword/" + 1)
                            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                            .param("newPassword", "hihihi123"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("editProfile.html"));

            UserProfile user = userService.getUserById(1L).get();
            Assertions.assertTrue(passwordEncoder.matches("hihihi123", user.getPassword()));
        }
}
