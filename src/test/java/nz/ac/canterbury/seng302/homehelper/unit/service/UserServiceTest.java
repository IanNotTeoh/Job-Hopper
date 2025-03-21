package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.CustomAuthenticationProvider;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.never;

//@Import(UserService.class)
@SpringBootTest
public class UserServiceTest {
    UserProfile validUser = new UserProfile("John", "Walker", "johnwalker@gmail.com", "johnpic", "ThisIsATest123!");
    static String longInvalidName = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
    static String longWeirdCharName = "ëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëë";

    @Test
    public void AddUser_ValidUser_UserAddedToRepo() {
        UserRepository userProfileRepositorySpy = Mockito.mock(UserRepository.class);
        Mockito.doAnswer(invocationOnMock -> invocationOnMock.getArgument(0)).when(userProfileRepositorySpy).save(Mockito.any(UserProfile.class));
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        UserService userService = new UserService(userProfileRepositorySpy, passwordEncoder);
        userService.addUser(validUser, validUser.getPassword());

        ArgumentCaptor<UserProfile> userProfileCaptor = ArgumentCaptor.forClass(UserProfile.class);
        Mockito.verify(userProfileRepositorySpy).save(userProfileCaptor.capture());

        UserProfile capturedUserProfile = userProfileCaptor.getValue();
        Assertions.assertNotNull(capturedUserProfile);
        Assertions.assertEquals("John", capturedUserProfile.getFirstName());
        Assertions.assertEquals("Walker", capturedUserProfile.getLastName());
        Assertions.assertEquals("johnwalker@gmail.com", capturedUserProfile.getEmail());
        Assertions.assertTrue(passwordEncoder.matches("ThisIsATest123!", capturedUserProfile.getPassword()));
        Assertions.assertEquals("johnpic", capturedUserProfile.getProfilePic());

        Assertions.assertNotNull(capturedUserProfile.getCreatedTimestamp());
        Assertions.assertEquals(LocalDateTime.now().toLocalDate(), capturedUserProfile.getCreatedTimestamp());
    }

    static Stream<Arguments> invalidPasswordInputs() {
        return Stream.of(
                Arguments.of("John", "Walker", "johnwalker@gmail.com", "lesS8!"),
                Arguments.of("John", "Walker", "johnwalker@gmail.com", "nocaps123!"),
                Arguments.of("John", "Walker", "johnwalker@gmail.com", "达斯eonedsSs123"),
                Arguments.of("John", "Walker", "johnwalker@gmail.com", "ALLCAPS123!"),
                Arguments.of("John", "Walker", "johnwalker@gmail.com", "nospecialChar1"),
                Arguments.of("John", "Walker", "johnwalker@gmail.com", "   ---"),
                Arguments.of("John", "Walker", "johnwalker@gmail.com", "nonumberS!"),
                Arguments.of("John", "Walker", "johnwalker@gmail.com", "")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidPasswordInputs")
    public void CheckPasswordValidity_InvalidInputs_ErrorThrown(String firstName, String lastName, String email, String password) {
        UserRepository userRepositorySpy = Mockito.mock(UserRepository.class);
        PasswordEncoder passwordEncoderMock = Mockito.mock(PasswordEncoder.class);
        UserService userService = new UserService(userRepositorySpy, passwordEncoderMock);

        Assertions.assertThrows(IllegalArgumentException.class, () ->
                userService.addUser(new UserProfile(firstName, lastName, email, password), password)
        );

        Mockito.verify(userRepositorySpy, never()).findAll();
    }

    static Stream<Arguments> invalidLastNameInputs() {
        return Stream.of(
                Arguments.of("John", "123", "johnwalker@gmail.com", "Password123!"),
                Arguments.of("John", "W@lker", "johnwalker@gmail.com", "Password123!"),
                Arguments.of("John", longInvalidName, "johnwalker@gmail.com", "Password123!")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidLastNameInputs")
    public void CheckLastNameValidity_InvalidInputs_ErrorThrown(String firstName, String lastName, String email, String password) {
        UserRepository userRepositorySpy = Mockito.mock(UserRepository.class);
        PasswordEncoder passwordEncoderMock = Mockito.mock(PasswordEncoder.class);
        UserService userService = new UserService(userRepositorySpy, passwordEncoderMock);

        Assertions.assertThrows(IllegalArgumentException.class, () ->
                userService.addUser(new UserProfile(firstName, lastName, email, password), password)
        );

        Mockito.verify(userRepositorySpy, never()).findAll();
    }

    static Stream<Arguments> invalidFirstNameInputs() {
        return Stream.of(
                Arguments.of("J@hn", "", "johnwalker@gmail.com", "Password123!"),
                Arguments.of("", "Walker", "johnwalker@gmail.com", "Password123!"),
                Arguments.of("John123", "Walker", "johnwalker@gmail.com", "Password123!"),
                Arguments.of(longInvalidName, "John", "johnwalker@gmail.com", "Password123!")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidFirstNameInputs")
    public void CheckFirstNameValidity_InvalidInputs_ErrorThrown(String firstName, String lastName, String email, String password) {
        UserRepository userRepositorySpy = Mockito.mock(UserRepository.class);
        PasswordEncoder passwordEncoderMock = Mockito.mock(PasswordEncoder.class);
        UserService userService = new UserService(userRepositorySpy, passwordEncoderMock);

        Assertions.assertThrows(IllegalArgumentException.class, () ->
                userService.addUser(new UserProfile(firstName, lastName, email, password), password)
        );

        Mockito.verify(userRepositorySpy, never()).findAll();
    }

    static Stream<Arguments> invalidEmailInputs() {
        return Stream.of(
                Arguments.of("John", "Walker", "@example.com", "Password123!"),
                Arguments.of("John", "Walker", "johnwalker@", "Password123!"),
                Arguments.of("John", "Walker", "johnwalker@gmail", "Password123!"),
                Arguments.of("John", "Walker", "johnwalker@gm@!il.com", "Password123!"),
                Arguments.of("John", "Walker", "johnwalker @gmail.com", "Password123!"),
                Arguments.of("John", "Walker", "johnwalker@@gmail.com", "Password123!"),
                Arguments.of("John", "Walker", "johnwalker@uclive.ac.nz.", "Password123!"),
                Arguments.of("John", "Walker", "johnwalker@gmail.com ", "Password123!"),
                Arguments.of("John", "Walker", "!johnwalker@gmail.com", "Password123!")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidEmailInputs")
    public void CheckEmailValidity_InvalidInputs_ErrorThrown(String firstName, String lastName, String email, String password) {
        UserRepository userRepositorySpy = Mockito.mock(UserRepository.class);
        PasswordEncoder passwordEncoderMock = Mockito.mock(PasswordEncoder.class);
        UserService userService = new UserService(userRepositorySpy, passwordEncoderMock);

        Assertions.assertThrows(IllegalArgumentException.class, () ->
                userService.addUser(new UserProfile(firstName, lastName, email, password), password)
        );

        Mockito.verify(userRepositorySpy, never()).findAll();
    }

    static Stream<Arguments> validNameInputs() {
        return Stream.of(
                Arguments.of("Jo-hn", "", "johnwalker@gmail.com", "Password123!"),
                Arguments.of("Zoëy", "Walker", "johnwalker@gmail.com", "Password123!"),
                Arguments.of(longWeirdCharName, "Walker", "johnwalker@gmail.com", "Password123!"),
                Arguments.of("John", "Zoëy", "johnwalker@gmail.com", "Password123!"),
                Arguments.of("名字", "Zoëy", "johnwalker@gmail.com", "Password123!"),
                Arguments.of("名字", "名字ZSSS", "johnwalker@gmail.com", "Password123!")
        );
    }

    @ParameterizedTest
    @MethodSource("validNameInputs")
    public void CheckNameValidity_ValidInputs_NoErrorThrown(String firstName, String lastName, String email, String password) {
        UserRepository userRepositorySpy = Mockito.mock(UserRepository.class);
        PasswordEncoder passwordEncoderMock = Mockito.mock(PasswordEncoder.class);
        UserService userService = new UserService(userRepositorySpy, passwordEncoderMock);

        Assertions.assertDoesNotThrow(() ->
                userService.addUser(new UserProfile(firstName, lastName, email, password), password)
        );

        Mockito.verify(userRepositorySpy, never()).findAll();
    }

    static Stream<Arguments> validEmailInputs() {
        return Stream.of(
                Arguments.of("John", "Zoëy", "johnwalker@gmail.com", "Password123!"),
                Arguments.of("John", "Zoëy", "john@uclive.ac.nz", "Password123!"),
                Arguments.of("John", "Zoëy", "n@u.com", "Password123!")
        );
    }

    @ParameterizedTest
    @MethodSource("validEmailInputs")
    public void CheckEmailValidity_ValidInputs_NoErrorThrown(String firstName, String lastName, String email, String password) {
        UserRepository userRepositorySpy = Mockito.mock(UserRepository.class);
        PasswordEncoder passwordEncoderMock = Mockito.mock(PasswordEncoder.class);
        UserService userService = new UserService(userRepositorySpy, passwordEncoderMock);

        Assertions.assertDoesNotThrow(() ->
                userService.addUser(new UserProfile(firstName, lastName, email, password), password)
        );

        Mockito.verify(userRepositorySpy, never()).findAll();
    }


    @Autowired
    private UserService userService;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @MockBean
    private CustomAuthenticationProvider authProvider;

    @MockBean
    private JavaMailSender javaMailSender;


    @Test
    public void CheckTokenNotNull_ValidInputs_NoError() {
        UserRepository userRepositorySpy = Mockito.mock(UserRepository.class);
        PasswordEncoder passwordEncoderMock = Mockito.mock(PasswordEncoder.class);
        UserService userService = new UserService(userRepositorySpy, passwordEncoderMock);
        String email = "user@example.com";
        String password = "Password1234@";
        UserProfile mockUser = new UserProfile("First", "Last", email, password);
        mockUser.grantAuthority("ROLE_USER");
        Mockito.when(passwordEncoder.matches(password, password)).thenReturn(true);

        Mockito.when(authProvider.authenticate(new UsernamePasswordAuthenticationToken(email, password)))
                .thenReturn(new UsernamePasswordAuthenticationToken(email, password, mockUser.getAuthorities()));

        userService.addUser(mockUser, password);

        assertNotNull(mockUser.getUniqueCode());
    }
}
