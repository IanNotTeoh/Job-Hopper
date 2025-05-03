package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.web.servlet.MockMvc;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import org.springframework.security.test.context.support.WithMockUser;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class GlobalModelAttributesIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserService userService;

    @Autowired
    private RenovationService renovationService;
    @Autowired
    private RenovationRepository renovationRepository;
    @MockBean
    private JavaMailSender javaMailSender;

    @Test
    void GlobalModelAttributes_getIndexPage_SetLoggedInFalse() throws Exception {
        mockMvc.perform(get("/index")).andExpect(status().isOk()).andExpect(view().name("index"))
                .andExpect(model().attribute("loggedIn",false));
    }
    @Test
    void GlobalModelAttributes_getNotFound_SetLoggedInFalse() throws Exception {
        mockMvc.perform(get("/not-found")).andExpect(status().isOk())
                .andExpect(model().attribute("loggedIn",false));
    }

    @WithMockUser(username = "testemail@example.com", roles = "USER")
    @Test
    void GlobalModelAttributes_getUserProfile_SetLoggedInTrue_AndSigOutButtonPresent() throws Exception {
        UserProfile user = new UserProfile("Test","User","testemail@example" +
                ".com","D:\\Users\\Markus\\Pictures\\Skink02.png","1234Test!");
        userService.addUser(user);
        RenovationRecord record = new RenovationRecord("Kitchen Upgrade", "New cabinets", user);
        renovationRepository.save(record);

        mockMvc.perform(get("/profile/" + user.getUid()))
                .andExpect(status().isOk())
                .andExpect(view().name("userProfile"))
                .andExpect(model().attribute("loggedIn", true))
                .andExpect(model().attribute("userId", user.getUid()))
                .andExpect(model().attribute("navFirstName", user.getFirstName()))
                .andExpect(model().attribute("navProfileImage", userService.getUserProfilePicPath(user))).andExpect(model().attribute("navRenovationRecords",
                        hasItem(
                                hasProperty("name", is("Kitchen Upgrade"))
                        )
                ))
                .andExpect(model().attribute("navRenovationRecords",
                        hasSize(1))) .andExpect(content().string(containsString("Sign Out")));
    };
    @WithMockUser(username = "testemail@example.com", roles = "USER")
    @Test
    void GlobalModelAttributes_getMainPage_SetLoggedInTrue_AndSignOutButtonNotPresent() throws Exception {
        UserProfile user = new UserProfile("Test", "User", "testemail@example.com", "D:\\Users\\Markus\\Pictures\\Skink02.png", "1234Test!");
        userService.addUser(user);
        RenovationRecord record = new RenovationRecord("Kitchen Upgrade", "New cabinets", user);
        renovationRepository.save(record);

        mockMvc.perform(get("/main"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("loggedIn", true))
                .andExpect(model().attribute("userId", user.getUid()))
                .andExpect(model().attribute("navFirstName", user.getFirstName()))
                .andExpect(model().attribute("navProfileImage", userService.getUserProfilePicPath(user)))
                .andExpect(model().attribute("navRenovationRecords", hasSize(1)))
                .andExpect(content().string(not(containsString("Sign Out"))));
    }
    @WithMockUser(username = "testemail@example.com", roles = "USER")
    @Test
    void GlobalModelAttributes_getNewRenovationPage_SetLoggedInTrue_AndSignOutButtonNotPresent() throws Exception {
        UserProfile user = new UserProfile("Test", "User", "testemail@example.com", "D:\\Users\\Markus\\Pictures\\Skink02.png", "1234Test!");
        userService.addUser(user);
        RenovationRecord record = new RenovationRecord("Kitchen Upgrade", "New cabinets", user);
        renovationRepository.save(record);
        mockMvc.perform(get("/renovation/new/" + user.getUid()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("loggedIn", true))
                .andExpect(model().attribute("userId", user.getUid()))
                .andExpect(model().attribute("navFirstName", user.getFirstName()))
                .andExpect(model().attribute("navProfileImage", userService.getUserProfilePicPath(user)))
                .andExpect(model().attribute("navRenovationRecords", hasSize(1)))
                .andExpect(content().string(not(containsString("Sign Out"))));
    }
    @WithMockUser(username = "testemail@example.com", roles = "USER")
    @Test
    void GlobalModelAttributes_getViewAllRenovationPage_SetLoggedInTrue_AndSignOutButtonNotPresent() throws Exception {
        UserProfile user = new UserProfile("Test", "User", "testemail@example.com", "D:\\Users\\Markus\\Pictures\\Skink02.png", "1234Test!");
        userService.addUser(user);
        RenovationRecord record = new RenovationRecord("Kitchen Upgrade", "New cabinets", user);
        renovationRepository.save(record);
        mockMvc.perform(get("/renovation/all/" + user.getUid()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("loggedIn", true))
                .andExpect(model().attribute("userId", user.getUid()))
                .andExpect(model().attribute("navFirstName", user.getFirstName()))
                .andExpect(model().attribute("navProfileImage", userService.getUserProfilePicPath(user)))
                .andExpect(model().attribute("navRenovationRecords", hasSize(1)))
                .andExpect(content().string(not(containsString("Sign Out"))));
    }
    @WithMockUser(username = "testemail@example.com", roles = "USER")
    @Test
    void GlobalModelAttributes_getEditProfile_SetLoggedInTrue_AndSignOutButtonNotPresent() throws Exception {
        UserProfile user = new UserProfile("Test", "User", "testemail@example.com", "D:\\Users\\Markus\\Pictures\\Skink02.png", "1234Test!");
        userService.addUser(user);
        RenovationRecord record = new RenovationRecord("Kitchen Upgrade", "New cabinets", user);
        renovationRepository.save(record);
        mockMvc.perform(get("/profile/" + user.getUid()+"/edit-profile"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("loggedIn", true))
                .andExpect(model().attribute("userId", user.getUid()))
                .andExpect(model().attribute("navFirstName", user.getFirstName()))
                .andExpect(model().attribute("navProfileImage", userService.getUserProfilePicPath(user)))
                .andExpect(model().attribute("navRenovationRecords", hasSize(1)))
                .andExpect(content().string(not(containsString("Sign Out"))));
    }
    @WithMockUser(username = "testemail@example.com", roles = "USER")
    @Test
    void GlobalModelAttributes_getUpdatePassword_SetLoggedInTrue_AndSignOutButtonNotPresent() throws Exception {
        UserProfile user = new UserProfile("Test", "User", "testemail@example.com", "D:\\Users\\Markus\\Pictures\\Skink02.png", "1234Test!");
        userService.addUser(user);
        RenovationRecord record = new RenovationRecord("Kitchen Upgrade", "New cabinets", user);
        renovationRepository.save(record);
        mockMvc.perform(get("/profile/edit-profile/update-password/" + user.getUid()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("loggedIn", true))
                .andExpect(model().attribute("userId", user.getUid()))
                .andExpect(model().attribute("navFirstName", user.getFirstName()))
                .andExpect(model().attribute("navProfileImage", userService.getUserProfilePicPath(user)))
                .andExpect(model().attribute("navRenovationRecords", hasSize(1)))
                .andExpect(content().string(not(containsString("Sign Out"))));
    }

    @WithMockUser(username = "testemail@example.com", roles = "USER")
    @Test
    void GlobalModelAttributes_getViewRenovationRecord_SetLoggedInTrue_AndSignOutButtonNotPresent() throws Exception {
        UserProfile user = new UserProfile("Test", "User", "testemail@example.com", "D:\\Users\\Markus\\Pictures\\Skink02.png", "1234Test!");
        user = userService.addUser(user);
        RenovationRecord record = new RenovationRecord("Kitchen Upgrade", "New cabinets", user);
        renovationRepository.save(record);

        mockMvc.perform(get("/renovation/" + user.getUid() + "/view/" + record.getRenovationId()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("loggedIn", true))
                .andExpect(model().attribute("userId", user.getUid().intValue()))
                .andExpect(model().attribute("navFirstName", user.getFirstName()))
                .andExpect(model().attribute("navProfileImage", userService.getUserProfilePicPath(user)))
                .andExpect(model().attribute("navRenovationRecords", hasSize(1)))
                .andExpect(content().string(not(containsString("Sign Out"))));
    }



}


