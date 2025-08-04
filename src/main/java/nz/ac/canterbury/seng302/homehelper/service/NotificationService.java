//package nz.ac.canterbury.seng302.homehelper.service;
//
//import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
//import nz.ac.canterbury.seng302.homehelper.entity.Notification;
//import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
//import nz.ac.canterbury.seng302.homehelper.record.NotificationDTO;
//import nz.ac.canterbury.seng302.homehelper.repository.NotificationsRepository;
//import org.springframework.context.ApplicationEventPublisher;
//import org.springframework.stereotype.Component;
//
//import java.time.LocalDateTime;
//import java.util.Optional;
//
//@Component
//public class NotificationService {
//
//    private final NotificationsRepository notificationsRepository;
//
//    // Springs own implementation of event publisher to its @listeners
//    private final ApplicationEventPublisher eventPublisher;
//    private final JobPostingService jobPostingService;
//    private final SubscriptionService subscriptionService;
//
//    public NotificationService(
//            NotificationsRepository notificationsRepository,
//            ApplicationEventPublisher eventPublisher,
//            JobPostingService jobPostingService,
//            SubscriptionService subscriptionService) {
//        this.notificationsRepository = notificationsRepository;
//        this.eventPublisher = eventPublisher;
//        this.jobPostingService = jobPostingService;
//        this.subscriptionService = subscriptionService;
//    }
//
//    public NotificationDTO createAndPublishNotif(UserProfile recipient, JobPosting jobPosting, String message) {
//        // persist the Notification
//        Notification entity = new Notification();
//        entity.setRecipient(recipient);
//        entity.setJobPosting(jobPosting);
//        entity.setMessage(message);
//        entity.setDate(LocalDateTime.now());
//        Notification saved = notificationsRepository.save(entity);
//
//        NotificationDTO notifDTO = new NotificationDTO(
//                saved.getNotificationId(),
//                saved.getJobPosting(),
//                saved.getMessage(),
//                saved.getDate(),
//                saved.getRecipient()
//        );
//        eventPublisher.publishEvent(notifDTO);
//        return notifDTO;
//    }
//
//    // TODO: REMOVE JUST FOR TSTING
//    public void notifyJobEvent(UserProfile owner, Long jobId, String message) {
//        Optional<JobPosting> optionalJobPosting = jobPostingService.getJobPostingByJobId(2L);
//        if (optionalJobPosting.isPresent()) {
//            JobPosting jobPosting = optionalJobPosting.get();
//            // Notify owner
//            createAndPublishNotif(owner, jobPosting, message);
////            // Notify all explicit subscribers
//            subscriptionService.getAllSubscribers()  // returns List<UserProfile>
//                    .forEach(sub -> createAndPublishNotif(sub, jobPosting, message));
//        }
//    }
//}