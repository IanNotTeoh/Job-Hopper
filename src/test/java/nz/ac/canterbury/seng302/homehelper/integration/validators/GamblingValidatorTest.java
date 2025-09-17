package nz.ac.canterbury.seng302.homehelper.integration.validators;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.GamblingValidator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;

import java.math.BigDecimal;
import java.util.Random;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class GamblingValidatorTest {
    private static final String VALID_USER_PASSWORD = "Password123!";
    private static final BigDecimal USER_POINTS = BigDecimal.valueOf(50L);

    @Autowired
    UserService userService;
    @Autowired
    GamblingValidator gamblingValidator;
    @MockBean
    JavaMailSender mailSender;
    Random random = new Random();
    UserProfile currentUserProfile;

    private UserProfile createUserProfile() {
        String uniqueEmail = "grey.rat+" + java.util.UUID.randomUUID() + "@gmail.com";
        return new UserProfile("Grey rat", "Lucy", uniqueEmail, VALID_USER_PASSWORD, USER_POINTS);
    }

    @Test
    void TestSpinValidator_UserDoesNotExist_ErrorReturned() {
        String errorMessage = gamblingValidator.validateWagerRequest(random.nextLong(50L, 100L), BigDecimal.valueOf(10L));
        Assertions.assertEquals(INVALID_WAGER_REQUEST, errorMessage);
    }

    @Test
    void TestSpinValidator_WagerIsZero_ErrorReturned() {
        currentUserProfile = createUserProfile();
        currentUserProfile.setTicketBalance(1L);
        currentUserProfile = userService.addUser(currentUserProfile);

        String errorMessage = gamblingValidator.validateWagerRequest(currentUserProfile.getUid(), BigDecimal.valueOf(0L));
        Assertions.assertEquals(INVALID_WAGER_TYPE, errorMessage);
    }

    @Test
    void TestSpinValidator_WagerIsNegative_ErrorReturned() {
        currentUserProfile = createUserProfile();
        currentUserProfile.setTicketBalance(1L);
        currentUserProfile = userService.addUser(currentUserProfile);

        String errorMessage = gamblingValidator.validateWagerRequest(currentUserProfile.getUid(), BigDecimal.valueOf(-10L));
        Assertions.assertEquals(INVALID_WAGER_TYPE, errorMessage);
    }

    @Test
    void TestSpinValidator_WagerExceedsUserBalance_ErrorReturned() {
        currentUserProfile = createUserProfile();
        currentUserProfile.setTicketBalance(1L);
        currentUserProfile = userService.addUser(currentUserProfile);

        String errorMessage = gamblingValidator.validateWagerRequest(currentUserProfile.getUid(), USER_POINTS.add(BigDecimal.valueOf(50L)));
        Assertions.assertEquals(WAGER_TOO_LARGE_ERROR, errorMessage);
    }

    @Test
    void TestSpinValidator_NotEnoughTickets_ErrorReturned() {
        currentUserProfile = createUserProfile();
        currentUserProfile.setTicketBalance(0L);
        currentUserProfile = userService.addUser(currentUserProfile);

        String errorMessage = gamblingValidator.validateWagerRequest(currentUserProfile.getUid(), BigDecimal.valueOf(10L));
        Assertions.assertEquals(NEED_AT_LEAST_ONE_TICKET_ERROR, errorMessage);
    }

    @Test
    void TestSpinValidator_ValidSpin_NoErrorReturned() {
        currentUserProfile = createUserProfile();
        currentUserProfile.setTicketBalance(1L);
        currentUserProfile = userService.addUser(currentUserProfile);

        String errorMessage = gamblingValidator.validateWagerRequest(currentUserProfile.getUid(), BigDecimal.valueOf(10L));
        Assertions.assertTrue(errorMessage.isEmpty());
    }
}
