package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Subscription;
import nz.ac.canterbury.seng302.homehelper.notifications.CreateNotificationEvent;
import nz.ac.canterbury.seng302.homehelper.notifications.RemoveNotificationEvent;
import nz.ac.canterbury.seng302.homehelper.repository.SubscriptionRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.webjars.NotFoundException;

import java.util.List;

@Service
public class SubscriptionService {
    private final SubscriptionRepository repo;
    private final ApplicationEventPublisher events;
    private final SimpMessagingTemplate messagingTemplate;
    private final SubscriptionRepository subscriptionRepository;

    public SubscriptionService(SubscriptionRepository repo,
                               ApplicationEventPublisher events, SimpMessagingTemplate messagingTemplate, SubscriptionRepository subscriptionRepository) {
        this.repo   = repo;
        this.events = events;
        this.messagingTemplate = messagingTemplate;
        this.subscriptionRepository = subscriptionRepository;
    }

    public Subscription subscribe(Subscription s) {
        Subscription saved = repo.save(s);
        events.publishEvent(new CreateNotificationEvent(saved));
        return saved;
    }

    public void sendJobNotification(Subscription subscription, String message) {
        Long jobPostingId = subscription.getJobPosting().getJobPostingId();
        String role        = subscription.getType();
        // broadcast to everyone in role
        messagingTemplate.convertAndSend(
                "/topic/job/" + jobPostingId + "/" + role,
                message
        );
    }

    //TODO: implement unsubscribe
    public void unsubscribe(Long id) {
        Subscription s = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("eergerG"));
        repo.delete(s);
        events.publishEvent(new RemoveNotificationEvent(s));
    }

    public Subscription getSubscriptionByUserIdAndJobId(Long userId, Long jobPostingId) {
        return repo.findByUserIdAndJobPostingId(userId, jobPostingId);
    }

    public List<Subscription> getAllSubscriptionsByUserId(Long userId) {
        return subscriptionRepository.findByUserId(userId);
    }
}

