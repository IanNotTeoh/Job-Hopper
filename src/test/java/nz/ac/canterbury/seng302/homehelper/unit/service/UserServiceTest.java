package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.stream.Stream;

import static org.mockito.Mockito.never;

@Import(UserService.class)
public class UserServiceTest {
    UserProfile validUser = new UserProfile("John", "Walker", "johnwalker@gmail.com", "johnpic", "ThisIsATest123!");
    static String longInvalidName = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
    static String longWeirdCharName = "ëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëëë";
    @Test
    public void addUserTest() {
        UserRepository userProfileRepositorySpy = Mockito.mock(UserRepository.class);
        Mockito.doAnswer(invocationOnMock -> invocationOnMock.getArgument(0)).when(userProfileRepositorySpy).save(Mockito.any(UserProfile.class));
        PasswordEncoder passwordEncoderMock = Mockito.mock(PasswordEncoder.class);

        UserService userService = new UserService(userProfileRepositorySpy, passwordEncoderMock);
        userService.addUser(validUser);

        ArgumentCaptor<UserProfile> userProfileCaptor = ArgumentCaptor.forClass(UserProfile.class);
        Mockito.verify(userProfileRepositorySpy).save(userProfileCaptor.capture());

        UserProfile capturedUserProfile = userProfileCaptor.getValue();
        Assertions.assertNotNull(capturedUserProfile);
        Assertions.assertEquals("John", capturedUserProfile.getFirstName());
        Assertions.assertEquals("Walker", capturedUserProfile.getLastName());
        Assertions.assertEquals("johnwalker@gmail.com", capturedUserProfile.getEmail());
        Assertions.assertEquals("ThisIsATest123!", capturedUserProfile.getPassword());
        Assertions.assertEquals("johnpic", capturedUserProfile.getProfilePic());

        Assertions.assertNotNull(capturedUserProfile.getCreatedTimestamp());
        Assertions.assertTrue(capturedUserProfile.getCreatedTimestamp().isAfter(LocalDateTime.now().minusSeconds(1)));
        Assertions.assertTrue(capturedUserProfile.getCreatedTimestamp().isBefore(LocalDateTime.now().plusSeconds(1)));
    }

    static Stream<Arguments> invalidPasswordInputs() {
        return Stream.of(
                Arguments.of("John","Walker","johnwalker@gmail.com","lesS8!"),
                Arguments.of("John","Walker","johnwalker@gmail.com","nocaps123!"),
                Arguments.of("John","Walker","johnwalker@gmail.com","达斯eonedsSs123"),
                Arguments.of("John","Walker","johnwalker@gmail.com","ALLCAPS123!"),
                Arguments.of("John","Walker","johnwalker@gmail.com","nospecialChar1"),
                Arguments.of("John","Walker","johnwalker@gmail.com","   ---"),
                Arguments.of("John","Walker","johnwalker@gmail.com","nonumberS!"),
                Arguments.of("John","Walker","johnwalker@gmail.com","")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidPasswordInputs")
    public void checkPasswordValidity_invalidInputs(String firstName, String lastName, String email, String password) {
        UserRepository userRepositorySpy = Mockito.mock(UserRepository.class);
        PasswordEncoder passwordEncoderMock = Mockito.mock(PasswordEncoder.class);
        UserService userService = new UserService(userRepositorySpy, passwordEncoderMock);

        Assertions.assertThrows(IllegalArgumentException.class, () ->
                userService.addUser(new UserProfile(firstName,lastName,email,password))
        );

        Mockito.verify(userRepositorySpy, never()).findAll();
    }

    static Stream<Arguments> invalidLastNameInputs() {
        return Stream.of(
                Arguments.of("John","达斯","johnwalker@gmail.com","Password123!"),
                Arguments.of("John","123","johnwalker@gmail.com","Password123!"),
                Arguments.of("John","W@lker","johnwalker@gmail.com","Password123!"),
                Arguments.of("John",longInvalidName,"johnwalker@gmail.com","Password123!"),
                Arguments.of("John",null,"johnwalker@gmail.com","Password123!")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidLastNameInputs")
    public void checkLastNameValidity_invalidInputs(String firstName, String lastName, String email, String password) {
        UserRepository userRepositorySpy = Mockito.mock(UserRepository.class);
        PasswordEncoder passwordEncoderMock = Mockito.mock(PasswordEncoder.class);
        UserService userService = new UserService(userRepositorySpy, passwordEncoderMock);

        Assertions.assertThrows(IllegalArgumentException.class, () ->
                userService.addUser(new UserProfile(firstName,lastName,email,password))
        );

        Mockito.verify(userRepositorySpy, never()).findAll();
    }

    static Stream<Arguments> invalidFirstNameInputs() {
        return Stream.of(
                Arguments.of("J@hn","","johnwalker@gmail.com","Password123!"),
                Arguments.of("","Walker","johnwalker@gmail.com","Password123!"),
                Arguments.of("John123","Walker","johnwalker@gmail.com","Password123!"),
                Arguments.of(longInvalidName,"John","johnwalker@gmail.com","Password123!"),
                Arguments.of("达斯","Walker","johnwalker@gmail.com","Password123!"),
                Arguments.of(null,"Walker","johnwalker@gmail.com","Password123!")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidFirstNameInputs")
    public void checkFirstNameValidity_invalidInputs(String firstName, String lastName, String email, String password) {
        UserRepository userRepositorySpy = Mockito.mock(UserRepository.class);
        PasswordEncoder passwordEncoderMock = Mockito.mock(PasswordEncoder.class);
        UserService userService = new UserService(userRepositorySpy, passwordEncoderMock);

        Assertions.assertThrows(IllegalArgumentException.class, () ->
                userService.addUser(new UserProfile(firstName,lastName,email,password))
        );

        Mockito.verify(userRepositorySpy, never()).findAll();
    }

    static Stream<Arguments> invalidEmailInputs() {
        return Stream.of(
                Arguments.of("John","Walker","@example.com","Password123!"),
                Arguments.of("John","Walker","johnwalker@","Password123!"),
                Arguments.of("John","Walker","johnwalker@gmail","Password123!"),
                Arguments.of("John","Walker","johnwalker@gm@!il.com","Password123!"),
                Arguments.of("John","Walker","johnwalker @gmail.com","Password123!"),
                Arguments.of("John","Walker","johnwalker@@gmail.com","Password123!"),
                Arguments.of("John","Walker","johnwalker@uclive.ac.nz.","Password123!"),
                Arguments.of("John","Walker","johnwalker@gmail.com ","Password123!"),
                Arguments.of("John","Walker","!johnwalker@gmail.com","Password123!")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidEmailInputs")
    public void checkEmailValidity_invalidInputs(String firstName, String lastName, String email, String password) {
        UserRepository userRepositorySpy = Mockito.mock(UserRepository.class);
        PasswordEncoder passwordEncoderMock = Mockito.mock(PasswordEncoder.class);
        UserService userService = new UserService(userRepositorySpy, passwordEncoderMock);

        Assertions.assertThrows(IllegalArgumentException.class, () ->
                userService.addUser(new UserProfile(firstName,lastName,email,password))
        );

        Mockito.verify(userRepositorySpy, never()).findAll();
    }

    static Stream<Arguments> validNameInputs() {
        return Stream.of(
                Arguments.of("John","","johnwalker@gmail.com","Password123!"),
                Arguments.of("Zoëy","Walker","johnwalker@gmail.com","Password123!"),
                Arguments.of(longWeirdCharName,"Walker","johnwalker@gmail.com","Password123!"),
                Arguments.of("John","Zoëy","johnwalker@gmail.com","Password123!")
        );
    }

    @ParameterizedTest
    @MethodSource("validNameInputs")
    public void checkNameValidity_validInputs(String firstName, String lastName, String email, String password) {
        UserRepository userRepositorySpy = Mockito.mock(UserRepository.class);
        PasswordEncoder passwordEncoderMock = Mockito.mock(PasswordEncoder.class);
        UserService userService = new UserService(userRepositorySpy, passwordEncoderMock);

        Assertions.assertDoesNotThrow(() ->
                userService.addUser(new UserProfile(firstName,lastName,email,password))
        );

        Mockito.verify(userRepositorySpy, never()).findAll();
    }

    static Stream<Arguments> validEmailInputs() {
        return Stream.of(
                Arguments.of("John","Zoëy","johnwalker@gmail.com","Password123!"),
                Arguments.of("John","Zoëy","john@uclive.ac.nz","Password123!"),
                Arguments.of("John","Zoëy","n@u.com","Password123!")
        );
    }

    @ParameterizedTest
    @MethodSource("validEmailInputs")
    public void checkEmailValidity_validInputs(String firstName, String lastName, String email, String password) {
        UserRepository userRepositorySpy = Mockito.mock(UserRepository.class);
        PasswordEncoder passwordEncoderMock = Mockito.mock(PasswordEncoder.class);
        UserService userService = new UserService(userRepositorySpy, passwordEncoderMock);

        Assertions.assertDoesNotThrow(() ->
                userService.addUser(new UserProfile(firstName,lastName,email,password))
        );

        Mockito.verify(userRepositorySpy, never()).findAll();
    }
}
