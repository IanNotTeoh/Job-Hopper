package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationRecordController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RenovationRecordControllerSearchPaginateTest {

    private final String validUserPassword = "Password123!";
    private final UserProfile validUser1 = new UserProfile("Grey rat", "Lucy", "lucygreyrat@gmail.com", validUserPassword, BigDecimal.valueOf(50));
    private final UserProfile validUser2 = new UserProfile("Orsted", "", "orsted@gmail.com", validUserPassword, BigDecimal.valueOf(50));


    private MockMvc mockMvc;
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RenovationRecordController renovationRecordController;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private RenovationRepository renovationRepository;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private UserService userService;

    @BeforeEach
    void resetRepository() {
        renovationRepository.deleteAll();
    }

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationRecordController).build();
    }

    private void populateRecords(UserProfile userProfile) {
        for (int i = 1; i <= 25; i++) {
            RenovationRecord renovationRecord = new RenovationRecord("Test Record " + i, "A record", userProfile);
            renovationRepository.save(renovationRecord);
        }
    }

    @Test
    void displaySearchResults_EmptySearch_ShowResults() throws Exception {
        UserProfile savedUserProfile = saveValidUser(validUser1);
        populateRecords(savedUserProfile);

        mockMvc.perform(get("/renovation/search/" + savedUserProfile.getUid())
                        .param("pageNo", "0")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("searchResults"))
                .andExpect(model().attributeExists("renovationRecords"))
                .andExpect(model().attribute("pageNo", 0))
                .andExpect(model().attribute("userId", validUser1.getUid().intValue()))
                .andExpect(model().attribute("searchString", ""))
                .andExpect(model().attribute("hasRenovations", true));
    }

    private UserProfile saveValidUser(UserProfile userToSave) {
        UserProfile savedUser = userService.addUser(userToSave);
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(savedUser.getEmail(), validUserPassword));
        SecurityContextHolder.getContext().setAuthentication(key);
        return savedUser;
    }

    @Test
    void displaySearchWithPagination_EnterSearch_ShowResultsPaginated() throws Exception {
        UserProfile savedUserProfile = saveValidUser(validUser1);
        populateRecords(savedUserProfile);

        mockMvc.perform(get("/renovation/search/" + savedUserProfile.getUid())
                        .param("pageNo", "4")
                        .param("pageSize", "6")
                        .param("searchString", "Record"))
                .andExpect(status().isOk())
                .andExpect(view().name("searchResults"))
                .andExpect(model().attributeExists("renovationRecords"))
                .andExpect(model().attribute("pageNo", 4))
                .andExpect(model().attribute("searchString", "Record"))
                .andExpect(model().attribute("hasRenovations", true));
    }

    @Test
    void displaySearchWithPagination_EnterNoMatchSearch_ShowNoResultsPaginated() throws Exception {
        UserProfile savedUserProfile = saveValidUser(validUser1);
        populateRecords(savedUserProfile);

        mockMvc.perform(get("/renovation/search/" + savedUserProfile.getUid())
                        .param("pageNo", "0")
                        .param("pageSize", "6")
                        .param("searchString", "StringThatd0esn!Mat8chAnyth1ng"))
                .andExpect(status().isOk())
                .andExpect(view().name("searchResults"))
                .andExpect(model().attributeExists("renovationRecords"))
                .andExpect(model().attribute("pageNo", 0))
                .andExpect(model().attribute("searchString", "StringThatd0esn!Mat8chAnyth1ng"))
                .andExpect(model().attribute("hasRenovations", false));
    }

    @Test
    void testPagination_PageOutOfRange_NotFoundPage() throws Exception {
        UserProfile savedUserProfile = saveValidUser(validUser1);
        populateRecords(savedUserProfile);

        mockMvc.perform(get("/renovation/search/" + savedUserProfile.getUid())
                        .param("pageNo", "10")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("notFound"));
    }

    @Test
    void testPagination_InvalidNegativePage_NotFoundPage() throws Exception {
        UserProfile savedUserProfile = saveValidUser(validUser1);
        populateRecords(savedUserProfile);

        mockMvc.perform(get("/renovation/search/" + savedUserProfile.getUid())
                        .param("pageNo", "-1")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("notFound")); // Default/fallback or handled as first page
    }

    @Test
    void testPagination_ZeroResults_showNoResults() throws Exception {
        saveValidUser(validUser1);

        mockMvc.perform(get("/renovation/search/" + validUser1.getUid())
                        .param("pageNo", "0")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("searchResults"))
                .andExpect(model().attribute("hasRenovations", false))
                .andExpect(model().attributeExists("renovationRecords"));
    }

    @Test
    void testPublicRecords_User1HasPublicRecord_User2CanSeeIt() throws Exception {
        UserProfile user1 = saveValidUser(validUser1);
        RenovationRecord publicRecord1 = new RenovationRecord("user 1 public record", "its public", user1);
        publicRecord1.setPublicity(true);
        renovationRepository.save(publicRecord1);

        UserProfile user2 = saveValidUser(validUser2);
        mockMvc.perform(get("/renovation/search/" + user2.getUid())
                        .param("pageNo", "0")
                        .param("pageSize", "6")
                        .param("searchString", "Record"))
                .andExpect(status().isOk())
                .andExpect(view().name("searchResults"))
                .andExpect(model().attributeExists("renovationRecords"))
                .andExpect(model().attribute("pageNo", 0))
                .andExpect(model().attribute("searchString", "Record"))
                .andExpect(model().attribute("hasRenovations", true));
    }

    @Test
    void testPublicRecords_User1HasPrivateRecord_User2CantSeeIt() throws Exception {
        UserProfile user1 = saveValidUser(validUser1);
        RenovationRecord privateRecord1 = new RenovationRecord("user 1 private record", "its private", user1);
        privateRecord1.setPublicity(false);
        renovationRepository.save(privateRecord1);

        UserProfile user2 = saveValidUser(validUser2);
        mockMvc.perform(get("/renovation/search/" + user2.getUid())
                        .param("pageNo", "0")
                        .param("pageSize", "6")
                        .param("searchString", "Record"))
                .andExpect(status().isOk())
                .andExpect(view().name("searchResults"))
                .andExpect(view().name("searchResults"))
                .andExpect(model().attribute("hasRenovations", false))
                .andExpect(model().attributeExists("renovationRecords"));
    }
}
