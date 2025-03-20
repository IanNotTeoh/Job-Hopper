package nz.ac.canterbury.seng302.homehelper.unit.security;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.CustomAuthenticationProvider;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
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
import static org.mockito.ArgumentMatchers.any;

@SpringBootTest
public class CustomAuthenticationProviderTest {

    @Autowired
    private CustomAuthenticationProvider authProvider;

    @MockBean
    private UserService userService;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @MockBean
    private JavaMailSender javaMailSender;

    @Test
    void Authenticate_ValidCredentials_ReturnsAuthentication() {
        String email = "user@example.com";
        String password = "password123";
        UserProfile mockUser = new UserProfile("First", "Last", email, password);
        userService.addUser(mockUser, password);
        mockUser.grantAuthority("ROLE_USER");
        Mockito.when(userService.isValidEmail(email)).thenReturn(true);
        Mockito.when(userService.getUserByEmail(email)).thenReturn(Optional.of(mockUser));
        Mockito.when(passwordEncoder.matches(password, password)).thenReturn(true);
        Authentication auth = authProvider.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );

        assertNotNull(auth);
        assertEquals(email, auth.getName());
    }

    @Test
    void Authenticate_InvalidEmailFormat_ThrowsException() {
        String email = "invalid-email";
        String password = "password123";

        Mockito.when(userService.isValidEmail(email)).thenReturn(false);
        Mockito.when(passwordEncoder.matches(password, password)).thenReturn(true);

        assertThrows(BadCredentialsException.class, () ->
                authProvider.authenticate(new UsernamePasswordAuthenticationToken(email, password))
        );
    }

    @Test
    void Authenticate_UserNotFound_ThrowsException() {
        String email = "nonexistent@example.com";
        String password = "password123";

        Mockito.when(userService.isValidEmail(email)).thenReturn(true);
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

        Mockito.when(userService.isValidEmail(email)).thenReturn(true);
        Mockito.when(userService.getUserByEmail(email)).thenReturn(Optional.of(mockUser));
        Mockito.when(passwordEncoder.matches(password, password)).thenReturn(true);

        assertThrows(BadCredentialsException.class, () ->
                authProvider.authenticate(new UsernamePasswordAuthenticationToken(email, password))
        );
    }
}

