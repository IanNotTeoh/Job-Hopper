package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Theme;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.ThemeRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.stream.Stream;

import static nz.ac.canterbury.seng302.homehelper.utility.ThemeFileNames.DEFAULT_THEME_FILE;
import static nz.ac.canterbury.seng302.homehelper.utility.ThemeFileNames.ROYAL_THEME_FILE;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional // Reset DB after each test
class GlobalModelAttributesIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private RenovationRepository renovationRepository;

    @Autowired
    private ThemeRepository themeRepository;

    @Autowired
    private JobService jobService;

    @MockBean
    private JavaMailSender javaMailSender;

    private static Stream<Arguments> pageAccessScenarios() {
        return Stream.of(
                Arguments.of("Main Page", "/main", true),
                Arguments.of("New Renovation Page", "/renovation/new/%d", true),
                Arguments.of("View All Renovations", "/renovation/all/%d", true),
                Arguments.of("Edit Profile Page", "/profile/%d/edit-profile", true),
                Arguments.of("Update Password Page", "/profile/edit-profile/update-password/%d", true),
                Arguments.of("View Renovation Record", "/renovation/%d/view/%d", true),
                Arguments.of("Edit Renovation Record", "/renovation/%d/edit/%d", true),
                Arguments.of("Shop Page", "/shop/%d", true),
                Arguments.of("Notification Page", "/notifications", true),
                Arguments.of("Job Details Page", "/renovation/%d/job/%d", true),
                Arguments.of("Post Job Page", "/job/post/%d/%d", true)
        );
    }

    private boolean isRenovationPage(String page) {
        return page.equals("View Renovation Record") || page.equals("Edit Renovation Record");
    }

    private boolean isJobPage(String page) {
        return page.equals("Job Details Page") || page.equals("Post Job Page");
    }

    @Test
    void GlobalModelAttributes_getIndexPage_SetLoggedInFalse() throws Exception {
        UserProfile validUser = new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", "Password123!", BigDecimal.valueOf(50));
        userService.addUser(validUser);
        mockMvc.perform(get("/index"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("loggedIn", false))
                .andExpect(model().attributeDoesNotExist("notificationCount"))
                .andExpect(model().attributeDoesNotExist("userId", "navProfileImage", "navRenovationRecords"));

    }

    @Test
    void GlobalModelAttributes_getNotFound_SetLoggedInFalse() throws Exception {
        mockMvc.perform(get("/not-found"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("loggedIn", false))
                .andExpect(model().attributeDoesNotExist("userId", "navProfileImage", "navRenovationRecords"))
        ;
    }

    @WithMockUser(username = "missinguser@example.com", roles = "USER")
    @Test
    void GlobalModelAttributes_authenticatedUserNotFound_SetsLoggedInFalse() throws Exception {
        mockMvc.perform(get("/index"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("loggedIn", false))
                .andExpect(model().attributeDoesNotExist("userId", "navProfileImage", "navRenovationRecords"));
    }

    @WithMockUser(username = "testemail@example.com", roles = "USER")
    @Test
    void GlobalModelAttributes_getUserProfile_SetLoggedInTrue_AndSignOutButtonPresent() throws Exception {
        UserProfile user = new UserProfile("Test", "User", "testemail@example.com",
                "D:\\Users\\Markus\\Pictures\\Skink02.png", "1234Test!");
        userService.addUser(user);

        RenovationRecord recordTest = new RenovationRecord("Kitchen Upgrade", "New cabinets", user);
        renovationRepository.save(recordTest);

        mockMvc.perform(get("/profile/" + user.getUid()))
                .andExpect(status().isOk())
                .andExpect(view().name("userProfile"))
                .andExpect(model().attribute("loggedIn", true))
                .andExpect(model().attribute("userId", user.getUid()))
                .andExpect(model().attribute("navProfileImage", userService.getUserProfilePicPath(user)))
                .andExpect(model().attribute("navRenovationRecords", hasItem(hasProperty("name", is("Kitchen Upgrade")))))
                .andExpect(model().attribute("navRenovationRecords", hasSize(1)))
                .andExpect(model().attribute("notificationCount", 0))
                .andExpect(content().string(containsString("Sign Out")))
                .andExpect(model().attribute("points", user.getPoints().setScale(0, RoundingMode.UNNECESSARY)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("pageAccessScenarios")
    @WithMockUser(username = "testemail@example.com", roles = "USER")
    void GlobalModelAttributes_getStreamPages_checkNavBarPresence(String view, String url, Boolean shouldItShow) throws Exception {
        UserProfile user = new UserProfile("Test", "User", "testemail@example.com",
                "D:\\Users\\Markus\\Pictures\\Skink02.png", "1234Test!");
        user = userService.addUser(user);
        RenovationRecord recordTest = renovationRepository.save(new RenovationRecord("Kitchen Upgrade", "New cabinets", user));
        Job job = jobService.createJob("Test Job", "Description", new ArrayList<>(), "03/09/2083", recordTest);
        if (isRenovationPage(view)) {
            mockMvc.perform(get(String.format(url, user.getUid(), recordTest.getRenovationId())))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("loggedIn", shouldItShow))
                    .andExpect(model().attribute("navProfileImage", userService.getUserProfilePicPath(user)))
                    .andExpect(model().attribute("userId", user.getUid().intValue()))
                    .andExpect(model().attribute("navRenovationRecords", hasSize(1)))
                    .andExpect(model().attribute("points", user.getPoints().setScale(0, RoundingMode.UNNECESSARY)));

        } else if (isJobPage(view)) {
            mockMvc.perform(get(String.format(url, user.getUid(), job.getJobId())))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("loggedIn", shouldItShow))
                    .andExpect(model().attribute("navProfileImage", userService.getUserProfilePicPath(user)))
                    .andExpect(model().attribute("userId", user.getUid()))
                    .andExpect(model().attribute("navRenovationRecords", hasSize(1)))
                    .andExpect(model().attribute("points", user.getPoints().setScale(0, RoundingMode.UNNECESSARY)));
        } else {
            mockMvc.perform(get(String.format(url, user.getUid())))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("loggedIn", shouldItShow))
                    .andExpect(model().attribute("navProfileImage", userService.getUserProfilePicPath(user)))
                    .andExpect(model().attribute("userId", user.getUid()))
                    .andExpect(model().attribute("navRenovationRecords", hasSize(1)))
                    .andExpect(model().attribute("points", user.getPoints().setScale(0, RoundingMode.UNNECESSARY)));
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("pageAccessScenarios")
    @WithMockUser(username = "testemail@example.com", roles = "USER")
    void GlobalModelAttributes_UserUsesDefaultTheme_ActiveThemeAttributeIsPresent(String view, String url, Boolean shouldItShow) throws Exception {
        UserProfile user = new UserProfile("Test", "User", "testemail@example.com",
                "D:\\Users\\Markus\\Pictures\\Skink02.png", "1234Test!");
        user = userService.addUser(user);
        RenovationRecord recordTest = renovationRepository.save(new RenovationRecord("Kitchen Upgrade", "New cabinets", user));
        Job job = jobService.createJob("Test Job", "Description", new ArrayList<>(), "03/09/2083", recordTest);
        if (isRenovationPage(view)) {
            mockMvc.perform(get(String.format(url, user.getUid(), recordTest.getRenovationId())))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("activeTheme", DEFAULT_THEME_FILE));
        } else if (isJobPage(view)) {
            mockMvc.perform(get(String.format(url, user.getUid(), job.getJobId())))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("activeTheme", DEFAULT_THEME_FILE));
        } else {
            mockMvc.perform(get(String.format(url, user.getUid())))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("activeTheme", DEFAULT_THEME_FILE));
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("pageAccessScenarios")
    @WithMockUser(username = "testemail@example.com", roles = "USER")
    void GlobalModelAttributes_UserUsesUniqueTheme_ActiveThemeAttributeIsPresent(String view, String url, Boolean shouldItShow) throws Exception {
        Theme royalTheme = themeRepository.save(new Theme("Royal", 50, "/images/Royal.png", ROYAL_THEME_FILE));
        UserProfile user = new UserProfile("Test", "User", "testemail@example.com",
                "D:\\Users\\Markus\\Pictures\\Skink02.png", "1234Test!");
        user.setActiveTheme(royalTheme);
        user = userService.addUser(user);
        RenovationRecord recordTest = renovationRepository.save(new RenovationRecord("Kitchen Upgrade", "New cabinets", user));
        Job job = jobService.createJob("Test Job", "Description", new ArrayList<>(), "03/09/2083", recordTest);
        if (isRenovationPage(view)) {
            mockMvc.perform(get(String.format(url, user.getUid(), recordTest.getRenovationId())))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("activeTheme", ROYAL_THEME_FILE));
        } else if (isJobPage(view)) {
            mockMvc.perform(get(String.format(url, user.getUid(), job.getJobId())))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("activeTheme", ROYAL_THEME_FILE));
        } else {
            mockMvc.perform(get(String.format(url, user.getUid())))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("activeTheme", ROYAL_THEME_FILE));
        }
    }
}
