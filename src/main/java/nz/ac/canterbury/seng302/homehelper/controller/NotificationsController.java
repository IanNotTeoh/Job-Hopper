package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Subscription;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.SubscriptionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Collections;
import java.util.List;


@Controller
public class NotificationsController {

    private final SimpMessagingTemplate messagingTemplate;
    private final SubscriptionService subscriptionService;
    Logger logger = LoggerFactory.getLogger(NotificationsController.class);


    public NotificationsController(SimpMessagingTemplate messagingTemplate, SubscriptionService subscriptionService) {
        this.messagingTemplate = messagingTemplate;
        this.subscriptionService = subscriptionService;
    }


    // When a WebSocket/STOMP client sends a message to /app/notify, this method is triggered.
    // This is like @PostMapping but for STOMP messages over WebSocket.
    @MessageMapping("/notify")
    public void receiveNotification(String message) {
        // Broadcast to all clients subscribed to /topic/notifications
        messagingTemplate.convertAndSend("/topic/notifications", message);
        logger.info("Notification received: " + message);
    }

//    @GetMapping("/notifications")
//    public String getNotificationsPage(Model model, UserProfile user) {
//        List<Subscription> subscriptions = Collections.singletonList(subscriptionService.getSubscriptionBySubscriberAndJobId(user.getUid(), user.getRenovationRecords().getFirst().getJobs().getFirst().getJobId()));
//        model.addAttribute("user", user);
//        model.addAttribute("subscriptions", subscriptions);
//        return "notifications";
//    }

}
