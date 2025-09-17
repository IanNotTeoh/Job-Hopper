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
}
