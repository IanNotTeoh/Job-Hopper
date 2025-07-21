package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationJobController;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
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
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RenovationJobControllerPostJobIntegrationTest {
    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Grey rat", "Lucy", "lucygreyrat@gmail.com", validUserPassword);
    private final RenovationRecord renovationRecord = new RenovationRecord("Name", "Description", validUser);
    private final Job testJob = new Job("test job", "desc", null, renovationRecord);
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RenovationJobController renovationJobController;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private JobService jobService;
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private JobRepository jobRepository;

    @BeforeEach
    void resetRepository() {
        userRepository.deleteAll();
        jobRepository.deleteAll();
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

    @Test
    void testSubmitPostJobForm_WithValidInput_ConfirmationPopup() throws Exception {
        //        TODO: IMPLEMENT FUNCTIONALITY
//        throw new io.cucumber.java.PendingException("Step not implemented yet");
//        saveUser();
//        renovationService.newRenovationRecord(renovationRecord);
//        Room room = new Room("cocina", renovationRecord);
//        renovationRecord.setRoomsList(List.of(room));
//        renovationService.updateRenovationRecord(renovationRecord);
//
//        mockMvc.perform(post("/renovation/{id}/job/{jobId}", validUser.getUid(), renovationRecord.getRenovationId())
//                        .param("jobName", "limpiar")
//                        .param("jobDescription", "Limpiar cocina")
//                        .param("jobDate", "03/09/2025"))
//                .andExpect(status().is3xxRedirection())
//                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/view/" + renovationRecord.getRenovationId()));
    }

    @Test
    void testSubmitPostConfirmation_WithValidInput_ConfirmationPopup() throws Exception {
//        TODO: IMPLEMENT FUNCTIONALITY
//        throw new io.cucumber.java.PendingException("Step not implemented yet");
//        saveUser();
//        renovationService.newRenovationRecord(renovationRecord);
//        Room room = new Room("cocina", renovationRecord);
//        renovationRecord.setRoomsList(List.of(room));
//        renovationService.updateRenovationRecord(renovationRecord);
//
//        mockMvc.perform(post("/renovation/{id}/job/{jobId}", validUser.getUid(), renovationRecord.getRenovationId())
//                        .param("jobName", "limpiar")
//                        .param("jobDescription", "Limpiar cocina")
//                        .param("jobDate", "03/09/2025"))
//                .andExpect(status().is3xxRedirection())
//                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/view/" + renovationRecord.getRenovationId()));
    }

    @Test
    void testSubmitPostJobForm_WithInvalidInput_FormErrors() throws Exception {
        saveUser();
        renovationService.newRenovationRecord(renovationRecord);
        Room room = new Room("cocina", renovationRecord);
        renovationRecord.setRoomsList(List.of(room));
        renovationService.updateRenovationRecord(renovationRecord);
        mockMvc.perform(post("/renovation/{id}/job/new/{recordId}", validUser.getUid(), renovationRecord.getRenovationId())
                        .param("jobName", "")
                        .param("jobDescription", "Limpiar cocina")
                        .param("jobDate", "03/09/2025"))
                .andExpect(view().name("addJob"))
                .andExpect(model().attributeExists(JOB_NAME_ERROR_ATTRIBUTE));
    }

    @Test
    void testSubmitPostJobForm_WithInvalidNumberOfPeople_ReturnsFormWithErrors() throws Exception {
        saveUser();
        LocalDate today = LocalDate.now();
        renovationService.newRenovationRecord(renovationRecord);
        Room room = new Room("cocina", renovationRecord);
        renovationRecord.setRoomsList(List.of(room));
        renovationService.updateRenovationRecord(renovationRecord);
        mockMvc.perform(post("/renovation/{id}/job/new/{recordId}", validUser.getUid(), renovationRecord.getRenovationId())
                        .param("jobName", "H".repeat(56))
                        .param("jobDescription", "Limpiar cocina")
                        .param("jobDate", today.plusDays(1).toString()))
                .andExpect(view().name("addJob"))
                .andExpect(model().attributeExists(JOB_NAME_ERROR_ATTRIBUTE));
    }

    @Test
    void testSubmitPostJobForm_WithInvalidPointValueReturnsFormWithErrors() throws Exception {
        saveUser();
        LocalDate today = LocalDate.now();
        renovationService.newRenovationRecord(renovationRecord);
        Room room = new Room("cocina", renovationRecord);
        renovationRecord.setRoomsList(List.of(room));
        renovationService.updateRenovationRecord(renovationRecord);
        mockMvc.perform(post("/renovation/{id}/job/new/{recordId}", validUser.getUid(), renovationRecord.getRenovationId())
                        .param("jobName", "H".repeat(56))
                        .param("jobDescription", "Limpiar cocina")
                        .param("jobDate", today.plusDays(1).toString()))
                .andExpect(view().name("addJob"))
                .andExpect(model().attributeExists(JOB_NAME_ERROR_ATTRIBUTE));
    }

    @Test
    void testSubmitPostJobForm_ValidLocation_LocationIsAddedToDatabase() throws Exception {
        saveUser();
        renovationService.newRenovationRecord(renovationRecord);
        mockMvc.perform(post("/renovation/{id}/job/new/{recordId}", validUser.getUid(), renovationRecord.getRenovationId())
                        .param("jobName", "Job 3")
                        .param("jobDescription", "Description")
                        .param("city", "testCity")
                        .param("suburb", "testSuburb")
                        .param("jobDate", "03/09/2025"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/view/" + renovationRecord.getRenovationId()));
        Optional<Job> testJob = jobService.getJobByJobNameAndRenovationId("Job 3", renovationRecord.getRenovationId());
        Assertions.assertNotNull(testJob);
        Location location = testJob.get().getLocation();
        Assertions.assertEquals("testCity", location.getCity());
        Assertions.assertEquals("testSuburb", location.getSuburb());
    }

    @Test
    void testSubmitPostJobForm_EmptyCityInput_ReturnsError() throws Exception {
        saveUser();
        renovationService.newRenovationRecord(renovationRecord);
        mockMvc.perform(post("/renovation/{id}/job/new/{recordId}", validUser.getUid(), renovationRecord.getRenovationId())
                        .param("jobName", "Job 5")
                        .param("jobDescription", "Description")
                        .param("city", "")
                        .param("suburb", "testSuburb")
                        .param("jobDate", "03/09/2025"))
                .andExpect(status().isOk())
                .andExpect(view().name("addJob"))
                .andExpect(model().attribute(CITY_ERROR_ATTRIBUTE, CITY_EMPTY));
        Optional<Job> testJob = jobService.getJobByJobNameAndRenovationId("Job 5", renovationRecord.getRenovationId());
        Assertions.assertFalse(testJob.isPresent());
    }

    @Test
    void testSubmitPostJobForm_EmptyLocationFields_ReturnsError() throws Exception {
        saveUser();
        renovationService.newRenovationRecord(renovationRecord);
        mockMvc.perform(post("/renovation/{id}/job/new/{recordId}", validUser.getUid(), renovationRecord.getRenovationId())
                        .param("jobName", "Job 5")
                        .param("jobDescription", "Description")
                        .param("city", "")
                        .param("suburb", "testSuburb")
                        .param("jobDate", "03/09/2025"))
                .andExpect(status().isOk())
                .andExpect(view().name("addJob"))
                .andExpect(model().attribute(CITY_ERROR_ATTRIBUTE, CITY_EMPTY));
        Optional<Job> testJob = jobService.getJobByJobNameAndRenovationId("Job 5", renovationRecord.getRenovationId());
        Assertions.assertFalse(testJob.isPresent());
    }

    @Test
    void testSubmitPostJobForm_InvalidCityInput_ReturnsError() throws Exception {
        saveUser();
        renovationService.newRenovationRecord(renovationRecord);
        mockMvc.perform(post("/renovation/{id}/job/new/{recordId}", validUser.getUid(), renovationRecord.getRenovationId())
                        .param("jobName", "Job 5000")
                        .param("jobDescription", "Description")
                        .param("city", "!!!!")
                        .param("suburb", "testSuburb")
                        .param("jobDate", "03/09/2025"))
                .andExpect(status().isOk())
                .andExpect(view().name("addJob"))
                .andExpect(model().attribute(CITY_ERROR_ATTRIBUTE, INVALID_CITY_NAME));
        Optional<Job> testJob = jobService.getJobByJobNameAndRenovationId("Job 5000", renovationRecord.getRenovationId());
        Assertions.assertFalse(testJob.isPresent());
    }

    @Test
    void testSubmitPostJobForm_InvalidSuburbInput_ReturnsError() throws Exception {
        saveUser();
        renovationService.newRenovationRecord(renovationRecord);
        mockMvc.perform(post("/renovation/{id}/job/new/{recordId}", validUser.getUid(), renovationRecord.getRenovationId())
                        .param("jobName", "Job 7")
                        .param("jobDescription", "Description 2")
                        .param("city", "testCity")
                        .param("suburb", "oh no!")
                        .param("jobDate", "03/09/2025"))
                .andExpect(status().isOk())
                .andExpect(view().name("addJob"))
                .andExpect(model().attribute(SUBURB_ERROR_ATTRIBUTE, INVALID_SUBURB_NAME));
        Optional<Job> testJob = jobService.getJobByJobNameAndRenovationId("Job 7", renovationRecord.getRenovationId());
        Assertions.assertFalse(testJob.isPresent());
    }

    @Test
    void testOpenPostJobForm_JobHasLocation_LocationFieldsPrepopulated() throws Exception {
        saveUser();
        Location testLocation = new Location("testAddress", "testSuburb", "testCity", "testPost", "testCountry");
        renovationRecord.setLocation(testLocation);
        renovationService.newRenovationRecord(renovationRecord);
        mockMvc.perform(get("/renovation/{id}/job/new/{recordId}",
                        validUser.getUid(), renovationRecord.getRenovationId()))
                .andExpect(status().isOk())
                .andExpect(view().name("addJob"))
                .andExpect(model().attribute("suburb", "testSuburb"))
                .andExpect(model().attribute("city", "testCity"));
    }
}