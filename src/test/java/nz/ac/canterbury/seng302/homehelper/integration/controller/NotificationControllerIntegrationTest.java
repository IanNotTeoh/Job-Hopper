package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.NotificationsRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.*;
import nz.ac.canterbury.seng302.homehelper.websockets.JobNotifType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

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

    public static final String NOTIFICATION_COMPONENT = "fragments/jobNotification :: jobNotificationComponent";
    private static final String USER_EMAIL = "user@example.com";
    private static final String VALID_USER_PASSWORD = "Password123!";
    private static final String NOTIFICATION_TITLE = "Placeholder title";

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
    @MockBean
    private JavaMailSender javaMailSender;
    @MockBean
    private UserService userService;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private JobService jobService;
    @Autowired
    private NotificationService notificationService;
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
        SecurityContextHolder.clearContext();

        user = new UserProfile("Grey rat", "Lucy", USER_EMAIL, VALID_USER_PASSWORD, BigDecimal.valueOf(50));
        userRepository.saveAndFlush(user);
        sender = new UserProfile("System", "Bot", "system@example.com", "noop", BigDecimal.ZERO);
        userRepository.saveAndFlush(sender);
        renovationRecord = new RenovationRecord("Name", "Description", sender);
        renovationService.addRenovationRecord(renovationRecord);
        job = jobService.createJob("test job", "desc", Collections.emptyList(), LocalDateTime.now().toString(), renovationRecord);
        jobPosting = jobPostingService.createJobPosting(job, 2, BigDecimal.valueOf(2));
        addNotifications();
    }

    private void addNotifications() {
        for (int i = 0; i < 4; i++) {
            Notification notification =
                    notificationService.createNotificationObject(jobPosting, user,
                            sender, "notification", NOTIFICATION_TITLE, JobNotifType.APPLIED);
            notificationService.saveNotification(notification);
        }
    }

    private void saveUser(UserProfile user) {
        userRepository.save(user);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));
    }

    @Test
    void viewNotifications_userNotLoggedIn_redirectedToLogin() throws Exception {
        mockMvc.perform(get("/notifications"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        long unreadForUser = notificationRepository.countUnreadNotificationByUserId(user.getUid());
        assertThat(unreadForUser).isEqualTo(4);
    }

    @Test
    void authenticatedUser_marksAllRead_returnsViewAndModel() throws Exception {
        when(userService.getUserByEmail(eq(USER_EMAIL))).thenReturn(Optional.of(user));
        saveUser(user);

        long before = notificationRepository.countUnreadNotificationByUserId(user.getUid());
        assertThat(before).isEqualTo(4);

        Long notificationId = notificationService.getAllNotificationsByUserId(user.getUid()).get(0).getNotificationId();
        mockMvc.perform(get("/renovation/{id}/job/{jobId}", user.getUid(), job.getJobId())
                        .with(user(USER_EMAIL).roles("USER"))
                        .param("notificationId", notificationId.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("jobDetails"))
                .andReturn();

        long after = notificationRepository.countUnreadNotificationByUserId(user.getUid());
        assertThat(after).isEqualTo(3);
        assertThat(notificationRepository.findById(notificationId).get().getIsRead()).isTrue();
    }

    @Test
    void testNotificationPage_LoggedIn_ReturnsNotificationPage() throws Exception {
        when(userService.getUserByEmail(eq(USER_EMAIL))).thenReturn(Optional.of(user));
        saveUser(user);
        Notification testNotification = notificationService.getAllNotificationsByUserId(user.getUid()).get(0);

        MvcResult mvcResult = mockMvc.perform(get("/notifications"))
                .andExpect(status().isOk())
                .andExpect(view().name("notifications.html"))
                .andReturn();

        List<Notification> modelNotifications = (List<Notification>) mvcResult.getModelAndView().getModel().get("notificationsToday");
        Assertions.assertFalse(modelNotifications.isEmpty());
        Notification modelNotification = modelNotifications.get(0);

        Assertions.assertEquals(testNotification.getJobPosting().getAssociatedJob().getName(), modelNotification.getJobPosting().getAssociatedJob().getName());
        Assertions.assertEquals(testNotification.getDate().toLocalDate(), modelNotification.getDate().toLocalDate());
        Assertions.assertEquals(testNotification.getMessage(), modelNotification.getMessage());
    }

    @Test
    void testNotificationComponent_LoggedIn_ReturnsNotificationFragment() throws Exception {
        when(userService.getUserByEmail(eq(USER_EMAIL))).thenReturn(Optional.of(user));
        saveUser(user);
        Notification testNotification = notificationService.getAllNotificationsByUserId(user.getUid()).get(0);

        mockMvc.perform(get("/notifications/component/{notificationId}", testNotification.getNotificationId())
                        .with(user(USER_EMAIL).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name(NOTIFICATION_COMPONENT))
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML));
    }

    @Test
    void testGetLatestNotification_NotificationExists_ReturnsNotification() throws Exception {
        when(userService.getUserByEmail(eq(USER_EMAIL))).thenReturn(Optional.of(user));
        notificationRepository.flush();
        Notification testNotification = notificationService.getAllNotificationsByUserId(user.getUid())
                .stream()
                .max(Comparator.comparing(Notification::getNotificationId))
                .orElseThrow();
        mockMvc.perform(get("/notifications/latest-id/{userId}", user.getUid()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string(String.valueOf(testNotification.getNotificationId())));
    }

    @Test
    void testGetLatestNotification_NotificationMissing_ReturnsNotification() throws Exception {
        notificationRepository.deleteAll();

        mockMvc.perform(get("/notifications/latest-id/{userId}", user.getUid()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string("-1"));
    }
}