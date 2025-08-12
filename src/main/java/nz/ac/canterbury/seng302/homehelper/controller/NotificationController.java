package nz.ac.canterbury.seng302.homehelper.controller;

import ch.qos.logback.core.model.Model;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.NotificationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Optional;

@Controller
public class NotificationController {

    public static final String REDIRECT_LOGIN = "redirect:/login";
    public static final String UNABLE_TO_OBTAIN_USER_EMAIL = "Unable to obtain user email";
    public static final String ANONYMOUS_USER = "anonymousUser";
    private final NotificationService notificationService;
    private final UserService userService;
    Logger logger = LoggerFactory.getLogger(NotificationController.class);

    @Autowired
    public NotificationController(NotificationService notificationService,
                                  UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    /**
     * Display the notification's page for the user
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

        //todo: remove below loggers
        if (notificationService.getAllNotificationsByUserId(userProfileOptional.get().getUid()).size() > 0) {
            logger.info("\n*****************");
            logger.info("message: " + notificationService.getAllNotificationsByUserId(userProfileOptional.get().getUid()).get(0).getMessage());
            logger.info("date:" + notificationService.getAllNotificationsByUserId(userProfileOptional.get().getUid()).get(0).getDate());
            logger.info("isRead: " + notificationService.getAllNotificationsByUserId(userProfileOptional.get().getUid()).get(0).getRead());
            logger.info("Job Posting Name: " + notificationService.getAllNotificationsByUserId(userProfileOptional.get().getUid()).get(0).getJobPosting().getAssociatedJob().getName());
            logger.info("notified from: " + notificationService.getAllNotificationsByUserId(userProfileOptional.get().getUid()).get(0).getSender().getFirstName());
            logger.info("notified to: " + notificationService.getAllNotificationsByUserId(userProfileOptional.get().getUid()).get(0).getRecipient().getFirstName() + "\n***********************\n");
        }
        if (notificationService.getAllNotificationsByUserId(userProfileOptional.get().getUid()).size() > 1) {
            logger.info("\n*****************");
            logger.info("message: " + notificationService.getAllNotificationsByUserId(userProfileOptional.get().getUid()).get(1).getMessage());
            logger.info("date:" + notificationService.getAllNotificationsByUserId(userProfileOptional.get().getUid()).get(1).getDate());
            logger.info("isRead: " + notificationService.getAllNotificationsByUserId(userProfileOptional.get().getUid()).get(1).getRead());
            logger.info("Job Posting Name: " + notificationService.getAllNotificationsByUserId(userProfileOptional.get().getUid()).get(1).getJobPosting().getAssociatedJob().getName());
            logger.info("notified from: " + notificationService.getAllNotificationsByUserId(userProfileOptional.get().getUid()).get(1).getSender().getFirstName());
            logger.info("notified to: " + notificationService.getAllNotificationsByUserId(userProfileOptional.get().getUid()).get(1).getRecipient().getFirstName() + "\n***********************\n");

        }
        return "notifications";
    }
}