package nz.ac.canterbury.seng302.homehelper.integration.service;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.DailyTicketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class DailyTicketServiceIntegrationTest {
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DailyTicketService dailyTicketService;

    private UserProfile userProfile;

    @BeforeEach
    void setup() {
        userProfile = new UserProfile("Smith", "John", "john.smith@example.com", "Password123!", BigDecimal.ZERO);
        userProfile.setTicketBalance(0L);
        userProfile.setLastDailyTicketDate(null);
        userProfile = userRepository.save(userProfile);
    }

    @Test
    void giveDailyTickets_logInFirstTimeToday_awardsWhenNotClaimedToday() {
        boolean awarded = dailyTicketService.giveDailyTicketsIfNotClaimed(userProfile.getUid());

        assertTrue(awarded);
        UserProfile userToday = userRepository.findById(userProfile.getUid()).get();
        assertEquals(2, userToday.getTicketBalance());
        assertEquals(LocalDate.now(), userToday.getLastDailyTicketDate());
    }

    @Test
    void giveDailyTicketsToday_logInToday_doesNotAwardTwiceInSameDay() {
        dailyTicketService.giveDailyTicketsIfNotClaimed(userProfile.getUid());
        boolean awardedAgain = dailyTicketService.giveDailyTicketsIfNotClaimed(userProfile.getUid());
        assertFalse(awardedAgain);

        UserProfile userToday = userRepository.findById(userProfile.getUid()).get();
        assertEquals(2, userToday.getTicketBalance());
        assertEquals(LocalDate.now(), userToday.getLastDailyTicketDate());
    }


    @Test
    void giveDailyTicketsYesterday_logInNextDay_awardsAgainOnNextDay() {
        userProfile.setTicketBalance(5L);
        userProfile.setLastDailyTicketDate(LocalDate.now().minusDays(1));
        userRepository.save(userProfile);

        boolean awarded = dailyTicketService.giveDailyTicketsIfNotClaimed(userProfile.getUid());

        assertTrue(awarded);
        UserProfile refreshed = userRepository.findById(userProfile.getUid()).get();
        assertEquals(7, refreshed.getTicketBalance());
        assertEquals(LocalDate.now(), refreshed.getLastDailyTicketDate());
    }
}
