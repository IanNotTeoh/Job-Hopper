package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationJobController;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RenovationJobControllerNewIntegrationTest {
    private final byte[] lessThanFiveMb = new byte[1];
    private final byte[] largerThanFiveMb = new byte[5 * 1024 * 1024];

    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Grey rat", "Lucy", "lucygreyrat@gmail.com", validUserPassword, BigDecimal.valueOf(50));
    private final RenovationRecord renovationRecord = new RenovationRecord("Name", "Description", validUser);
    String currentDir = new File(System.getProperty("user.dir")).getAbsolutePath();
    private MockMvc mockMvc;
    @Value("${app.job-image-path-directory}")
    private String jobImagePathDirectory;
    @Value("${app.image-path-directory}")
    private String imagePathDirectory;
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

    @BeforeEach
    void resetRepository() {
        userRepository.deleteAll();
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void cleanupAfterTest() throws IOException {
        deleteDirectoryRecursively(Path.of(currentDir + imagePathDirectory + jobImagePathDirectory));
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
    void testAddJob_LoggedIn_ReturnsAddJobPage() throws Exception {
        saveUser();

        renovationService.newRenovationRecord(renovationRecord);

        Room room1 = new Room("room1", renovationRecord);
        Room room2 = new Room("room2", renovationRecord);

        renovationRecord.setRoomsList(List.of(room1, room2));
        renovationService.updateRenovationRecord(renovationRecord);

        mockMvc.perform(get("/renovation/{id}/job/new/{recordId}", validUser.getUid(), renovationRecord.getRenovationId()))
                .andExpect(status().isOk())
                .andExpect(view().name("addJob"))
                .andExpect(model().attribute("name", renovationRecord.getName()))
                .andExpect(model().attribute("description", renovationRecord.getDescription()))
                .andExpect(model().attribute("rooms", Matchers.contains(
                        Matchers.hasProperty("name", is("room1")),
                        Matchers.hasProperty("name", is("room2"))
                )))
                .andExpect(model().attribute("recordId", renovationRecord.getRenovationId()));
    }


    @Test
    void testAddJob_UnownedRecord_ReturnsAddJobPage() throws Exception {
        saveUser();
        UserProfile userNathan = new UserProfile("Nathan", "Surname", "another@example.com", "1234Test!", BigDecimal.valueOf(50));
        userRepository.save(userNathan);
        renovationService.newRenovationRecord(new RenovationRecord("Nathan's Renovation", "Mine!", userNathan));
        RenovationRecord nathansRecord = renovationService.getRenovationRecordByNameAndId("Nathan's Renovation", userNathan.getUid().intValue());

        mockMvc.perform(get("/renovation/{id}/job/new/{recordId}", validUser.getUid(), nathansRecord.getRenovationId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/redirect-all-renovations"));
    }

    @Test
    void testCreateJob_WithValidInput_RedirectsToViewPage() throws Exception {
        saveUser();
        renovationService.newRenovationRecord(renovationRecord);
        Room room = new Room("cocina", renovationRecord);
        renovationRecord.setRoomsList(List.of(room));
        renovationService.updateRenovationRecord(renovationRecord);

        mockMvc.perform(post("/renovation/{id}/job/new/{recordId}", validUser.getUid(), renovationRecord.getRenovationId())
                        .param("jobName", "limpiar")
                        .param("jobDescription", "Limpiar cocina")
                        .param("jobDate", "03/09/2083"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/view/" + renovationRecord.getRenovationId()));
    }

    @Test
    void testCreateJob_WithInvalidInput_ReturnsFormWithErrors() throws Exception {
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
    void testCreateJob_WithInvalidNameLength_ReturnsFormWithErrors() throws Exception {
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
    void TestCreateJob_WithTooManyImages_ReturnsFormWithErrors() throws Exception {
        MockMultipartFile file1 = new MockMultipartFile("jobImages", "img1.png", "image/png", lessThanFiveMb);
        MockMultipartFile file2 = new MockMultipartFile("jobImages", "img2.png", "image/png", lessThanFiveMb);
        MockMultipartFile file3 = new MockMultipartFile("jobImages", "img3.png", "image/png", lessThanFiveMb);
        MockMultipartFile file4 = new MockMultipartFile("jobImages", "img4.png", "image/png", lessThanFiveMb);


        saveUser();
        LocalDate today = LocalDate.now();
        renovationService.newRenovationRecord(renovationRecord);
        mockMvc.perform(multipart("/renovation/{id}/job/new/{recordId}", validUser.getUid(), renovationRecord.getRenovationId())
                        .file(file1)
                        .file(file2)
                        .file(file3)
                        .file(file4)
                        .param("jobName", "Job 1")
                        .param("jobDescription", "Limpiar cocina")
                        .param("jobDate", today.plusDays(1).toString()))
                .andExpect(view().name("addJob"))
                .andExpect(model().attribute(FILE_ERROR_ATTRIBUTE, JOB_IMAGE_COUNT_LIMIT_EXCEEDED));
        Assertions.assertFalse(Files.exists(Path.of(currentDir + imagePathDirectory + jobImagePathDirectory)));
    }

    @Test
    void TestCreateJob_InvalidImageType_ReturnsFormWithErrors() throws Exception {
        MockMultipartFile file1 = new MockMultipartFile("jobImages", "img1.gif", "image/gif", lessThanFiveMb);

        saveUser();
        LocalDate today = LocalDate.now();
        renovationService.newRenovationRecord(renovationRecord);
        mockMvc.perform(multipart("/renovation/{id}/job/new/{recordId}", validUser.getUid(), renovationRecord.getRenovationId())
                        .file(file1)
                        .param("jobName", "Job 1")
                        .param("jobDescription", "Limpiar cocina")
                        .param("jobDate", today.plusDays(1).toString()))
                .andExpect(view().name("addJob"))
                .andExpect(model().attribute(FILE_ERROR_ATTRIBUTE, INVALID_IMAGE_TYPE));
        Assertions.assertFalse(Files.exists(Path.of(currentDir + imagePathDirectory + jobImagePathDirectory)));
    }


    @Test
    void TestCreateJob_ImageTooLarge_ReturnsFormWithErrors() throws Exception {
        MockMultipartFile file1 = new MockMultipartFile("jobImages", "unknown.jpg", "image/jpeg", largerThanFiveMb);

        saveUser();
        LocalDate today = LocalDate.now();
        renovationService.newRenovationRecord(renovationRecord);
        mockMvc.perform(multipart("/renovation/{id}/job/new/{recordId}", validUser.getUid(), renovationRecord.getRenovationId())
                        .file(file1)
                        .param("jobName", "Job 1")
                        .param("jobDescription", "Limpiar cocina")
                        .param("jobDate", today.plusDays(1).toString()))
                .andExpect(view().name("addJob"))
                .andExpect(model().attribute(FILE_ERROR_ATTRIBUTE, INVALID_JOB_IMAGE_SIZE));
        Assertions.assertFalse(Files.exists(Path.of(currentDir + imagePathDirectory + jobImagePathDirectory)));
    }

    @Test
    void TestCreateJob_ValidImages_NoErrorsAdded() throws Exception {
        MockMultipartFile file1 = new MockMultipartFile("jobImages", "img1.jpg", "image/jpeg", lessThanFiveMb);
        MockMultipartFile file2 = new MockMultipartFile("jobImages", "img2.png", "image/png", lessThanFiveMb);
        MockMultipartFile file3 = new MockMultipartFile("jobImages", "img3.svg", "image/svg+xml", lessThanFiveMb);


        saveUser();
        LocalDate futureDate = LocalDate.now().plusDays(1);
        renovationService.newRenovationRecord(renovationRecord);
        mockMvc.perform(multipart("/renovation/{id}/job/new/{recordId}", validUser.getUid(), renovationRecord.getRenovationId())
                        .file(file1)
                        .file(file2)
                        .file(file3)
                        .param("jobName", "Job 1")
                        .param("jobDescription", "Limpiar cocina")
                        .param("jobDate", futureDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/view/" + renovationRecord.getRenovationId()));
        Assertions.assertTrue(Files.exists(Path.of(currentDir + imagePathDirectory + jobImagePathDirectory)));
    }

    @Test
    void TestCreateJob_ValidLocation_JobLocationIsAdded() throws Exception {
        saveUser();
        renovationService.newRenovationRecord(renovationRecord);
        mockMvc.perform(post("/renovation/{id}/job/new/{recordId}", validUser.getUid(), renovationRecord.getRenovationId())
                        .param("jobName", "Job 3")
                        .param("jobDescription", "Description")
                        .param("city", "testCity")
                        .param("suburb", "testSuburb")
                        .param("jobDate", "03/09/2083"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/view/" + renovationRecord.getRenovationId()));
        Optional<Job> testJob = jobService.getJobByJobNameAndRenovationId("Job 3", renovationRecord.getRenovationId());
        Assertions.assertNotNull(testJob);
        Location location = testJob.get().getLocation();
        Assertions.assertEquals("testCity", location.getCity());
        Assertions.assertEquals("testSuburb", location.getSuburb());
    }

    @Test
    void TestCreateJob_EmptyCityInput_ReturnsError() throws Exception {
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
    void TestCreateJob_InvalidCityInput_ReturnsError() throws Exception {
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
    void TestCreateJob_InvalidSuburbInput_ReturnsError() throws Exception {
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
    void TestCreateJob_RenovationLocationPrepopulated() throws Exception {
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

    @Test
    void TestCreateJob_NoLocationEntered_RenovationLocationPrepopulated() throws Exception {
        saveUser();
        Location testLocation = new Location("testAddress", "testSuburb", "testCity", "testPost", "testCountry");
        renovationRecord.setLocation(testLocation);
        renovationService.newRenovationRecord(renovationRecord);
        mockMvc.perform(post("/renovation/{id}/job/new/{recordId}", validUser.getUid(), renovationRecord.getRenovationId())
                        .param("jobName", "JobNoLocation")
                        .param("jobDescription", "Description 2")
                        .param("city", "")
                        .param("suburb", "")
                        .param("jobDate", "03/09/2125"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/view/" + renovationRecord.getRenovationId()));
        Optional<Job> testJob = jobService.getJobByJobNameAndRenovationId("JobNoLocation", renovationRecord.getRenovationId());
        Assertions.assertTrue(testJob.isPresent());
        Location jobLocation = testJob.get().getLocation();
        Location renoLocation = renovationRecord.getLocation();
        Assertions.assertEquals(jobLocation.getCity(), renoLocation.getCity());
        Assertions.assertEquals(jobLocation.getSuburb(), renoLocation.getSuburb());

    }

    /**
     * Deletes each file inside the given directory. Provided by ChatGPT
     *
     * @param dir directory to delete
     * @throws IOException when failing to delete a file.
     */
    private void deleteDirectoryRecursively(Path dir) throws IOException {
        if (Files.exists(dir)) {
            Files.walk(dir)
                    .sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.delete(path);
                        } catch (IOException e) {
                            throw new RuntimeException("Could not delete " + path, e);
                        }
                    });
        }
    }
}