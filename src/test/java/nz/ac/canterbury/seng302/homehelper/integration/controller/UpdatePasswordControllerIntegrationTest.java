package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.UpdatePasswordController;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class UpdatePasswordControllerIntegrationTest {
    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", validUserPassword);
    @Autowired
    private final AuthenticationManager authenticationManager;
    @Autowired
    private final PasswordEncoder passwordEncoder;
    private MockMvc mockMvc;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UpdatePasswordController updatePasswordController;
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
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(validUser.getEmail(),
                        validUserPassword));
        SecurityContextHolder.getContext().setAuthentication(key);
    }

    @Test
    public void ViewUpdatePassword_NoUserLoggedIn_RedirectToLogin() throws Exception {
        mockMvc.perform(get("/redirect-update-password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/login"));
    }

    @Test
    public void ViewUpdatePassword_UserLoggedIn_RedirectToViewUpdatePassword() throws Exception {
        saveUser1();

        mockMvc.perform(get("/redirect-update-password"))
                .andExpect(status().is3xxRedirection()) //redirect to profile 1 since it's the first user
                .andExpect(view().name("redirect:/profile/edit-profile/update-password/" + 1));
    }

    @Test
    public void TryToViewUser2UpdatePassword_UserLoggedInIsNotUser2_RedirectedToErrorPage() throws Exception {
        saveUser1();
        mockMvc.perform(get("/profile/edit-profile/update-password/" + 2))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
        userRepository.deleteAll();
    }

    @Test
    public void ViewUser1UpdatePassword_UserLoggedInIsUser1_User1UpdatePasswordShown() throws Exception {
        saveUser1();
        mockMvc.perform(get("/profile/edit-profile/update-password/" + 1))
                .andExpect(status().isOk())
                .andExpect(view().name(("updatePassword.html")));
    }

    @Test
    public void SubmitUpdatePasswordForm_UserIsLoggedInAndNewPasswordValid_UserPasswordIsChanged() throws Exception {
        SecurityContextHolder.clearContext();
        saveUser1();
        String newPassword = "TheNewPassword1!";
        mockMvc.perform(post("/profile/edit-profile/update-password/" + 1)
                        .param("retypeNewPassword", newPassword)
                        .param("newPassword", newPassword)
                        .param("oldPassword", validUserPassword))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile/redirect-edit-profile"));


        UserProfile user = userService.getUserById(1L).get();
        Assertions.assertTrue(passwordEncoder.matches(newPassword, user.getPassword()));
    }

    @Test
    public void SubmitUpdatePasswordForm_NewPasswordContainsLastName_UserPasswordIsNotChanged() throws Exception {
        SecurityContextHolder.clearContext();
        saveUser1();
        String newPassword = "TheNewLucy1!";
        mockMvc.perform(post("/profile/edit-profile/update-password/" + 1)
                        .param("retypeNewPassword", newPassword)
                        .param("newPassword", newPassword)
                        .param("oldPassword", validUserPassword))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePassword.html"));

        UserProfile user = userService.getUserById(1L).get();
        Assertions.assertFalse(passwordEncoder.matches(newPassword, user.getPassword()));
    }

    @Test
    public void SubmitUpdatePasswordForm_NewPasswordContainsLastName_UpdatePasswordFormReturnedWithFieldsPopulated() throws Exception {
        SecurityContextHolder.clearContext();
        saveUser1();
        String newPassword = "TheNewLucy1!";
        String expectedErrorMessage = "Your password cannot contain any information from your name or email.";
        mockMvc.perform(post("/profile/edit-profile/update-password/" + 1)
                        .param("retypeNewPassword", newPassword)
                        .param("newPassword", newPassword)
                        .param("oldPassword", validUserPassword))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePassword.html"))
                .andExpect(model().attribute("retypeNewPassword", newPassword))
                .andExpect(model().attribute("newPassword", newPassword))
                .andExpect(model().attribute("oldPassword", validUserPassword))
                .andExpect(model().attribute("retypeNewPassword", newPassword))
                .andExpect(model().attribute("errorMessage", expectedErrorMessage));
    }

    @Test
    public void SubmitUpdatePasswordForm_NewPasswordContainsFirstName_UserPasswordIsNotChanged() throws Exception {
        SecurityContextHolder.clearContext();
        saveUser1();
        String newPassword = "TheNewGreyrat1!";
        mockMvc.perform(post("/profile/edit-profile/update-password/" + 1)
                        .param("retypeNewPassword", newPassword)
                        .param("newPassword", newPassword)
                        .param("oldPassword", validUserPassword))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePassword.html"));

        UserProfile user = userService.getUserById(1L).get();
        Assertions.assertFalse(passwordEncoder.matches(newPassword, user.getPassword()));
    }

    @Test
    public void SubmitUpdatePasswordForm_NewPasswordContainsFirstName_UpdatePasswordFormReturnedWithFieldsPopulated() throws Exception {
        SecurityContextHolder.clearContext();
        saveUser1();
        String newPassword = "TheNewLucy1!";
        String expectedErrorMessage = "Your password cannot contain any information from your name or email.";
        mockMvc.perform(post("/profile/edit-profile/update-password/" + 1)
                        .param("retypeNewPassword", newPassword)
                        .param("newPassword", newPassword)
                        .param("oldPassword", validUserPassword))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePassword.html"))
                .andExpect(model().attribute("retypeNewPassword", newPassword))
                .andExpect(model().attribute("newPassword", newPassword))
                .andExpect(model().attribute("oldPassword", validUserPassword))
                .andExpect(model().attribute("retypeNewPassword", newPassword))
                .andExpect(model().attribute("errorMessage", expectedErrorMessage));
    }

    @Test
    public void SubmitUpdatePasswordForm_NewPasswordContainsEmail_UserPasswordIsNotChanged() throws Exception {
        SecurityContextHolder.clearContext();
        saveUser1();
        String newPassword = "Thelucygreyrat1!";
        mockMvc.perform(post("/profile/edit-profile/update-password/" + 1)
                        .param("retypeNewPassword", newPassword)
                        .param("newPassword", newPassword)
                        .param("oldPassword", validUserPassword))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePassword.html"));

        UserProfile user = userService.getUserById(1L).get();
        Assertions.assertFalse(passwordEncoder.matches(newPassword, user.getPassword()));
    }

    @Test
    public void SubmitUpdatePasswordForm_NewPasswordContainsEmail_UpdatePasswordFormReturnedWithFieldsPopulated() throws Exception {
        SecurityContextHolder.clearContext();
        saveUser1();
        String newPassword = "Thelucygreyrat1!";
        String expectedErrorMessage = "Your password cannot contain any information from your name or email.";
        mockMvc.perform(post("/profile/edit-profile/update-password/" + 1)
                        .param("retypeNewPassword", newPassword)
                        .param("newPassword", newPassword)
                        .param("oldPassword", validUserPassword))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePassword.html"))
                .andExpect(model().attribute("retypeNewPassword", newPassword))
                .andExpect(model().attribute("newPassword", newPassword))
                .andExpect(model().attribute("oldPassword", validUserPassword))
                .andExpect(model().attribute("retypeNewPassword", newPassword))
                .andExpect(model().attribute("errorMessage", expectedErrorMessage));
    }

    @Test
    public void SubmitUpdatePasswordForm_OldPasswordInvalid_UserPasswordIsNotChanged() throws Exception {
        SecurityContextHolder.clearContext();
        saveUser1();
        String newPassword = "TheNewPassword1!";
        mockMvc.perform(post("/profile/edit-profile/update-password/" + 1)
                        .param("retypeNewPassword", newPassword)
                        .param("newPassword", newPassword)
                        .param("oldPassword", validUserPassword + "wrong"))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePassword.html"));

        UserProfile user = userService.getUserById(1L).get();
        Assertions.assertFalse(passwordEncoder.matches(newPassword, user.getPassword()));
    }

    @Test
    public void SubmitUpdatePasswordForm_OldPasswordInvalid_UpdatePasswordFormReturnedWithFieldsPopulated() throws Exception {
        SecurityContextHolder.clearContext();
        saveUser1();
        String newPassword = "TheNewPassword1!";
        String expectedErrorMessage = "Your old password is incorrect";
        mockMvc.perform(post("/profile/edit-profile/update-password/" + 1)
                        .param("retypeNewPassword", newPassword)
                        .param("newPassword", newPassword)
                        .param("oldPassword", validUserPassword + "wrong"))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePassword.html"))
                .andExpect(model().attribute("retypeNewPassword", newPassword))
                .andExpect(model().attribute("newPassword", newPassword))
                .andExpect(model().attribute("oldPassword", validUserPassword + "wrong"))
                .andExpect(model().attribute("retypeNewPassword", newPassword))
                .andExpect(model().attribute("errorMessage", expectedErrorMessage));
    }

    @Test
    public void SubmitUpdatePasswordForm_RetypePasswordDontMatch_UserPasswordIsNotChanged() throws Exception {
        SecurityContextHolder.clearContext();
        saveUser1();
        String newPassword = "TheNewPassword1!";
        mockMvc.perform(post("/profile/edit-profile/update-password/" + 1)
                        .param("retypeNewPassword", newPassword + "1")
                        .param("newPassword", newPassword)
                        .param("oldPassword", validUserPassword))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePassword.html"));

        UserProfile user = userService.getUserById(1L).get();
        Assertions.assertFalse(passwordEncoder.matches(newPassword, user.getPassword()));
    }

    @Test
    public void SubmitUpdatePasswordForm_RetypePasswordDontMatch_UpdatePasswordFormReturnedWithFieldsPopulated() throws Exception {
        SecurityContextHolder.clearContext();
        saveUser1();
        String newPassword = "TheNewPassword1!";
        String expectedErrorMessage = "The new passwords do not match";
        mockMvc.perform(post("/profile/edit-profile/update-password/" + 1)
                        .param("retypeNewPassword", newPassword + "1")
                        .param("newPassword", newPassword)
                        .param("oldPassword", validUserPassword))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePassword.html"))
                .andExpect(model().attribute("retypeNewPassword", newPassword + "1"))
                .andExpect(model().attribute("newPassword", newPassword))
                .andExpect(model().attribute("oldPassword", validUserPassword))
                .andExpect(model().attribute("retypeNewPassword", newPassword + "1"))
                .andExpect(model().attribute("errorMessage", expectedErrorMessage));
    }
}
