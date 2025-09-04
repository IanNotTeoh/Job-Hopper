package nz.ac.canterbury.seng302.homehelper.unit.validator;

import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.TempUserRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.stream.Stream;

@Import(UserValidator.class)
class UserValidatorTest {
    static String longInvalidFirstName = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
    static String longInvalidLastName = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
    static String weirdCharName = "ëëëëëëëëëëëëëëëëëëëëëëëëëëë";
    static String longInvalidEmail = "blah@greaterthanthreehundredandtwentycharactersblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblahblah.com";
    static String longInvalidPassword = ">120CharactersHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHBHB";
    static UserProfile user1 = new UserProfile("John", "Winter", "sammY@gmail.com", "Password123!", BigDecimal.valueOf(50));
    static UserProfile user2 = new UserProfile("John", "", "sammY@uclive.ac.nz", "Password123!", BigDecimal.valueOf(50));
    TempUserRepository tempUserRepository = Mockito.mock(TempUserRepository.class);
    UserRepository userRepository = Mockito.mock(UserRepository.class);
    PasswordEncoder passwordEncoder = Mockito.mock(PasswordEncoder.class);
    UserValidator userValidator = new UserValidator(userRepository, tempUserRepository, passwordEncoder);

    static Stream<Arguments> invalidPasswordInputs() {
        return Stream.of(
                Arguments.of("John", "Walker", "johnwalker@gmail.com", "lesS8!"),
                Arguments.of("John", "Walker", "johnwalker@gmail.com", "nocaps123!"),
                Arguments.of("John", "Walker", "johnwalker@gmail.com", "达斯eonedsSs123"),
                Arguments.of("John", "Walker", "johnwalker@gmail.com", "ALLCAPS123!"),
                Arguments.of("John", "Walker", "johnwalker@gmail.com", "nospecialChar1"),
                Arguments.of("John", "Walker", "johnwalker@gmail.com", "   ---"),
                Arguments.of("John", "Walker", "johnwalker@gmail.com", "nonumberS!"),
                Arguments.of("John", "Walker", "johnwalker@gmail.com", ""),
                Arguments.of("John", "Walker", "johnwalker@gmail.com", longInvalidPassword)
        );
    }

    static Stream<Arguments> invalidLastNameInputs() {
        return Stream.of(
                Arguments.of("John", "123", "johnwalker@gmail.com", "Password123!"),
                Arguments.of("John", "W@lker", "johnwalker@gmail.com", "Password123!"),
                Arguments.of("John", longInvalidLastName, "johnwalker@gmail.com", "Password123!")
        );
    }

    static Stream<Arguments> invalidFirstNameInputs() {
        return Stream.of(
                Arguments.of("J@hn", "", "johnwalker@gmail.com", "Password123!"),
                Arguments.of("", "Walker", "johnwalker@gmail.com", "Password123!"),
                Arguments.of("John123", "Walker", "johnwalker@gmail.com", "Password123!"),
                Arguments.of(longInvalidFirstName, "John", "johnwalker@gmail.com", "Password123!")
        );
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
                Arguments.of("John", "Walker", longInvalidEmail, "Password123!")
        );
    }

    static Stream<Arguments> invalidNewPasswordInputs() {
        return Stream.of(
                Arguments.of("NotJOHN23123!", user1),
                Arguments.of("Notjohn231!", user1),
                Arguments.of("NotWINTER231!", user1),
                Arguments.of("NOTwinter231!", user1),
                Arguments.of("SAMMYmyFavpassword12!", user1),
                Arguments.of("sammyFAV123!", user2)
        );
    }

    static Stream<Arguments> validNameInputs() {
        return Stream.of(
                Arguments.of("Jo-hn", "", "johnwalker@gmail.com", "Password123!"),
                Arguments.of("Zoëy", "Walker", "johnwalker@gmail.com", "Password123!"),
                Arguments.of(weirdCharName, "Walker", "johnwalker@gmail.com", "Password123!"),
                Arguments.of("John", "Zoëy", "johnwalker@gmail.com", "Password123!"),
                Arguments.of("名字", "Zoëy", "johnwalker@gmail.com", "Password123!"),
                Arguments.of("名字", "名字ZSSS", "johnwalker@gmail.com", "Password123!")
        );
    }

    static Stream<Arguments> validEmailInputs() {
        return Stream.of(
                Arguments.of("John", "Zoëy", "johnwalker@gmail.com", "Password123!"),
                Arguments.of("John", "Zoëy", "john@uclive.ac.nz", "Password123!"),
                Arguments.of("John", "Zoëy", "n@u.com", "Password123!"),
                Arguments.of("John", "Zoëy", "test-123@u.com", "Password123!"),
                Arguments.of("John", "Zoëy", "test+123@u.com", "Password123!"),
                Arguments.of("John", "Zoëy", "78u!!eddd@u.com", "Password123!"),
                Arguments.of("John", "Zoëy", "test123xd@u.com", "Password123!")
        );
    }

    static Stream<Arguments> validNewPasswordInputs() {
        return Stream.of(
                Arguments.of("J1O1H1N!", user1),
                Arguments.of("OHNJ123i!", user1),
                Arguments.of("w1i1n1t1e1r!R", user1),
                Arguments.of("Winte01!", user1),
                Arguments.of("gmailSam!2", user1),
                Arguments.of("ucliveacNZSAM!2", user2)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidPasswordInputs")
    void CheckPasswordValidity_InvalidInputs_ErrorThrown(String firstName, String lastName, String email, String password) {
        HashMap<String, String> errors = userValidator.validateUser(new TempUser(firstName, lastName, email, password), password);
        Assertions.assertFalse(errors.isEmpty());
    }

    @ParameterizedTest
    @MethodSource("invalidLastNameInputs")
    void CheckLastNameValidity_InvalidInputs_ErrorThrown(String firstName, String lastName, String email, String password) {
        HashMap<String, String> errors = userValidator.validateUser(new TempUser(firstName, lastName, email, password), password);
        Assertions.assertFalse(errors.isEmpty());
    }

    @ParameterizedTest
    @MethodSource("invalidFirstNameInputs")
    void CheckFirstNameValidity_InvalidInputs_ErrorThrown(String firstName, String lastName, String email, String password) {
        HashMap<String, String> errors = userValidator.validateUser(new TempUser(firstName, lastName, email, password), password);
        Assertions.assertFalse(errors.isEmpty());
    }

    @ParameterizedTest
    @MethodSource("invalidEmailInputs")
    void CheckEmailValidity_InvalidInputs_ErrorThrown(String firstName, String lastName, String email, String password) {
        HashMap<String, String> errors = userValidator.validateUser(new TempUser(firstName, lastName, email, password), password);
        Assertions.assertFalse(errors.isEmpty());
    }

    @ParameterizedTest
    @MethodSource("invalidNewPasswordInputs")
    void CheckNewPasswordValidity_NewPasswordContainsTextFromOtherFields_ErrorAdded(String newPassword, UserProfile user) {
        HashMap<String, String> errors = new HashMap<>();
        userValidator.validatePasswordUnique(newPassword, user, errors);
        Assertions.assertFalse(errors.isEmpty());
    }

    @ParameterizedTest
    @MethodSource("validNameInputs")
    void CheckNameValidity_ValidInputs_NoErrorThrown(String firstName, String lastName, String email, String password) {
        HashMap<String, String> errors = userValidator.validateUser(new TempUser(firstName, lastName, email, password), password);
        Assertions.assertTrue(errors.isEmpty());
    }

    @ParameterizedTest
    @MethodSource("validEmailInputs")
    void CheckEmailValidity_ValidInputs_NoErrorThrown(String firstName, String lastName, String email, String password) {
        HashMap<String, String> errors = userValidator.validateUser(new TempUser(firstName, lastName, email, password), password);
        Assertions.assertTrue(errors.isEmpty());
    }

    @ParameterizedTest
    @MethodSource("validNewPasswordInputs")
    void CheckNewPasswordValidity_NewPasswordContainsNoTextFromOtherFields_NoErrorAdded(String newPassword, UserProfile user) {
        HashMap<String, String> errors = new HashMap<>();
        userValidator.validatePasswordUnique(newPassword, user, errors);
        Assertions.assertTrue(errors.isEmpty());
    }
}
