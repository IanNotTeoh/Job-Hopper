package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationRecordController;
import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class RenovationControllerNewIntegrationTest {

    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", validUserPassword, BigDecimal.valueOf(50));
    private MockMvc mockMvc;
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RenovationRecordController renovationRecordController;
    @Autowired
    private RenovationService renovationService;

    public RenovationControllerNewIntegrationTest() {
    }

    @BeforeEach
    void resetRepository() {
        userRepository.deleteAll();
        SecurityContextHolder.clearContext();
    }

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationRecordController).build();
    }

    private void saveUser() {
        // Register a user in the repository
        userRepository.save(validUser);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(validUser.getEmail(), validUserPassword));
    }

    @Test
    public void testNewRecord_NotLoggedIn_RedirectToLogin() throws Exception {
        mockMvc.perform(get("/renovation/new"))
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    public void testNewRecord_LoggedIn_ReturnsNewRecordPage() throws Exception {
        saveUser();
        mockMvc.perform(get("/renovation/new"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("new/" + validUser.getUid()));
    }

    @Test
    public void testDisplayNewRecord_ValidUser_ReturnsNewRecordPage() throws Exception {
        saveUser();
        mockMvc.perform(get("/renovation/new/" + validUser.getUid()))
                .andExpect(status().isOk())
                .andExpect(view().name("newRenovation.html"));
    }

    @Test
    public void testSubmitRecord_SuccessfulCreation_RedirectsToView() throws Exception {
        saveUser();
        mockMvc.perform(post("/renovation/new/" + validUser.getUid())
                        .param("name", "Kitchen Renovation")
                        .param("description", "Complete kitchen overhaul")
                        .param("rooms", "kitchen, living room"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/view/1"));
    }

    @Test
    void SubmitLocation_UserIsLoggedIn_UserLocationIsAdded() throws Exception {
        saveUser();
        mockMvc.perform(post("/renovation/new/" + validUser.getUid())
                        .param("name", "record 1")
                        .param("description", "Complete record 1")
                        .param("rooms", "dining, living room")
                        .param("streetAddress", "testAddress")
                        .param("city", "testCity")
                        .param("suburb", "testSuburb")
                        .param("postcode", "testPostcode")
                        .param("country", "testCountry"))
                .andExpect(status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/renovation/" + validUser.getUid() + "/view/1"));
        long uid = validUser.getUid();
        int userId = (int) uid;
        RenovationRecord record = renovationService.getRenovationRecord(
                "record 1", (userId));
        Location location = record.getLocation();
        Assertions.assertEquals("testCity", location.getCity());
        Assertions.assertEquals("testAddress", location.getStreetAddress());
        Assertions.assertEquals("testSuburb", location.getSuburb());
        Assertions.assertEquals("testPostcode", location.getPostcode());
        Assertions.assertEquals("testCountry", location.getCountry());
    }

    @Test
    void SubmitInvalidLocation_UserIsLoggedIn_UserIsNotRedirected() throws Exception {
        saveUser();
        mockMvc.perform(post("/renovation/new/" + validUser.getUid())
                        .param("name", "record 1")
                        .param("description", "Complete record 1")
                        .param("rooms", "dining, living room")
                        .param("city", "testCity")
                        .param("suburb", "testSuburb")
                        .param("postcode", "testPostcode")
                        .param("country", "testCountry"))
                .andExpect(status().isOk());
    }
}