package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.controller.NotificationController;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.NotificationsRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static nz.ac.canterbury.seng302.homehelper.entity.Notification.NotificationType.APPLIED;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class NotificationControllerIntegrationTest {

    private static final String USER_EMAIL = "user@example.com";
    private static final String VALID_USER_PASSWORD = "Password123!";

    @Autowired
    MockMvc mockMvc;
    @Autowired
    NotificationsRepository notificationRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    JobRepository jobRepository;
    @Autowired
    JobPostingService jobPostingService;
    @Autowired
    NotificationController notificationController;

    @MockBean
    private JavaMailSender javaMailSender;
    @MockBean
    private UserService userService;

    @Autowired
    private RenovationService renovationService;
    @Autowired
    private JobService jobService;

    private UserProfile user;
    private UserProfile sender;
    private RenovationRecord renovationRecord;
    private Job job;
    private JobPosting jobPosting;

    @BeforeEach
    void setUpTest() {
        notificationRepository.deleteAll();
        jobRepository.deleteAll();
        userRepository.deleteAll();

        user = new UserProfile("Grey rat", "Lucy", USER_EMAIL, VALID_USER_PASSWORD, 50L);
        userRepository.saveAndFlush(user);

        sender = new UserProfile("System", "Bot", "system@example.com", "noop", 0L);
        userRepository.saveAndFlush(sender);

        renovationRecord = new RenovationRecord("Name", "Description", sender);
        renovationService.addRenovationRecord(renovationRecord);

        job = jobService.createJob(
                "test job", "desc", Collections.emptyList(),
                LocalDateTime.now().toString(), renovationRecord
        );
        jobPosting = jobPostingService.createJobPosting(job, 2, 2);

        addNotifications();
    }

    private void addNotifications() {
        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < 4; i++) {
            Notification notification = new Notification(
                    "notification" + i, now, jobPosting, user, sender,APPLIED
            );
            notificationRepository.save(notification);
        }
    }

    @Test
    void anonymousUser_isRedirectedToLogin_numberOfNotificationsSame() throws Exception {
        mockMvc.perform(get("/notifications"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        long unreadForUser = notificationRepository.countUnreadNotificationByUserId(user.getUid());
        assertThat(unreadForUser).isEqualTo(4);
    }

    @Test
    void authenticatedUser_marksAllRead_returnsViewAndModel() throws Exception {
        when(userService.getUserByEmail(eq(USER_EMAIL))).thenReturn(Optional.of(user));

        long before = notificationRepository.countUnreadNotificationByUserId(user.getUid());
        assertThat(before).isEqualTo(4);

        mockMvc.perform(get("/notifications")
                        .with(user(USER_EMAIL).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("notifications"))
                .andExpect(model().attributeExists("notificationCount"))
                .andExpect(model().attribute("notificationCount", 0));

        long after = notificationRepository.countUnreadNotificationByUserId(user.getUid());
        assertThat(after).isZero();
    }
}
