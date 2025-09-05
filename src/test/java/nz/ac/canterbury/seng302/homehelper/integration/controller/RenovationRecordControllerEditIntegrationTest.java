package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationRecordController;
import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.hamcrest.Matchers;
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
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RenovationRecordControllerEditIntegrationTest {

    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", validUserPassword, BigDecimal.valueOf(50));
    private final RenovationRecord renovationRecord = new RenovationRecord("Name", "Description", validUser);
    private final Location validLocation = new Location("20 Test Drive", "Mockington", "Spring City", "5451", "Republic of Java");
    private MockMvc mockMvc;
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RenovationRecordController renovationRecordController;
    @Autowired
    private RenovationService renovationService;

    public RenovationRecordControllerEditIntegrationTest() {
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
    void testDisplayEditRecord_ValidUser_ReturnsEditRecordPage() throws Exception {
        saveUser();
        Room room1 = new Room("room1", renovationRecord);
        Room room2 = new Room("room2", renovationRecord);
        List<Room> rooms = Arrays.asList(room1, room2);
        renovationRecord.setRoomsList(rooms);
        renovationService.newRenovationRecord(renovationRecord);
        mockMvc.perform(get("/renovation/{id}/edit/{recordId}", validUser.getUid(), renovationRecord.getRenovationId()))
                .andExpect(status().isOk())
                .andExpect(view().name("editRenovation.html"))
                .andExpect(model().attribute("name", renovationRecord.getName()))
                .andExpect(model().attribute("rooms", Matchers.contains(
                        Matchers.hasProperty("name", is("room1")),
                        Matchers.hasProperty("name", is("room2"))
                )))
                .andExpect(model().attribute("description", renovationRecord.getDescription()));
    }

    @Test
    void testEditRecord_EditCreation_RedirectsToView() throws Exception {
        saveUser();
        // Update renovation record
        renovationRecord.setName("Update name");
        renovationRecord.setDescription("Update description");
        renovationRecord.setRoomsList(Arrays.asList(new Room("room1", renovationRecord),
                new Room("room2", renovationRecord)));
        renovationService.newRenovationRecord(renovationRecord);
        // Check parameters are the updated renovation data
        mockMvc.perform(post("/renovation/{id}/edit/{recordId}", validUser.getUid(), renovationRecord.getRenovationId())
                        .param("name", "Update name")
                        .param("description", "Update description")
                        .param("rooms", "room1", "room2"))
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/view/" + renovationRecord.getRenovationId()));
    }

    @Test
    void testDisplayValidRecordWithLocation_ValidUser_ReturnsEditPageWithLocation() throws Exception {
        saveUser();
        renovationRecord.setLocation(validLocation);
        renovationService.newRenovationRecord(renovationRecord);
        mockMvc.perform(get("/renovation/{id}/edit/{recordId}", validUser.getUid(), renovationRecord.getRenovationId()))
                .andExpect(status().isOk())
                .andExpect(view().name("editRenovation.html"))
                .andExpect(model().attribute("name", renovationRecord.getName()))
                .andExpect(model().attribute("streetAddress", validLocation.getStreetAddress()))
                .andExpect(model().attribute("city", validLocation.getCity()))
                .andExpect(model().attribute("suburb", validLocation.getSuburb()))
                .andExpect(model().attribute("postcode", validLocation.getPostcode()))
                .andExpect(model().attribute("country", validLocation.getCountry()));
    }

    @Test
    void addLocationOnEditForm_UserIsLoggedIn_UserLocationIsAdded() throws Exception {
        saveUser();
        renovationRecord.setLocation(validLocation);
        renovationService.newRenovationRecord(renovationRecord);
        mockMvc.perform(post("/renovation/{id}/edit/{recordId}", validUser.getUid(), renovationRecord.getRenovationId())
                        .param("name", "record 1")
                        .param("description", "Complete record 1")
                        .param("rooms", "dining, living room")
                        .param("streetAddress", "testAddress")
                        .param("city", "testCity")
                        .param("suburb", "testSuburb")
                        .param("postcode", "testPostcode")
                        .param("country", "testCountry"))
                .andExpect(status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/renovation/" + validUser.getUid() + "/view/" + renovationRecord.getRenovationId()));
        RenovationRecord testRecord = renovationService.getRenovationRecordByNameAndId("record 1", validUser.getUid().intValue());
        Location location = testRecord.getLocation();
        Assertions.assertEquals("testCity", location.getCity());
        Assertions.assertEquals("testAddress", location.getStreetAddress());
        Assertions.assertEquals("testSuburb", location.getSuburb());
        Assertions.assertEquals("testPostcode", location.getPostcode());
        Assertions.assertEquals("testCountry", location.getCountry());
    }

    @Test
    void SubmitInvalidLocation_UserIsLoggedIn_FormReloads() throws Exception {
        saveUser();
        renovationRecord.setLocation(validLocation);
        renovationService.newRenovationRecord(renovationRecord);
        mockMvc.perform(post("/renovation/{id}/edit/{recordId}", validUser.getUid(), renovationRecord.getRenovationId())
                        .param("name", "record 1")
                        .param("description", "Complete record 1")
                        .param("rooms", "dining, living room")
                        .param("streetAddress", "!")
                        .param("city", "testCity")
                        .param("suburb", "testSuburb")
                        .param("postcode", "testPostcode")
                        .param("country", "testCountry"))
                .andExpect(status().isOk())
                .andExpect(view().name("editRenovation.html"))
                .andExpect(model().attribute("streetAddress", "!"))
                .andExpect(model().attribute("city", "testCity"))
                .andExpect(model().attribute("suburb", "testSuburb"))
                .andExpect(model().attribute("postcode", "testPostcode"))
                .andExpect(model().attribute("country", "testCountry"));
    }
}

