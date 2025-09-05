package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.persistence.EntityManager;
import nz.ac.canterbury.seng302.homehelper.controller.ProfileController;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class ProfileControllerUpdatePasswordIntegrationTest {
    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", validUserPassword, BigDecimal.valueOf(50));
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ProfileController profileController;
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void setup() {
        SecurityContextHolder.clearContext();
    }

    private UserProfile saveUser1() {
        validUser.grantAuthority("ROLE_USER");
        UserProfile user = userService.addUser(validUser);
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getEmail(),
                        validUserPassword));
        SecurityContextHolder.getContext().setAuthentication(key);
        return user;
    }

    @Test
    public void ViewUpdatePassword_NoUserLoggedIn_RedirectToLogin() throws Exception {
        mockMvc.perform(get("/redirect-update-password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/login"));
    }

    @Test
    public void ViewUpdatePassword_UserLoggedIn_RedirectToViewUpdatePassword() throws Exception {
        UserProfile savedUser = saveUser1();

        mockMvc.perform(get("/redirect-update-password"))
                .andExpect(status().is3xxRedirection()) //redirect to profile 1 since it's the first user
                .andExpect(view().name("redirect:/profile/edit-profile/update-password/" + savedUser.getUid()));
    }

    @Test
    public void TryToViewUser2UpdatePassword_UserLoggedInIsNotUser2_RedirectedToErrorPage() throws Exception {
        saveUser1();
        mockMvc.perform(get("/profile/edit-profile/update-password/999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
        userRepository.deleteAll();
    }

    @Test
    public void ViewUser1UpdatePassword_UserLoggedInIsUser1_User1UpdatePasswordShown() throws Exception {
        UserProfile savedUser = saveUser1();
        mockMvc.perform(get("/profile/edit-profile/update-password/" + savedUser.getUid()))
                .andExpect(status().isOk())
                .andExpect(view().name(("updatePassword.html")));
    }

    @Test
    public void SubmitUpdatePasswordForm_UserIsLoggedInAndNewPasswordValid_UserPasswordIsChanged() throws Exception {
        UserProfile savedUser = saveUser1();
        String newPassword = "TheNewPassword1!";
        mockMvc.perform(post("/profile/edit-profile/update-password/" + savedUser.getUid())
                        .param("retypeNewPassword", newPassword)
                        .param("newPassword", newPassword)
                        .param("oldPassword", validUserPassword)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile/redirect-edit-profile"));

        entityManager.clear();
        UserProfile user = userService.getUserById(savedUser.getUid()).get();
        Assertions.assertTrue(passwordEncoder.matches(newPassword, user.getPassword()));
    }

    @Test
    public void SubmitUpdatePasswordForm_NewPasswordContainsLastName_UserPasswordIsNotChanged() throws Exception {
        UserProfile savedUser = saveUser1();
        String newPassword = "TheNewGreyrat1!";
        mockMvc.perform(post("/profile/edit-profile/update-password/" + savedUser.getUid())
                        .param("retypeNewPassword", newPassword)
                        .param("newPassword", newPassword)
                        .param("oldPassword", validUserPassword)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePassword.html"));

        UserProfile user = userService.getUserById(savedUser.getUid()).get();
        Assertions.assertFalse(passwordEncoder.matches(newPassword, user.getPassword()));
    }

    @Test
    public void SubmitUpdatePasswordForm_NewPasswordContainsLastName_UpdatePasswordFormReturned() throws Exception {
        UserProfile savedUser = saveUser1();
        String newPassword = "TheNewLucy1!";
        String expectedErrorMessage = "Your password cannot contain any information from your name or email.";
        mockMvc.perform(post("/profile/edit-profile/update-password/" + savedUser.getUid())
                        .param("retypeNewPassword", newPassword)
                        .param("newPassword", newPassword)
                        .param("oldPassword", validUserPassword)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePassword.html"))
                .andExpect(model().attribute(PASSWORD_ERROR_ATTRIBUTE, PASSWORD_CONTAINS_PERSONAL_INFO));
    }

    @Test
    public void SubmitUpdatePasswordForm_NewPasswordContainsFirstName_UserPasswordIsNotChanged() throws Exception {
        UserProfile savedUser = saveUser1();
        String newPassword = "TheNewGreyrat1!";
        mockMvc.perform(post("/profile/edit-profile/update-password/" + savedUser.getUid())
                        .param("retypeNewPassword", newPassword)
                        .param("newPassword", newPassword)
                        .param("oldPassword", validUserPassword)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePassword.html"));

        UserProfile user = userService.getUserById(savedUser.getUid()).get();
        Assertions.assertFalse(passwordEncoder.matches(newPassword, user.getPassword()));
    }

    @Test
    public void SubmitUpdatePasswordForm_NewPasswordContainsFirstName_UpdatePasswordFormReturned() throws Exception {
        UserProfile savedUser = saveUser1();
        String newPassword = "TheNewLucy1!";
        String expectedErrorMessage = "Your password cannot contain any information from your name or email.";
        mockMvc.perform(post("/profile/edit-profile/update-password/" + savedUser.getUid())
                        .param("retypeNewPassword", newPassword)
                        .param("newPassword", newPassword)
                        .param("oldPassword", validUserPassword)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePassword.html"))
                .andExpect(model().attribute(PASSWORD_ERROR_ATTRIBUTE, PASSWORD_CONTAINS_PERSONAL_INFO));
    }

    @Test
    public void SubmitUpdatePasswordForm_NewPasswordContainsEmail_UserPasswordIsNotChanged() throws Exception {
        UserProfile savedUser = saveUser1();
        String newPassword = "Thelucygreyrat1!";
        mockMvc.perform(post("/profile/edit-profile/update-password/" + savedUser.getUid())
                        .param("retypeNewPassword", newPassword)
                        .param("newPassword", newPassword)
                        .param("oldPassword", validUserPassword)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePassword.html"));

        UserProfile user = userService.getUserById(savedUser.getUid()).get();
        Assertions.assertFalse(passwordEncoder.matches(newPassword, user.getPassword()));
    }

    @Test
    public void SubmitUpdatePasswordForm_NewPasswordContainsEmail_UpdatePasswordFormReturned() throws Exception {
        UserProfile savedUser = saveUser1();
        String newPassword = "Thelucygreyrat1!";
        mockMvc.perform(post("/profile/edit-profile/update-password/" + savedUser.getUid())
                        .param("retypeNewPassword", newPassword)
                        .param("newPassword", newPassword)
                        .param("oldPassword", validUserPassword)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePassword.html"))
                .andExpect(model().attribute(PASSWORD_ERROR_ATTRIBUTE, PASSWORD_CONTAINS_PERSONAL_INFO));
    }

    @Test
    public void SubmitUpdatePasswordForm_OldPasswordInvalid_UserPasswordIsNotChanged() throws Exception {
        UserProfile savedUser = saveUser1();
        String newPassword = "TheNewPassword1!";
        mockMvc.perform(post("/profile/edit-profile/update-password/" + savedUser.getUid())
                        .param("retypeNewPassword", newPassword)
                        .param("newPassword", newPassword)
                        .param("oldPassword", validUserPassword + "wrong")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePassword.html"));

        UserProfile user = userService.getUserById(savedUser.getUid()).get();
        Assertions.assertFalse(passwordEncoder.matches(newPassword, user.getPassword()));
    }

    @Test
    public void SubmitUpdatePasswordForm_OldPasswordInvalid_UpdatePasswordFormReturned() throws Exception {
        UserProfile savedUser = saveUser1();
        String newPassword = "TheNewPassword1!";
        String expectedErrorMessage = "Your old password is incorrect";
        mockMvc.perform(post("/profile/edit-profile/update-password/" + savedUser.getUid())
                        .param("retypeNewPassword", newPassword)
                        .param("newPassword", newPassword)
                        .param("oldPassword", validUserPassword + "wrong")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePassword.html"))
                .andExpect(model().attribute(OLD_PASSWORD_ERROR_ATTRIBUTE, OLD_PASSWORD_INCORRECT));
    }

    @Test
    public void SubmitUpdatePasswordForm_RetypePasswordDontMatch_UserPasswordIsNotChanged() throws Exception {
        UserProfile savedUser = saveUser1();
        String newPassword = "TheNewPassword1!";
        mockMvc.perform(post("/profile/edit-profile/update-password/" + savedUser.getUid())
                        .param("retypeNewPassword", newPassword + "1")
                        .param("newPassword", newPassword)
                        .param("oldPassword", validUserPassword)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePassword.html"));

        UserProfile user = userService.getUserById(savedUser.getUid()).get();
        Assertions.assertFalse(passwordEncoder.matches(newPassword, user.getPassword()));
    }

    @Test
    public void SubmitUpdatePasswordForm_RetypePasswordDontMatch_UpdatePasswordFormReturned() throws Exception {
        UserProfile savedUser = saveUser1();
        String newPassword = "TheNewPassword1!";
        mockMvc.perform(post("/profile/edit-profile/update-password/" + savedUser.getUid())
                        .param("retypeNewPassword", newPassword + "1")
                        .param("newPassword", newPassword)
                        .param("oldPassword", validUserPassword)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePassword.html"))
                .andExpect(model().attribute(REPASSWORD_ERROR_ATTRIBUTE, NEW_PASSWORD_MISMATCH));
    }
}
