package nz.ac.canterbury.seng302.homehelper.notifications;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import nz.ac.canterbury.seng302.homehelper.record.NotificationDTO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class NotificationEventListener{
    private final SimpMessagingTemplate messagingTemplate;
    Logger logger = LoggerFactory.getLogger(NotificationEventListener.class);

    public NotificationEventListener(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * triggered whenever NotificationService publishes a NewNotificationEvent.
     */
    @EventListener
    public void handleNewNotification(NewNotificationEvent event) {
        logger.info("Pushing notif to user {}", event.notification());
        // extract notification payload
        NotificationDTO dto = event.notification();

        // send over websocket to specified recipient
        messagingTemplate.convertAndSendToUser(
                dto.recipient().getUid().toString(),
                "/queue/notifications",
                dto
        );
    }
}
