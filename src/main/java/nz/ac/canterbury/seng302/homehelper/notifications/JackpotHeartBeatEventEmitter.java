package nz.ac.canterbury.seng302.homehelper.notifications;

import nz.ac.canterbury.seng302.homehelper.record.JackpotPoolUpdate;
import nz.ac.canterbury.seng302.homehelper.service.SpinService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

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
    private final AtomicLong lastSentJackpotAmount = new AtomicLong(0);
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
            Long currentAmount = spinService.getCurrentJackpotAmount();
            Long previousSentAmount = lastSentJackpotAmount.get();
            if (!Objects.equals(currentAmount, previousSentAmount)) {
                lastSentJackpotAmount.set(currentAmount);
                logger.info("firing jackpotDisplayHeartBeat {}", currentAmount);
                messenger.convertAndSend(JACKPOT_DISPLAY_TOPIC, new JackpotPoolUpdate(currentAmount));
            }
        } catch (Exception e) {
            logger.error("Error occurred while sending jackpotDisplayHeartBeat: {}", e.getMessage());
        }
    }
}
