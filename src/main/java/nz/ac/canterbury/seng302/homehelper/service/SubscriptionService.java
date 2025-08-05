package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Subscription;
import nz.ac.canterbury.seng302.homehelper.repository.SubscriptionRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public SubscriptionService(SubscriptionRepository subscriptionRepository, SimpMessagingTemplate messagingTemplate) {
        this.subscriptionRepository = subscriptionRepository;
        this.messagingTemplate = messagingTemplate;
    }

    public void subscribe(Subscription subscription) {
        subscriptionRepository.save(subscription);
    }

    public void sendJobNotification(Subscription subscription, String message) {
        messagingTemplate.convertAndSend("/topic/job/" + subscription.getJobPosting().getJobPostingId() + "/type/" + subscription.getUserProfile().getUid() , message);
    }

    public Subscription getSubscriptionBySubscriberAndJobId(Long userId, Long jobPostingId) {
        return subscriptionRepository.findBySubscriberAndJobPosting(userId, jobPostingId);
    }
}
