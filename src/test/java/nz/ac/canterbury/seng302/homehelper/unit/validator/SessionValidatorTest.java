package nz.ac.canterbury.seng302.homehelper.unit.validator;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

@Import(SessionValidator.class)
public class SessionValidatorTest {
    private final String validUserPassword_1 = "Password123!";
    private final UserProfile validUser_1 = new UserProfile("Jane", "Doe", "Jane_Doe@gmail.com", validUserPassword_1);

    @MockBean
    private UserService userService = Mockito.mock(UserService.class);

    private void saveUser1() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(validUser_1.getEmail(), null, null));
    }

    @Test
    public void TestSessionChecker_UserNotLoggedIn_FalseReturned() {
        saveUser1();
        Mockito.when(userService.getUserByEmail(validUser_1.getEmail())).thenReturn(Optional.of(validUser_1));
        SessionValidator sessionValidator = new SessionValidator(userService, Mockito.mock(RenovationService.class));
        Assertions.assertFalse(sessionValidator.isUserLoggedIn(3213L));
    }

    @Test
    public void TestSessionChecker_UserLoggedIn_TrueReturned() {
        saveUser1();
        Mockito.when(userService.getUserByEmail(validUser_1.getEmail())).thenReturn(Optional.of(validUser_1));
        SessionValidator sessionValidator = new SessionValidator(userService, Mockito.mock(RenovationService.class));
        Assertions.assertFalse(sessionValidator.isUserLoggedIn(1L));
    }

}
