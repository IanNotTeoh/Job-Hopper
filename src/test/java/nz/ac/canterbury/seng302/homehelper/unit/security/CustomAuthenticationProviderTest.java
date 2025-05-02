package nz.ac.canterbury.seng302.homehelper.unit.security;

import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.service.CustomAuthenticationProvider;
import nz.ac.canterbury.seng302.homehelper.service.TempUserService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class CustomAuthenticationProviderTest {

    @Autowired
    private CustomAuthenticationProvider authProvider;

    @MockBean
    private UserService userService;

    @MockBean
    private TempUserService tempUserService;

    @MockBean
    private UserValidator userValidator;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @MockBean
    private TaskRepository taskRepository;

    @MockBean
    private JavaMailSender javaMailSender;

    @Test
    void Authenticate_ValidCredentials_ReturnsAuthentication() {
        String email = "user@example.com";
        String password = "password123";
        UserProfile mockUser = new UserProfile("First", "Last", email, password);
        mockUser.grantAuthority("ROLE_USER");
        Mockito.when(userValidator.isValidEmail(email)).thenReturn(true);
        Mockito.when(userService.getUserByEmail(email)).thenReturn(Optional.of(mockUser));
        Mockito.when(passwordEncoder.matches(password, password)).thenReturn(true);
        Authentication auth = authProvider.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );
        Mockito.when(tempUserService.createUniqueSignupCode()).thenReturn(123456);

        assertNotNull(auth);
        assertEquals(email, auth.getName());
    }

    @Test
    void Authenticate_InvalidEmailFormat_ThrowsException() {
        String email = "invalid-email";
        String password = "password123";

        Mockito.when(userValidator.isValidEmail(email)).thenReturn(false);
        Mockito.when(passwordEncoder.matches(password, password)).thenReturn(true);

        assertThrows(BadCredentialsException.class, () ->
                authProvider.authenticate(new UsernamePasswordAuthenticationToken(email, password))
        );
    }

    @Test
    void Authenticate_UserNotFound_ThrowsException() {
        String email = "nonexistent@example.com";
        String password = "password123";

        Mockito.when(userValidator.isValidEmail(email)).thenReturn(true);
        Mockito.when(userService.getUserByEmail(email)).thenReturn(Optional.empty());
        Mockito.when(passwordEncoder.matches(password, password)).thenReturn(true);

        assertThrows(BadCredentialsException.class, () ->
                authProvider.authenticate(new UsernamePasswordAuthenticationToken(email, password))
        );
    }

    @Test
    void Authenticate_WrongPassword_ThrowsException() {
        String email = "user@example.com";
        String password = "wrongPassword";
        UserProfile mockUser = new UserProfile("First", "Last", email, passwordEncoder.encode("correctPassword"));

        Mockito.when(userValidator.isValidEmail(email)).thenReturn(true);
        Mockito.when(userService.getUserByEmail(email)).thenReturn(Optional.of(mockUser));
        Mockito.when(passwordEncoder.matches(password, password)).thenReturn(true);

        assertThrows(BadCredentialsException.class, () ->
                authProvider.authenticate(new UsernamePasswordAuthenticationToken(email, password))
        );
    }

    @Test
    void Authenticate_UserWithUniqueCode_ThrowsException() {
        String email = "user@example.com";
        String password = "password123";

        TempUser mockTempUser = new TempUser("First", "Last", email, passwordEncoder.encode(password));
        mockTempUser.setUniqueCode(tempUserService.createUniqueSignupCode());

        Mockito.when(userValidator.isValidEmail(email)).thenReturn(true);
        Mockito.when(tempUserService.getTempUserByEmail(email)).thenReturn(mockTempUser);
        Mockito.when(passwordEncoder.matches(password, mockTempUser.getPassword())).thenReturn(true);

        BadCredentialsException thrown = assertThrows(BadCredentialsException.class, () ->
                authProvider.authenticate(new UsernamePasswordAuthenticationToken(email, password))
        );

        assertEquals("User not registered, please try again", thrown.getMessage());
    }
}

