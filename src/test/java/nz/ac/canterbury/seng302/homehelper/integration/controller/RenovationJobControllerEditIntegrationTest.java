package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationJobController;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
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
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class RenovationJobControllerEditIntegrationTest {

    public static final String ROOM_1 = "room1";
    public static final String ROOM_2 = "room2";
    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Grey rat", "Lucy", "lucygreyrat@gmail.com", validUserPassword);
    private final RenovationRecord renovationRecord = new RenovationRecord("Name", "Description", validUser);
    private final Job renovationJob = new Job("JobName", "JobDescription", null, renovationRecord);
    private final Location validLocation = new Location(null, "Hongyuan", "The City", null, null);
    private MockMvc mockMvc;
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RenovationJobController renovationJobController;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private RoomRepository roomRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private JobService jobService;


    @BeforeEach
    void resetRepository() {
        SecurityContextHolder.clearContext();
    }

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationJobController).build();
    }

    private void saveUser() {
        // Register a user in the repository
        userRepository.save(validUser);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(validUser.getEmail(), validUserPassword));
    }

    private RenovationRecord saveRecordForUserWithRooms() {
        RenovationRecord savedRenovation = renovationService.newRenovationRecord(renovationRecord);

        Room room1 = roomRepository.save(new Room(ROOM_1, savedRenovation));
        Room room2 = roomRepository.save(new Room(ROOM_2, savedRenovation));

        savedRenovation.setRoomsList(List.of(room1, room2));
        renovationService.updateRenovationRecord(savedRenovation);
        return savedRenovation;
    }

    @Test
    @Transactional
    public void testEditJob_UserOwnsRecord_ReturnEditPage() throws Exception {
        saveUser();
        RenovationRecord savedRenovation = saveRecordForUserWithRooms();

        String dueDate = "10/11/2101";
        Job createdJob = jobService.createJob(renovationJob.getName(),
                renovationJob.getDescription(), renovationService.getRoomsByRenovationId(savedRenovation.getRenovationId()).get(), dueDate, savedRenovation);

        mockMvc.perform(get("/renovation/{id}/job/edit/{recordId}/{jobId}", validUser.getUid(), renovationRecord.getRenovationId(), createdJob.getJobId()))
                .andExpect(status().isOk())
                .andExpect(view().name("editJob.html"))
                .andExpect(model().attribute("jobName", renovationJob.getName()))
                .andExpect(model().attribute("jobDescription", renovationJob.getDescription()))
                .andExpect(model().attribute("rooms", Matchers.contains(
                        Matchers.hasProperty("name", is("room1")),
                        Matchers.hasProperty("name", is("room2"))
                )))
                .andExpect(model().attribute("jobDate", "10/11/2101"));
    }

    @Test
    @Transactional
    public void testEditJob_RecordNotOwnedByUser_RedirectsToAllRenovations() throws Exception {
        saveUser();
        RenovationRecord user1Record = saveRecordForUserWithRooms();
        UserProfile user2 = userRepository.save(new UserProfile("Markus", "Wulfhart", "huntsmarshal2518@sgmr.com", "1234Test!"));
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(user2.getEmail(), "1234Test!"));
        String dueDate = "10/11/2101";

        Job user1Job = jobService.createJob(renovationJob.getName(),
                renovationJob.getDescription(), new ArrayList<Room>(), dueDate, user1Record);

        mockMvc.perform(get("/renovation/{id}/job/edit/{recordId}/{jobId}", user2.getUid(), user1Record.getRenovationId(), user1Job.getJobId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/redirect-all-renovations"));
    }

    @Test
    public void testEditJob_UserNotLoggedIn_RedirectsToLogin() throws Exception {
        saveUser();
        renovationService.newRenovationRecord(renovationRecord);
        SecurityContextHolder.clearContext();

        int someoneElseRecordId = 5;
        String dueDate = "10/11/2101";

        Job createdJob = jobService.createJob(renovationJob.getName(),
                renovationJob.getDescription(), new ArrayList<>(), dueDate, renovationRecord);

        mockMvc.perform(get("/renovation/{id}/job/edit/{recordId}/{jobId}", validUser.getUid(), someoneElseRecordId, createdJob.getJobId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    //POST job WHEN INPUT VALID
    @Test
    @Transactional
    public void testEditJob_WithValidInput_RedirectsToViewPage() throws Exception {
        saveUser();
        RenovationRecord user1Record = saveRecordForUserWithRooms();

        String dueDate = "10/11/2101";

        Job user1Job = jobService.createJob(renovationJob.getName(),
                renovationJob.getDescription(), List.of(), dueDate, user1Record);

        mockMvc.perform(post("/renovation/{id}/job/edit/{recordId}/{jobId}", validUser.getUid(), user1Record.getRenovationId(), user1Job.getJobId())
                        .param("jobName", "Kitchen Overhaul")
                        .param("jobDescription", "Overhauling the Kitchen")
                        .param("jobDate", "03/09/2125"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/view/" + user1Record.getRenovationId()));
    }

    //POST job WHEN INPUT INVALID
    @Test
    @Transactional
    void testEditJob_WithInvalidInput_ReturnsFormWithErrors() throws Exception {
        saveUser();
        RenovationRecord user1Record = saveRecordForUserWithRooms();

        String dueDate = "10/11/2101";

        Job user1Job = jobService.createJob(renovationJob.getName(),
                renovationJob.getDescription(), List.of(), dueDate, user1Record);

        mockMvc.perform(post("/renovation/{id}/job/edit/{recordId}/{jobId}", validUser.getUid(), user1Record.getRenovationId(), user1Job.getJobId())
                        .param("jobName", "")
                        .param("jobDescription", "Overhauling the Kitchen")
                        .param("jobDate", "03/09/2125"))
                .andExpect(view().name("editJob.html"))
                .andExpect(model().attributeExists("jobNameErrorMessage"));
    }

    @Test
    void testEditJobWithLocation_JobHasLocation_ReturnsEditPageWithLocation() throws Exception {
        saveUser();
        RenovationRecord user1Record = saveRecordForUserWithRooms();

        String dueDate = "10/11/2101";

        Job user1Job = jobService.createJob(renovationJob.getName(),
                renovationJob.getDescription(), List.of(), dueDate, user1Record);
        user1Job.setLocation(validLocation);
        user1Job = jobService.updateJob(user1Job);
        mockMvc.perform(get("/renovation/{id}/job/edit/{recordId}/{jobId}", validUser.getUid(), user1Record.getRenovationId(), user1Job.getJobId()))
                .andExpect(status().isOk())
                .andExpect(view().name("editJob.html"))
                .andExpect(model().attribute("jobName", user1Job.getName()))
                .andExpect(model().attribute("city", validLocation.getCity()))
                .andExpect(model().attribute("suburb", validLocation.getSuburb()));
    }

    @Test
    void testEditJobWithLocation_ValidLocation_JobLocationIsAdded() throws Exception {
        saveUser();
        RenovationRecord user1Record = saveRecordForUserWithRooms();

        String dueDate = "10/11/2101";

        Job user1Job = jobService.createJob(renovationJob.getName(),
                renovationJob.getDescription(), List.of(), dueDate, user1Record);
        user1Job.setLocation(validLocation);
        mockMvc.perform(post("/renovation/{id}/job/edit/{recordId}/{jobId}", validUser.getUid(), user1Record.getRenovationId(), user1Job.getJobId())
                        .param("jobName", "Job 4")
                        .param("jobDescription", "Many")
                        .param("city", "testCity")
                        .param("suburb", "testSuburb")
                        .param("jobDate", "03/09/2025"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/view/" + renovationRecord.getRenovationId()));
        Optional<Job> testJob = jobService.getJobByJobNameAndRenovationId("Job 4", renovationRecord.getRenovationId());
        Assertions.assertNotNull(testJob);
        Location location = testJob.get().getLocation();
        Assertions.assertEquals("testCity", location.getCity());
        Assertions.assertEquals("testSuburb", location.getSuburb());
    }

    @Test
    void TestEditJob_EmptyCityInput_ReturnsError() throws Exception {
        saveUser();
        RenovationRecord user1Record = saveRecordForUserWithRooms();

        String dueDate = "10/11/2101";

        Job user1Job = jobService.createJob(renovationJob.getName(),
                renovationJob.getDescription(), List.of(), dueDate, user1Record);
        user1Job.setLocation(validLocation);
        renovationService.newRenovationRecord(renovationRecord);
        mockMvc.perform(post("/renovation/{id}/job/edit/{recordId}/{jobId}", validUser.getUid(), user1Record.getRenovationId(), user1Job.getJobId())
                        .param("jobName", "Job 5")
                        .param("jobDescription", "Description")
                        .param("city", "")
                        .param("suburb", "testSuburb")
                        .param("jobDate", "03/09/2025"))
                .andExpect(status().isOk())
                .andExpect(view().name("editJob.html"))
                .andExpect(model().attribute(CITY_ERROR_ATTRIBUTE, CITY_EMPTY));
        Optional<Job> testJob = jobService.getJobByJobNameAndRenovationId("Job 5", renovationRecord.getRenovationId());
        Assertions.assertFalse(testJob.isPresent());
    }

    @Test
    void TestEditJob_InvalidCityInput_ReturnsError() throws Exception {
        saveUser();
        RenovationRecord user1Record = saveRecordForUserWithRooms();

        String dueDate = "10/11/2101";

        Job user1Job = jobService.createJob(renovationJob.getName(),
                renovationJob.getDescription(), List.of(), dueDate, user1Record);
        user1Job.setLocation(validLocation);
        renovationService.newRenovationRecord(renovationRecord);
        mockMvc.perform(post("/renovation/{id}/job/edit/{recordId}/{jobId}", validUser.getUid(), user1Record.getRenovationId(), user1Job.getJobId())
                        .param("jobName", "Job 5000")
                        .param("jobDescription", "Description")
                        .param("city", "!!!!")
                        .param("suburb", "testSuburb")
                        .param("jobDate", "03/09/2025"))
                .andExpect(status().isOk())
                .andExpect(view().name("editJob.html"))
                .andExpect(model().attribute(CITY_ERROR_ATTRIBUTE, INVALID_CITY_NAME));
        Optional<Job> testJob = jobService.getJobByJobNameAndRenovationId("Job 5000", renovationRecord.getRenovationId());
        Assertions.assertFalse(testJob.isPresent());
    }

    @Test
    void TestEditJob_InvalidSuburbInput_ReturnsError() throws Exception {
        saveUser();
        RenovationRecord user1Record = saveRecordForUserWithRooms();

        String dueDate = "10/11/2101";

        Job user1Job = jobService.createJob(renovationJob.getName(),
                renovationJob.getDescription(), List.of(), dueDate, user1Record);
        user1Job.setLocation(validLocation);
        renovationService.newRenovationRecord(renovationRecord);
        mockMvc.perform(post("/renovation/{id}/job/edit/{recordId}/{jobId}", validUser.getUid(), user1Record.getRenovationId(), user1Job.getJobId())
                        .param("jobName", "Job 7")
                        .param("jobDescription", "Description 2")
                        .param("city", "testCity")
                        .param("suburb", "oh no!")
                        .param("jobDate", "03/09/2025"))
                .andExpect(status().isOk())
                .andExpect(view().name("editJob.html"))
                .andExpect(model().attribute(SUBURB_ERROR_ATTRIBUTE, INVALID_SUBURB_NAME));
        Optional<Job> testJob = jobService.getJobByJobNameAndRenovationId("Job 7", renovationRecord.getRenovationId());
        Assertions.assertFalse(testJob.isPresent());
    }
}