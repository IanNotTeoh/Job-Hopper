package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Subscription;
import nz.ac.canterbury.seng302.homehelper.notifications.CreateNotificationEvent;
import nz.ac.canterbury.seng302.homehelper.notifications.RemoveNotificationEvent;
import nz.ac.canterbury.seng302.homehelper.notifications.WebsocketEventType;
import nz.ac.canterbury.seng302.homehelper.record.WebsocketEventPayload;
import nz.ac.canterbury.seng302.homehelper.repository.SubscriptionRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.webjars.NotFoundException;

import java.util.List;
import java.util.Optional;

import static nz.ac.canterbury.seng302.homehelper.utility.WebsocketTopics.JOB_TOPIC;

/**
 * Service class responsible for managing subscriptions.
 * <p>
 * Provides methods to create, delete, retrieve, and notify about subscriptions.
 * Interacts with the {@link SubscriptionRepository} for database operations
 * and publishes events for subscription creation and removal notifications.
 */
@Service
public class SubscriptionService {

    private final ApplicationEventPublisher events;
    private final SimpMessagingTemplate messagingTemplate;
    private final SubscriptionRepository subscriptionRepository;


    public SubscriptionService(ApplicationEventPublisher events, SimpMessagingTemplate messagingTemplate,
                               SubscriptionRepository subscriptionRepository) {
        this.events = events;
        this.messagingTemplate = messagingTemplate;
        this.subscriptionRepository = subscriptionRepository;
    }


    /**
     * Creates a new subscription and saves it to the repository.
     * Also publishes a {@link CreateNotificationEvent} for the newly created subscription.
     *
     * @param s the subscription to create
     * @return the saved subscription instance
     */
    public Subscription subscribe(Subscription s) {
        Subscription saved = subscriptionRepository.save(s);
        events.publishEvent(new CreateNotificationEvent(saved));
        return saved;
    }


    /**
     * Sends a job notification message to all subscribers of a particular job and role.
     * The message is broadcast on a topic formatted as "/topic/job/{jobPostingId}/{role}".
     *
     * @param subscription the subscription containing job and role information
     * @param message      the notification message to send
     */
    public void sendJobNotification(Subscription subscription, String message) {
        Long jobPostingId = subscription.getJobPosting().getJobPostingId();
        String role        = subscription.getType();

        WebsocketEventPayload eventPayload = new WebsocketEventPayload(WebsocketEventType.NOTIFICATION_ADDED, message,subscription.getUserProfile().getUid() );
        // broadcast to everyone in a role
        messagingTemplate.convertAndSend(JOB_TOPIC + jobPostingId + "/" + role, eventPayload);
    }


    /**
     * Removes a subscription by its ID.
     * Throws a {@link NotFoundException} if no subscription with the given ID exists.
     * Publishes a {@link RemoveNotificationEvent} after successful deletion.
     *
     * @param subscriptionId the ID of the subscription to remove
     * @throws NotFoundException if the subscription is not found
     */
    public void unsubscribe(Long subscriptionId) {
        Subscription s = subscriptionRepository.findById(subscriptionId).orElseThrow(() ->
                new NotFoundException("No subscription found with id: " + subscriptionId));
        subscriptionRepository.delete(s);
        events.publishEvent(new RemoveNotificationEvent(s));
    }


    /**
     * Retrieves a subscription by user ID and job posting ID.
     *
     * @param userId       the user ID to filter subscriptions
     * @param jobPostingId the job posting ID to filter subscriptions
     * @return the subscription matching the user ID and job posting ID, or null if none found
     */
    public Optional<Subscription> getSubscriptionByUserIdAndJobPostingId(Long userId, Long jobPostingId) {
        return subscriptionRepository.findByUserIdAndJobPostingId(userId, jobPostingId);
    }


    /**
     * Retrieves all subscriptions associated with a given user ID.
     *
     * @param userId the user ID whose subscriptions are to be retrieved
     * @return a list of subscriptions belonging to the specified user
     */
    public List<Subscription> getAllSubscriptionsByUserId(Long userId) {
        return subscriptionRepository.findByUserId(userId);
    }
}

