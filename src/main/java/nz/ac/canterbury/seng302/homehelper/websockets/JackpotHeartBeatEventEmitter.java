package nz.ac.canterbury.seng302.homehelper.websockets;

import nz.ac.canterbury.seng302.homehelper.record.JackpotPoolUpdate;
import nz.ac.canterbury.seng302.homehelper.service.SpinService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.concurrent.atomic.AtomicReference;

import static nz.ac.canterbury.seng302.homehelper.utility.WebsocketTopics.JACKPOT_DISPLAY_TOPIC;

/**
 * This class is solely responsible for running the background task of periodically
 * pushing the {@link nz.ac.canterbury.seng302.homehelper.record.JackpotPoolUpdate}
 * event to all subscribed users
 */
@Service
@EnableScheduling
public class JackpotHeartBeatEventEmitter {
    private final SpinService spinService;
    private final SimpMessagingTemplate messenger;
    private final AtomicReference<BigDecimal> lastSentJackpotAmount = new AtomicReference<>(BigDecimal.ZERO.setScale(2, RoundingMode.FLOOR));
    Logger logger = LoggerFactory.getLogger(JackpotHeartBeatEventEmitter.class);


    public JackpotHeartBeatEventEmitter(SpinService spinService, SimpMessagingTemplate messenger) {
        this.spinService = spinService;
        this.messenger = messenger;
    }

    /**
     * Attempts to broadcast the JackpotPoolUpdate event every 1 minute.
     * First checks to see if the jackpot pool has changed since the last broadcast, if so, broadcast.
     */
    @Scheduled(fixedRate = 60000)
    public void broadcastUpdateJackpotDisplayHeartBeat() {
        try {
            BigDecimal currentAmount = spinService.getCurrentJackpotAmount();
            BigDecimal previousSentAmount = lastSentJackpotAmount.get();
            if (currentAmount.compareTo(previousSentAmount) == 0) {
                lastSentJackpotAmount.set(currentAmount);
                logger.info("firing jackpotDisplayHeartBeat {}", currentAmount);
                messenger.convertAndSend(JACKPOT_DISPLAY_TOPIC, new JackpotPoolUpdate(currentAmount.setScale(2, RoundingMode.FLOOR)));
            }
        } catch (Exception e) {
            logger.error("Error occurred while sending jackpotDisplayHeartBeat: {}", e.getMessage());
        }
    }
}
