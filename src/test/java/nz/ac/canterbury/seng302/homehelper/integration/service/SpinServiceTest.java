package nz.ac.canterbury.seng302.homehelper.integration.service;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.record.SpinOutcomeResponse;
import nz.ac.canterbury.seng302.homehelper.service.JackpotTransactionService;
import nz.ac.canterbury.seng302.homehelper.service.SpinService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;

import static org.mockito.Mockito.when;


@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class SpinServiceTest {
    private static final String VALID_USER_PASSWORD = "Password123!";
    private static final BigDecimal JACKPOT_POOL_AMOUNT = BigDecimal.valueOf(10000L).setScale(2, RoundingMode.UNNECESSARY);
    private static final int JACKPOT_INDEX = 0;
    private static final int ZERO_X_INDEX = 1;
    private static final int TWO_X_INDEX = 4;
    private static final String JACKPOT_OUTCOME_STRING = String.format("YOU WON THE JACKPOT. YOU'VE GAINED %s points.", JACKPOT_POOL_AMOUNT.toPlainString());
    private static final String SPIN_OUTCOME_FORMAT_STRING = "You rolled a %sx, you've %s %s points.";
    @MockBean
    private JavaMailSender mailSender;
    @Autowired
    private SpinService spinService;
    @MockBean
    private SecureRandom mockedSecureRandom;
    @Autowired
    private UserService userService;
    @Autowired
    private JackpotTransactionService jackpotTransactionService;

    private UserProfile currentUserProfile;

    @BeforeEach
    void setup() {
        String uniqueEmail = "grey.rat+" + java.util.UUID.randomUUID() + "@gmail.com";
        currentUserProfile = userService.addUser(new UserProfile("Grey rat", "Lucy", uniqueEmail, VALID_USER_PASSWORD, BigDecimal.valueOf(50L)));
        jackpotTransactionService.getJackpotCountAndResetToZero();
        jackpotTransactionService.addToPool(JACKPOT_POOL_AMOUNT);
    }

    @Test
    void TestSpinForUser_UserRolledJackpot_JackpotOutcomeReturned() {
        when(mockedSecureRandom.nextInt(10000)).thenReturn(JACKPOT_INDEX);

        ReflectionTestUtils.setField(spinService, "random", mockedSecureRandom);

        SpinOutcomeResponse spinOutcomeResponse = spinService.spinForUser(currentUserProfile.getUid(), BigDecimal.valueOf(10L));
        Assertions.assertEquals(JACKPOT_OUTCOME_STRING, spinOutcomeResponse.result());
        Assertions.assertEquals(JACKPOT_INDEX, spinOutcomeResponse.segmentIndex());
        Assertions.assertEquals(0, currentUserProfile.getPoints().add(JACKPOT_POOL_AMOUNT).compareTo(spinOutcomeResponse.userPoints()));
    }

    @Test
    void TestSpinForUser_UserRolledANegativeResult_PointsCalculatedProperly() {
        when(mockedSecureRandom.nextInt(10000)).thenReturn(ZERO_X_INDEX);
        when(mockedSecureRandom.nextInt(1, 30)).thenReturn(ZERO_X_INDEX);

        ReflectionTestUtils.setField(spinService, "random", mockedSecureRandom);
        BigDecimal wageredAmount = BigDecimal.valueOf(10L).setScale(2, RoundingMode.UNNECESSARY);

        SpinOutcomeResponse spinOutcomeResponse = spinService.spinForUser(currentUserProfile.getUid(), wageredAmount);
        Assertions.assertEquals(String.format(SPIN_OUTCOME_FORMAT_STRING, "0", "lost", wageredAmount.toPlainString()), spinOutcomeResponse.result());
        Assertions.assertEquals(ZERO_X_INDEX, spinOutcomeResponse.segmentIndex());
        Assertions.assertEquals(0, currentUserProfile.getPoints().subtract(wageredAmount).compareTo(spinOutcomeResponse.userPoints()));
    }

    @Test
    void TestSpinForUser_UserRolledANegativeResult_LostPointsAddedToJackpotPool() {
        when(mockedSecureRandom.nextInt(10000)).thenReturn(ZERO_X_INDEX);
        when(mockedSecureRandom.nextInt(1, 30)).thenReturn(ZERO_X_INDEX);

        ReflectionTestUtils.setField(spinService, "random", mockedSecureRandom);
        BigDecimal wageredAmount = BigDecimal.valueOf(10L).setScale(2, RoundingMode.UNNECESSARY);

        SpinOutcomeResponse spinOutcomeResponse = spinService.spinForUser(currentUserProfile.getUid(), wageredAmount);
        Assertions.assertEquals(String.format(SPIN_OUTCOME_FORMAT_STRING, "0", "lost", wageredAmount.toPlainString()), spinOutcomeResponse.result());
        Assertions.assertEquals(0, JACKPOT_POOL_AMOUNT.add(wageredAmount).compareTo(jackpotTransactionService.getCurrentJackpotAmount()));
    }

    @Test
    void TestSpinForUser_UserRolledAPositiveResult_PointsCalculatedProperly() {
        when(mockedSecureRandom.nextInt(10000)).thenReturn(TWO_X_INDEX);
        when(mockedSecureRandom.nextInt(1, 30)).thenReturn(TWO_X_INDEX);

        ReflectionTestUtils.setField(spinService, "random", mockedSecureRandom);
        BigDecimal wageredAmount = BigDecimal.valueOf(10L).setScale(2, RoundingMode.UNNECESSARY);

        SpinOutcomeResponse spinOutcomeResponse = spinService.spinForUser(currentUserProfile.getUid(), wageredAmount);
        Assertions.assertEquals(String.format(SPIN_OUTCOME_FORMAT_STRING, "2", "gained", wageredAmount.toPlainString()), spinOutcomeResponse.result());
        Assertions.assertEquals(TWO_X_INDEX, spinOutcomeResponse.segmentIndex());
        Assertions.assertEquals(0, currentUserProfile.getPoints().add(wageredAmount).compareTo(spinOutcomeResponse.userPoints()));
    }
}
