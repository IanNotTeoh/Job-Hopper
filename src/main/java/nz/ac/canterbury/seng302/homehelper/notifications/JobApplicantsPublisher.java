//package nz.ac.canterbury.seng302.homehelper.notifications;
//
//import org.springframework.messaging.simp.SimpMessagingTemplate;
//import org.springframework.stereotype.Component;
//
//import java.util.List;
//import java.util.concurrent.CopyOnWriteArrayList;
//
//@Component
//public class JobApplicantsPublisher implements Publisher {
//    // Copy on Write List is a threadsafe array list, delays copying data until actually modified
//    private final List<Subscriber> subscribers = new CopyOnWriteArrayList<>();
//    private final SimpMessagingTemplate messagingTemplate;
//
//    public JobApplicantsPublisher(SimpMessagingTemplate messagingTemplate) {
//        this.messagingTemplate = messagingTemplate;
//    }
//
//    @Override
//    public void subscribe(Subscriber subscriber) {
//        subscribers.add(subscriber);
//    }
//
//    @Override
//    public void unsubscribe(Subscriber subscriber) {
//        subscribers.remove(subscriber);
//    }
//
//    @Override
//    public void notifySubscribers(String message) {
//        // Call the WebSocket endpoint
//        messagingTemplate.convertAndSend("/topic/notifications", message);
//
//        // Also call receiveNotification() if needed
//        for (Subscriber subscriber : subscribers) {
//            subscriber.receiveNotification(message);
//        }
//    }
//}
