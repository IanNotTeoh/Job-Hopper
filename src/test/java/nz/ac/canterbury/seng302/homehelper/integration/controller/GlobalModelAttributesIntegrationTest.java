package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Stream;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional // Reset DB after each test
class GlobalModelAttributesIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private RenovationRepository renovationRepository;

    @MockBean
    private JavaMailSender javaMailSender;

    @Test
    void GlobalModelAttributes_getIndexPage_SetLoggedInFalse() throws Exception {
        mockMvc.perform(get("/index"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("loggedIn", false))
                .andExpect(model().attributeDoesNotExist("userId", "navFirstName", "navProfileImage", "navRenovationRecords"));
    }

    @Test
    void GlobalModelAttributes_getNotFound_SetLoggedInFalse() throws Exception {
        mockMvc.perform(get("/not-found"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("loggedIn", false)).andExpect(model().attributeDoesNotExist("userId", "navFirstName", "navProfileImage", "navRenovationRecords"))
        ;
    }

    @WithMockUser(username = "missinguser@example.com", roles = "USER")
    @Test
    void GlobalModelAttributes_authenticatedUserNotFound_SetsLoggedInFalse() throws Exception {
        mockMvc.perform(get("/index"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("loggedIn", false))
                .andExpect(model().attributeDoesNotExist("userId", "navFirstName", "navProfileImage", "navRenovationRecords"));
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
                .andExpect(model().attribute("navFirstName", user.getFirstName()))
                .andExpect(model().attribute("navProfileImage", userService.getUserProfilePicPath(user)))
                .andExpect(model().attribute("navRenovationRecords", hasItem(hasProperty("name", is("Kitchen Upgrade")))))
                .andExpect(model().attribute("navRenovationRecords", hasSize(1)))
                .andExpect(content().string(containsString("Sign Out")));
    }

    @WithMockUser(username = "testemail@example.com", roles = "USER")
    @Test
    void GlobalModelAttributes_getViewRenovationRecord_SetLoggedInTrue_AndSignOutButtonNotPresent() throws Exception {
        UserProfile user = new UserProfile("Test", "User", "testemail@example.com",
                "D:\\Users\\Markus\\Pictures\\Skink02.png", "1234Test!");
        user = userService.addUser(user);

        RenovationRecord recordTest = new RenovationRecord("Kitchen Upgrade", "New cabinets", user);
        renovationRepository.save(recordTest);

        mockMvc.perform(get("/renovation/" + user.getUid() + "/view/" + recordTest.getRenovationId()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("loggedIn", true))
                .andExpect(model().attribute("userId", user.getUid().intValue())) // ← use int here
                .andExpect(model().attribute("navFirstName", user.getFirstName()))
                .andExpect(model().attribute("navProfileImage", userService.getUserProfilePicPath(user)))
                .andExpect(model().attribute("navRenovationRecords", hasSize(1)))
                .andExpect(content().string(not(containsString("Sign Out"))));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("pageAccessScenarios")
    @WithMockUser(username = "testemail@example.com", roles = "USER")
    void GlobalModelAttributes_getStreamPages_checkNavBarPresence(String view, String url, Boolean shouldItShow) throws Exception {
        UserProfile user = new UserProfile("Test", "User", "testemail@example.com",
                "D:\\Users\\Markus\\Pictures\\Skink02.png", "1234Test!");
        user = userService.addUser(user);
        RenovationRecord recordTest = new RenovationRecord("Kitchen Upgrade", "New cabinets", user);
        renovationRepository.save(recordTest);
        if (!view.equals("View Renovation Record")) {

            mockMvc.perform(get(String.format(url, user.getUid())))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("loggedIn", shouldItShow))
                    .andExpect(model().attribute("navProfileImage", userService.getUserProfilePicPath(user)))
                    .andExpect(model().attribute("userId", user.getUid()))
                    .andExpect(model().attribute("navRenovationRecords", hasSize(1)))
                    .andExpect(model().attribute("navFirstName", user.getFirstName()));
        } else {
            mockMvc.perform(get(String.format(url, user.getUid(), recordTest.getRenovationId())))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("loggedIn", shouldItShow))
                    .andExpect(model().attribute("navProfileImage", userService.getUserProfilePicPath(user)))
                    .andExpect(model().attribute("userId", user.getUid().intValue()))
                    .andExpect(model().attribute("navRenovationRecords", hasSize(1)))
                    .andExpect(model().attribute("navFirstName", user.getFirstName()));
        }
    }


    private static Stream<Arguments> pageAccessScenarios() {
        return Stream.of(
                Arguments.of("Main Page", "/main", true),
                Arguments.of("New Renovation Page", "/renovation/new/%d", true),
                Arguments.of("View All Renovations", "/renovation/all/%d", true),
                Arguments.of("Edit Profile Page", "/profile/%d/edit-profile", true),
                Arguments.of("Update Password Page", "/profile/edit-profile/update-password/%d", true),
                Arguments.of("View Renovation Record", "/renovation/%d/view/%d", true)
        );
    }
}
