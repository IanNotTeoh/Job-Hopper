package nz.ac.canterbury.seng302.homehelper.integration.service;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.Notification;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.NotificationsRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.NotificationService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static nz.ac.canterbury.seng302.homehelper.entity.Notification.NotificationType.APPLIED;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class NotificationServiceTest {

    @Autowired
    private NotificationsRepository notificationsRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JobRepository jobRepository;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private JobService jobService;
    @Autowired
    private JobPostingService jobPostingService;
    @Autowired
    private NotificationService notificationService;
    @MockBean
    private JavaMailSender javaMailSender;

    private UserProfile user;
    private UserProfile sender;
    private JobPosting jobPosting;

    @BeforeEach
    void setUp() {
        notificationsRepository.deleteAll();
        jobRepository.deleteAll();
        userRepository.deleteAll();
        user   = new UserProfile("Grey rat", "Lucy", "user@example.com", "Password123!", 50L);
        sender = new UserProfile("System", "Bot", "system@example.com", "noop", 0L);
        userRepository.saveAndFlush(user);
        userRepository.saveAndFlush(sender);

        RenovationRecord reno = new RenovationRecord("Name", "Description", sender);
        renovationService.addRenovationRecord(reno);

        Job job = jobService.createJob(
                "test job", "desc", Collections.emptyList(),
                LocalDateTime.now().toString(), reno
        );
        jobPosting = jobPostingService.createJobPosting(job, 2, 2);
        seedNotifications(user, sender, jobPosting, 4);
    }


    private void seedNotifications(UserProfile recipient, UserProfile from, JobPosting posting, int count) {
        for (int i = 0; i < count; i++) {
            Notification notification =
                    notificationService.createNotificationObject(posting,recipient,
                            from,"notification"+i,APPLIED);
            notification.setIsRead(false);
            notificationService.saveNotification(notification);
        }

        notificationsRepository.flush();
    }
    @Test
    void testGetAllNotificationsCountByUserId_UserHasFourUnread_CountIsFour() {
        int count = notificationService.getUnreadNotificationCountByUserId(user.getUid());
        assertEquals(4, count);
    }

    @Test
    void testMarkAllNotificationAsRead_UserHasUnread_AllMarkedReadAndCountIsZero() {
        int before = notificationService.getUnreadNotificationCountByUserId(user.getUid());
        assertEquals(4, before);

        notificationService.markAllNotificationAsRead(user.getUid());

        int after = notificationService.getUnreadNotificationCountByUserId(user.getUid());
        assertEquals(0, after);

        List<Notification> all = notificationsRepository.findAllByUserId(user.getUid());
        assertFalse(all.isEmpty());
        assertTrue(all.stream().allMatch(Notification::getIsRead));
    }

    @Test
    void testMarkAllNotificationAsRead_SomeAlreadyRead_AllEndUpRead() {
        List<Notification> list = notificationsRepository.findAllByUserId(user.getUid());
        list.get(0).setIsRead(true);
        list.get(1).setIsRead(true);
        notificationsRepository.saveAll(list);

        int before = notificationService.getUnreadNotificationCountByUserId(user.getUid());
        assertEquals(2, before, "Two should remain unread before marking");

        notificationService.markAllNotificationAsRead(user.getUid());

        int after = notificationService.getUnreadNotificationCountByUserId(user.getUid());
        assertEquals(0, after);

        List<Notification> all = notificationsRepository.findAllByUserId(user.getUid());
        assertTrue(all.stream().allMatch(Notification::getIsRead));
    }

}
