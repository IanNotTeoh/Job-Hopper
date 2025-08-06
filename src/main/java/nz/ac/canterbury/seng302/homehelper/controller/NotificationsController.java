package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.service.SubscriptionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;


@Controller
public class NotificationsController {

    private final SimpMessagingTemplate messagingTemplate;
    Logger logger = LoggerFactory.getLogger(NotificationsController.class);


    public NotificationsController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/notify")
    public void receiveNotification(String message) {
        // Broadcast to all clients subscribed to /topic/notifications
        messagingTemplate.convertAndSend("/topic/notifications", message);
        logger.info("Notification received: " + message);
    }
}
