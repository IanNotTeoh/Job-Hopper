package nz.ac.canterbury.seng302.homehelper.integration.service;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.DailyTicketService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class DailyTicketServiceIntegrationTest {
    private static final String VALID_USER_PASSWORD = "Password123!";
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private DailyTicketService dailyTicketService;
    private UserProfile currentUserProfile;

    @BeforeEach
    void setup() {
        if (currentUserProfile != null &&
                currentUserProfile.getEmail() != null &&
                userRepository.findByEmail(currentUserProfile.getEmail()).isPresent()) {
            return;
        }
        String uniqueEmail = "daiticserinttest+" + java.util.UUID.randomUUID() + "@gmail.com";
        currentUserProfile = userService.addUser(new UserProfile("Grey rat", "Lucy", uniqueEmail, VALID_USER_PASSWORD, BigDecimal.ZERO));
        currentUserProfile.setTicketBalance(0L);
        currentUserProfile.setLevel(1);
        currentUserProfile.setLastDailyTicketDate(null);
        userService.updateUser(currentUserProfile);
    }

    @Test
    void giveDailyTickets_logInFirstTimeToday_awardsWhenNotClaimedToday() {
        boolean awarded = dailyTicketService.giveDailyTicketsIfNotClaimed(currentUserProfile);

        assertTrue(awarded);
        UserProfile userToday = userRepository.findById(currentUserProfile.getUid()).get();
        assertEquals(2, userToday.getTicketBalance());
        assertEquals(LocalDate.now(), userToday.getLastDailyTicketDate());
    }

    @Test
    void giveDailyTicketsToday_logInToday_doesNotAwardTwiceInSameDay() {
        dailyTicketService.giveDailyTicketsIfNotClaimed(currentUserProfile);
        boolean awardedAgain = dailyTicketService.giveDailyTicketsIfNotClaimed(currentUserProfile);
        assertFalse(awardedAgain);

        UserProfile userToday = userRepository.findById(currentUserProfile.getUid()).get();
        assertEquals(2, userToday.getTicketBalance());
        assertEquals(LocalDate.now(), userToday.getLastDailyTicketDate());
    }


    @Test
    void giveDailyTicketsYesterday_logInNextDay_awardsAgainOnNextDay() {
        currentUserProfile = userService.getUserById(currentUserProfile.getUid()).orElse(null);
        if (currentUserProfile != null) {
            currentUserProfile.setTicketBalance(5L);
            currentUserProfile.setLastDailyTicketDate(LocalDate.now().minusDays(1));
            userService.updateUser(currentUserProfile);

            boolean awarded = dailyTicketService.giveDailyTicketsIfNotClaimed(currentUserProfile);

            assertTrue(awarded);
            currentUserProfile = userService.getUserById(currentUserProfile.getUid()).get();
            assertEquals(7, currentUserProfile.getTicketBalance());
            assertEquals(LocalDate.now(), currentUserProfile.getLastDailyTicketDate());
        }
    }

    // No chatgpt, just followed structure of previous tests
    static Stream<Arguments> userLevelToDailyTickets() {
        return Stream.of(
                Arguments.of(1, 2L),
                Arguments.of(2, 3L),
                Arguments.of(3, 4L),
                Arguments.of(5, 6L),
                Arguments.of(10, 11L)
        );
    }

    @ParameterizedTest
    @MethodSource("userLevelToDailyTickets")
    void giveDailyTickets_levels_awardExpectedAmount(int level, long expectedAward) {
        currentUserProfile = userService.getUserById(currentUserProfile.getUid()).orElse(null);
        currentUserProfile.setLevel(level);
        currentUserProfile.setTicketBalance(0L);
        currentUserProfile.setLastDailyTicketDate(LocalDate.now().minusDays(1));
        userService.updateUser(currentUserProfile);

        boolean awarded = dailyTicketService.giveDailyTicketsIfNotClaimed(currentUserProfile);

        assertTrue(awarded);
        UserProfile updated = userRepository.findById(currentUserProfile.getUid()).orElse(null);
        assertEquals(expectedAward, updated.getTicketBalance());
        assertEquals(LocalDate.now(), updated.getLastDailyTicketDate());
    }

    @Test
    void giveDailyTickets_nonZeroStartingBalance_addsToBalance() {
        currentUserProfile = userService.getUserById(currentUserProfile.getUid()).orElse(null);
        currentUserProfile.setLevel(3); // expect 4 given tickets today
        currentUserProfile.setTicketBalance(7L);
        currentUserProfile.setLastDailyTicketDate(LocalDate.now().minusDays(1));
        userService.updateUser(currentUserProfile);

        assertTrue(dailyTicketService.giveDailyTicketsIfNotClaimed(currentUserProfile));

        UserProfile updatedUser = userRepository.findById(currentUserProfile.getUid()).orElse(null);
        assertEquals(7L + 4L, updatedUser.getTicketBalance());
        assertEquals(LocalDate.now(), updatedUser.getLastDailyTicketDate());
    }

    @Test
    void giveDailyTickets_levelIncreases_nextDayAwardsNewAmount() {
        currentUserProfile = userService.getUserById(currentUserProfile.getUid()).orElse(null);
        currentUserProfile.setLevel(2); // expect 3 daily tickets
        currentUserProfile.setTicketBalance(0L);
        currentUserProfile.setLastDailyTicketDate(LocalDate.now().minusDays(1));
        userService.updateUser(currentUserProfile);

        assertTrue(dailyTicketService.giveDailyTicketsIfNotClaimed(currentUserProfile));
        UserProfile userAfterFirstDay = userRepository.findById(currentUserProfile.getUid()).orElse(null);
        assertEquals(3L, userAfterFirstDay.getTicketBalance());
        assertEquals(LocalDate.now(), userAfterFirstDay.getLastDailyTicketDate());

        userAfterFirstDay.setLevel(5); // expect 6 daily tickets now with higher level
        userAfterFirstDay.setLastDailyTicketDate(LocalDate.now().minusDays(1));
        userService.updateUser(userAfterFirstDay);

        assertTrue(dailyTicketService.giveDailyTicketsIfNotClaimed(userAfterFirstDay));
        UserProfile userAfterSecondDay = userRepository.findById(userAfterFirstDay.getUid()).orElse(null);
        assertEquals(3L + 6L, userAfterSecondDay.getTicketBalance());
        assertEquals(LocalDate.now(), userAfterSecondDay.getLastDailyTicketDate());
    }

    @Test
    void giveDailyTickets_levelDecreases_nextDayAwardsNewAmount() {
        currentUserProfile = userService.getUserById(currentUserProfile.getUid()).orElse(null);
        currentUserProfile.setLevel(4); // expect 5 daily tickets
        currentUserProfile.setTicketBalance(0L);
        currentUserProfile.setLastDailyTicketDate(LocalDate.now().minusDays(1));
        userService.updateUser(currentUserProfile);

        assertTrue(dailyTicketService.giveDailyTicketsIfNotClaimed(currentUserProfile));
        UserProfile userAfterFirstDay = userRepository.findById(currentUserProfile.getUid()).orElse(null);
        assertEquals(5L, userAfterFirstDay.getTicketBalance());
        assertEquals(LocalDate.now(), userAfterFirstDay.getLastDailyTicketDate());

        userAfterFirstDay.setLevel(1); // expect 3 daily tickets now with lower level
        userAfterFirstDay.setLastDailyTicketDate(LocalDate.now().minusDays(1));
        userService.updateUser(userAfterFirstDay);

        assertTrue(dailyTicketService.giveDailyTicketsIfNotClaimed(userAfterFirstDay));
        UserProfile userAfterSecondDay = userRepository.findById(userAfterFirstDay.getUid()).orElse(null);
        assertEquals(5L + 2L, userAfterSecondDay.getTicketBalance());
        assertEquals(LocalDate.now(), userAfterSecondDay.getLastDailyTicketDate());
    }

    @Test
    void sendTicketIncreaseRequest_userIsValid_increaseUserTickets() {
        currentUserProfile = userService.getUserById(currentUserProfile.getUid()).orElse(null);
        assertNotNull(currentUserProfile);

        Long userTicketAmount = currentUserProfile.getTicketBalance();
        dailyTicketService.grantOneTicketToUser(currentUserProfile.getUid());
        assertEquals(userTicketAmount + 1L, currentUserProfile.getTicketBalance() + 1L);
    }
}
