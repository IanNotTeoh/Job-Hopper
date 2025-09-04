package nz.ac.canterbury.seng302.homehelper.integration.notification;

import nz.ac.canterbury.seng302.homehelper.record.JackpotPoolUpdate;
import nz.ac.canterbury.seng302.homehelper.service.SpinService;
import nz.ac.canterbury.seng302.homehelper.websockets.JackpotHeartBeatEventEmitter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.math.BigDecimal;
import java.util.Optional;

import static nz.ac.canterbury.seng302.homehelper.utility.WebsocketTopics.JACKPOT_DISPLAY_TOPIC;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.*;

@SpringBootTest
public class JackpotHeartBeatEventEmitterTest {
    @MockBean
    private JavaMailSender javaMailSender;
    @MockBean
    private SpinService spinService;

    @SpyBean
    private SimpMessagingTemplate simpMessagingTemplate;

    @Autowired
    private JackpotHeartBeatEventEmitter jackpotHeartBeatEventEmitter;

    @Test
    void TestHeartBeat_JackpotDoesNotChange_MessageIsNotSentToJackpotWS() {
        when(spinService.getCurrentJackpotAmount()).thenReturn(BigDecimal.valueOf(100L));
        jackpotHeartBeatEventEmitter.broadcastUpdateJackpotDisplayHeartBeat();

        verify(simpMessagingTemplate).convertAndSend(
                eq(JACKPOT_DISPLAY_TOPIC),
                (Object) argThat(sentRecord ->
                        sentRecord instanceof JackpotPoolUpdate
                                && ((JackpotPoolUpdate) sentRecord).jackpotPoolCount().compareTo(BigDecimal.valueOf(100L)) == 0
                )
        );
        reset(simpMessagingTemplate);

        when(spinService.getCurrentJackpotAmount()).thenReturn(BigDecimal.valueOf(100L));
        jackpotHeartBeatEventEmitter.broadcastUpdateJackpotDisplayHeartBeat();

        verify(simpMessagingTemplate, never()).convertAndSend(anyString(), Optional.ofNullable(any()));
    }

    @Test
    void TestHeartBeat_JackpotDoesChange_MessageIsSentToJackpotWS() {
        when(spinService.getCurrentJackpotAmount()).thenReturn(BigDecimal.valueOf(100L));
        jackpotHeartBeatEventEmitter.broadcastUpdateJackpotDisplayHeartBeat();
        reset(simpMessagingTemplate);

        when(spinService.getCurrentJackpotAmount()).thenReturn(BigDecimal.valueOf(125L));
        jackpotHeartBeatEventEmitter.broadcastUpdateJackpotDisplayHeartBeat();

        verify(simpMessagingTemplate).convertAndSend(
                eq(JACKPOT_DISPLAY_TOPIC),
                (Object) argThat(sentRecord ->
                        sentRecord instanceof JackpotPoolUpdate
                                && ((JackpotPoolUpdate) sentRecord).jackpotPoolCount().compareTo(BigDecimal.valueOf(125L)) == 0
                )
        );
    }

    @Test
    void TestHeartBeat_DatabaseIsDown_MessageIsNotSentToJackpotWS() {
        when(spinService.getCurrentJackpotAmount()).thenThrow(new RuntimeException("db down"));
        assertDoesNotThrow(() -> jackpotHeartBeatEventEmitter.broadcastUpdateJackpotDisplayHeartBeat());
        verify(simpMessagingTemplate, never()).convertAndSend(anyString(), Optional.ofNullable(any()));
    }
}
