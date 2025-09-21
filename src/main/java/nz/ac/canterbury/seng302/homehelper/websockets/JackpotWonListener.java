package nz.ac.canterbury.seng302.homehelper.websockets;

import nz.ac.canterbury.seng302.homehelper.record.JackpotPoolUpdate;
import nz.ac.canterbury.seng302.homehelper.record.JackpotWonUpdate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.math.RoundingMode;

import static nz.ac.canterbury.seng302.homehelper.utility.WebsocketTopics.JACKPOT_DISPLAY_TOPIC;

@Component
public class JackpotWonListener {
    private final SimpMessagingTemplate simpMessagingTemplate;

    public JackpotWonListener(SimpMessagingTemplate simpMessagingTemplate) {
        this.simpMessagingTemplate = simpMessagingTemplate;
    }

    /**
     * Listens for the {@link JackpotWonUpdate} fired by {@link nz.ac.canterbury.seng302.homehelper.service.SpinService}
     * after a database commit has been made to the jackpot to reset it to zero.
     *
     * @param jackpotWonUpdate A record containing the new amount of the jackpot pool, hard set to 0L
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onJackpotWon(JackpotWonUpdate jackpotWonUpdate) {
        simpMessagingTemplate.convertAndSend(JACKPOT_DISPLAY_TOPIC, new JackpotPoolUpdate(jackpotWonUpdate.newPoolAmount().setScale(0, RoundingMode.FLOOR)));
    }
}
