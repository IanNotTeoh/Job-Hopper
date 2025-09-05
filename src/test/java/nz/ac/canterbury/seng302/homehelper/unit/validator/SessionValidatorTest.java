package nz.ac.canterbury.seng302.homehelper.unit.validator;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Import(SessionValidator.class)
class SessionValidatorTest {
    private final String validUserPassword1 = "Password123!";
    private final UserProfile validUser1 = new UserProfile("Jane", "Doe", "Jane_Doe@gmail.com", validUserPassword1, BigDecimal.valueOf(50));
    private final RenovationRecord renovationRecord = new RenovationRecord("Kitchen Reno", "Description", validUser1);
    private final Job mockJob = new Job("Kitchen demo", "description", LocalDate.now().plusDays(1), renovationRecord);

    @MockBean
    private final UserService userService = Mockito.mock(UserService.class);

    @MockBean
    private final JobService jobService = Mockito.mock(JobService.class);

    @MockBean
    private final RenovationService renovationService = Mockito.mock(RenovationService.class);

    private void saveUser1() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(validUser1.getEmail(), null, null));
    }

    @Test
    void TestSessionChecker_UserNotLoggedIn_FalseReturned() {
        saveUser1();
        Mockito.when(userService.getUserByEmail(validUser1.getEmail())).thenReturn(Optional.of(validUser1));
        SessionValidator sessionValidator = new SessionValidator(userService, Mockito.mock(RenovationService.class), jobService);
        Assertions.assertFalse(sessionValidator.isUserLoggedIn(3213L));
    }

    @Test
    void TestSessionChecker_UserLoggedIn_TrueReturned() {
        saveUser1();
        Mockito.when(userService.getUserByEmail(validUser1.getEmail())).thenReturn(Optional.of(validUser1));
        SessionValidator sessionValidator = new SessionValidator(userService, Mockito.mock(RenovationService.class), jobService);
        Assertions.assertFalse(sessionValidator.isUserLoggedIn(1L));
    }

    @Test
    void TestUserOwnsJob_UserLoggedInAndOwner_TrueReturned() {
        saveUser1();
        validUser1.getRenovationRecords().add(renovationRecord);

        Mockito.when(userService.getUserByEmail(validUser1.getEmail())).thenReturn(Optional.of(validUser1));
        Mockito.when(jobService.getOneJob(1L)).thenReturn(Optional.of(mockJob));

        SessionValidator sessionValidator = new SessionValidator(userService, renovationService, jobService);
        Assertions.assertTrue(sessionValidator.doesUserOwnThisJob(validUser1.getUid(), 1L));
    }
}
