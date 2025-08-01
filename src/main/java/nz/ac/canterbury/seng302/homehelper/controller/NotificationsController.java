package nz.ac.canterbury.seng302.homehelper.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class NotificationsController {

    private final SimpMessagingTemplate messagingTemplate;

    public NotificationsController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    // When a WebSocket/STOMP client sends a message to /app/notify, this method is triggered.
    // This is like @PostMapping, but for STOMP messages over WebSocket.
    @MessageMapping("/notify")
    public void receiveNotification(String message) {
        // Broadcast to all clients subscribed to /topic/notifications
        messagingTemplate.convertAndSend("/topic/notifications", message);
    }

    // Used trigger notifications from elsewhere in the app
    public void sendNotificationToAll(String message) {
        messagingTemplate.convertAndSend("/topic/notifications", message);
    }

}
