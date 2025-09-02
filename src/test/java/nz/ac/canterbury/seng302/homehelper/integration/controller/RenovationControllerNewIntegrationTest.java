package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationRecordController;
import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class RenovationControllerNewIntegrationTest {

    private static final String VALID_USER_PASSWORD = "Password123!";

    private UserProfile currentUserProfile;
    private MockMvc mockMvc;

    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private RenovationRecordController renovationRecordController;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private AuthenticationManager authenticationManager;

    public RenovationControllerNewIntegrationTest() {
    }

    @BeforeEach
    void setupBeforeEach() {
        if (currentUserProfile != null &&
                currentUserProfile.getEmail() != null &&
                userRepository.findByEmail(currentUserProfile.getEmail()).isPresent()) {
            return;
        }

        String uniqueEmail = "renconnewinttest+" + java.util.UUID.randomUUID() + "@gmail.com";
        currentUserProfile = userService.addUser(new UserProfile("Grey rat", "Lucy", uniqueEmail, VALID_USER_PASSWORD, 50L));
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(currentUserProfile.getEmail(), VALID_USER_PASSWORD));
        SecurityContextHolder.getContext().setAuthentication(key);
    }

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationRecordController).build();
    }

    @Test
    public void testNewRecord_NotLoggedIn_RedirectToLogin() throws Exception {
        SecurityContextHolder.clearContext();
        mockMvc.perform(get("/renovation/new"))
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    public void testNewRecord_LoggedIn_ReturnsNewRecordPage() throws Exception {
        mockMvc.perform(get("/renovation/new"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("new/" + currentUserProfile.getUid()));
    }

    @Test
    public void testDisplayNewRecord_currentUserProfile_ReturnsNewRecordPage() throws Exception {
        mockMvc.perform(get("/renovation/new/" + currentUserProfile.getUid()))
                .andExpect(status().isOk())
                .andExpect(view().name("newRenovation.html"));
    }

    @Test
    public void testSubmitRecord_SuccessfulCreation_RedirectsToView() throws Exception {
        mockMvc.perform(post("/renovation/new/" + currentUserProfile.getUid())
                        .param("name", "Kitchen Renovation")
                        .param("description", "Complete kitchen overhaul")
                        .param("rooms", "kitchen, living room"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + currentUserProfile.getUid() + "/view/1"));
    }

    @Test
    void SubmitLocation_UserIsLoggedIn_UserLocationIsAdded() throws Exception {
        mockMvc.perform(post("/renovation/new/" + currentUserProfile.getUid())
                        .param("name", "record 1")
                        .param("description", "Complete record 1")
                        .param("rooms", "dining, living room")
                        .param("streetAddress", "testAddress")
                        .param("city", "testCity")
                        .param("suburb", "testSuburb")
                        .param("postcode", "testPostcode")
                        .param("country", "testCountry"))
                .andExpect(status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/renovation/" + currentUserProfile.getUid() +
                        "/view/" + renovationService.getRenovationRecord("record 1", Math.toIntExact(currentUserProfile.getUid())).getRenovationId()));
        long uid = currentUserProfile.getUid();
        RenovationRecord record = renovationService.getRenovationRecord("record 1", ((int) uid));
        Location location = record.getLocation();
        Assertions.assertEquals("testCity", location.getCity());
        Assertions.assertEquals("testAddress", location.getStreetAddress());
        Assertions.assertEquals("testSuburb", location.getSuburb());
        Assertions.assertEquals("testPostcode", location.getPostcode());
        Assertions.assertEquals("testCountry", location.getCountry());
    }

    @Test
    void SubmitInvalidLocation_UserIsLoggedIn_UserIsNotRedirected() throws Exception {
        mockMvc.perform(post("/renovation/new/" + currentUserProfile.getUid())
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