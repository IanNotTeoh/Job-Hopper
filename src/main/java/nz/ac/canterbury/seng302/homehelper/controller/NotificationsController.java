package nz.ac.canterbury.seng302.homehelper.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class NotificationsController {

    private final SimpMessagingTemplate messagingTemplate;
    Logger logger = LoggerFactory.getLogger(NotificationsController.class);


    public NotificationsController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }


    // When a WebSocket/STOMP client sends a message to /app/notify, this method is triggered.
    // This is like @PostMapping but for STOMP messages over WebSocket.
    @MessageMapping("/notify")
    public void receiveNotification(String message) {
        // Broadcast to all clients subscribed to /topic/notifications
        messagingTemplate.convertAndSend("/topic/notifications", message);
        logger.info("Notification received: " + message);
    }

    @GetMapping("/notifications")
    public String notificationsPage() {
        return "notifications";
    }

}
