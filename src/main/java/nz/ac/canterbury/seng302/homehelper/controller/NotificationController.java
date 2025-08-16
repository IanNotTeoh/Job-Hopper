package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Notification;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.NotificationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Optional;

import static nz.ac.canterbury.seng302.homehelper.utility.AddAttributes.addNotificationComponentAttributes;
import static nz.ac.canterbury.seng302.homehelper.utility.AddAttributes.addNotificationPageAttributes;

@Controller
public class NotificationController {

    public static final String REDIRECT_LOGIN = "redirect:/login";
    public static final String NOTIFICATION_COMPONENT = "fragments/jobNotification :: jobNotificationComponent";
    public static final String UNABLE_TO_OBTAIN_USER_EMAIL = "Unable to obtain user email";
    public static final String ANONYMOUS_USER = "anonymousUser";
    private final NotificationService notificationService;
    private final JobService jobService;
    private final UserService userService;
    private final SimpMessagingTemplate messagingTemplate;
    Logger logger = LoggerFactory.getLogger(NotificationController.class);

    @Autowired
    public NotificationController(NotificationService notificationService,
                                  UserService userService,
                                  SimpMessagingTemplate messagingTemplate,
                                  JobService jobService) {
        this.notificationService = notificationService;
        this.userService = userService;
        this.messagingTemplate = messagingTemplate;
        this.jobService = jobService;
    }

    /**
     * Receives a notification message and broadcasts it to all subscribed clients.
     *
     * @param message The notification message to be sent to clients.
     */
    @MessageMapping("/notify")
    public void receiveNotification(String message) {
        // Broadcast to all clients subscribed to /topic/notifications
        messagingTemplate.convertAndSend("/topic/notifications", message);
        logger.info("Notification received: " + message);
    }

    /**
     * Display the notification's page for the user
     *
     * @param model Model, the Spring MVC model to which attributes are added for rendering.
     * @return the HTML template to display
     */
    @GetMapping("/notifications")
    public String getNotifications(Model model) {

        logger.info("GET /notifications");
        String userEmail;
        try {
            userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (NullPointerException e) {
            logger.error(UNABLE_TO_OBTAIN_USER_EMAIL);
            return REDIRECT_LOGIN;
        }
        if (userEmail.equals(ANONYMOUS_USER) || userEmail.isEmpty()) {
            return REDIRECT_LOGIN;
        }
        Optional<UserProfile> userProfileOptional = userService.getUserByEmail(userEmail);
        if (userProfileOptional.isEmpty()) {
            return REDIRECT_LOGIN;
        }
        List<Job> allJobs = jobService.findAllJobsWithNotificationsForUser(userProfileOptional.get().getUid());
        addNotificationPageAttributes(model, userProfileOptional.get().getUid(), notificationService, jobService.getAllJobPicPaths(allJobs));
        return "notifications.html";
    }


    /**
     * Renders the notification component for a specified notification ID, if the user is authorized and valid.
     * Includes necessary data and attributes for the notification's context.
     *
     * @param notificationId The ID of the notification to be retrieved and displayed.
     * @param model          The Spring MVC model to which attributes are added for rendering the notification component.
     * @return A string representing the HTML fragment of the notification component. If the user is not authenticated or valid,
     *         redirects to the login page.
     */
    @GetMapping(value = "/notifications/component/{notificationId}", produces = MediaType.TEXT_HTML_VALUE)
    public String notificationComponent(@PathVariable Long notificationId, Model model) {

        logger.info("GET /notifications/component");
        String userEmail;
        try {
            userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (NullPointerException e) {
            logger.error(UNABLE_TO_OBTAIN_USER_EMAIL);
            return REDIRECT_LOGIN;
        }
        if (userEmail.equals(ANONYMOUS_USER) || userEmail.isEmpty()) {
            return REDIRECT_LOGIN;
        }
        Optional<UserProfile> userProfileOptional = userService.getUserByEmail(userEmail);
        if (userProfileOptional.isEmpty()) {
            return REDIRECT_LOGIN;
        }

        List<Job> allJobs = jobService.findAllJobsWithNotificationsForUser(userProfileOptional.get().getUid());
        Optional<Notification> newNotificationOptional = notificationService.getNotificationById(notificationId);
        Notification newNotification = new Notification();
        if (newNotificationOptional.isPresent()) {
            newNotification = newNotificationOptional.get();
        }
        addNotificationComponentAttributes(model, newNotification, jobService.getAllJobPicPaths(allJobs));

        return NOTIFICATION_COMPONENT;
    }

    /**
     * Retrieves the ID of the latest notification for a given user.
     *
     * @param userId The ID of the user for whom the latest notification ID is being retrieved.
     * @return A ResponseEntity containing the latest notification ID for the user, or -1 if no notifications exist.
     */
    @GetMapping(path = "/notifications/latest-id/{userId}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Long> getLatestNotificationId(@PathVariable Long userId) {
        logger.info("GET /notifications/latest-id/{}", userId);
        Optional<Notification> newNotificationOptional = notificationService.getLatestNotificationByUserId(userId);
        return newNotificationOptional.map(notification -> ResponseEntity.ok(notification.getNotificationId())).orElseGet(() -> ResponseEntity.ok(-1L));
    }
}