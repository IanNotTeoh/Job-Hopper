package nz.ac.canterbury.seng302.homehelper.integration.notification;

import nz.ac.canterbury.seng302.homehelper.entity.Jackpot;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.record.JackpotPoolUpdate;
import nz.ac.canterbury.seng302.homehelper.repository.JackpotRepository;
import nz.ac.canterbury.seng302.homehelper.service.SpinService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.test.annotation.DirtiesContext;

import java.time.Duration;

import static nz.ac.canterbury.seng302.homehelper.utility.WebsocketTopics.JACKPOT_DISPLAY_TOPIC;
import static org.mockito.Mockito.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class JackpotWonListenerTest {
    private static final String USER_EMAIL = "user@example.com";
    private static final String VALID_USER_PASSWORD = "Password123!";
    private static final String JACKPOT_GLOBAL_KEY = "GLOBAL_JACKPOT";

    @Autowired
    private SpinService spinService;
    @SpyBean
    private SimpMessagingTemplate simpMessagingTemplate;
    @Autowired
    private UserService userService;
    private UserProfile currentUserProfile;
    @Autowired
    private JackpotRepository jackpotRepository;
    private int userCount = 0;
    @MockBean
    private JavaMailSender javaMailSender;

    @BeforeEach
    void setUp() {
        currentUserProfile = userService.addUser(new UserProfile("Grey rat", "Lucy", userCount + USER_EMAIL, VALID_USER_PASSWORD, 50L));
        userCount++;
        jackpotRepository.findBySingletonKey(JACKPOT_GLOBAL_KEY).orElseGet(() -> jackpotRepository.saveAndFlush(new Jackpot(10000L)));

    }

    @Test
    void TestWebSocketNotifiedAfterJackpotWon_JackpotWonEventFired_MessageIsSentToWebSocket() {
        spinService.handleJackpot(currentUserProfile.getUid());

        Awaitility.await().atMost(Duration.ofSeconds(2)).untilAsserted(() -> {
            verify(simpMessagingTemplate).convertAndSend(
                    eq(JACKPOT_DISPLAY_TOPIC),
                    (Object) argThat(sentRecord ->
                            sentRecord instanceof JackpotPoolUpdate
                                    && ((JackpotPoolUpdate) sentRecord).jackpotPoolCount() == 0L
                    )
            );
        });
    }
}
