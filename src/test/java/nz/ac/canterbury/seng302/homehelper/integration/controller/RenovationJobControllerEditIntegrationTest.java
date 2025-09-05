package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationJobController;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class RenovationJobControllerEditIntegrationTest {
    public static final String ROOM_1 = "room1";
    public static final String ROOM_2 = "room2";
    private final byte[] lessThanFiveMb = new byte[1];
    private final byte[] largerThanFiveMb = new byte[5 * 1024 * 1024];
    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Grey rat", "Lucy", "lucygreyrat@gmail.com", validUserPassword, BigDecimal.valueOf(50));
    private final RenovationRecord renovationRecord = new RenovationRecord("Name", "Description", validUser);
    private final Job renovationJob = new Job("JobName", "JobDescription", null, renovationRecord);
    private final Location validLocation = new Location(null, "Hongyuan", "The City", null, null);
    String currentDir = new File(System.getProperty("user.dir")).getAbsolutePath();
    private MockMvc mockMvc;
    @Value("${app.job-image-path-directory}")
    private String jobImagePathDirectory;
    @Value("${app.image-path-directory}")
    private String imagePathDirectory;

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
    private JobService jobService;

    @Autowired
    private JobPostingService jobPostingService;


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
    void testEditJob_UserOwnsRecord_ReturnEditPage() throws Exception {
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
    void testEditJob_RecordNotOwnedByUser_RedirectsToAllRenovations() throws Exception {
        saveUser();
        RenovationRecord user1Record = saveRecordForUserWithRooms();
        UserProfile user2 = userRepository.save(new UserProfile("Markus", "Wulfhart", "huntsmarshal2518@sgmr.com", "1234Test!", BigDecimal.valueOf(50)));
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(user2.getEmail(), "1234Test!"));
        String dueDate = "10/11/2101";

        Job user1Job = jobService.createJob(renovationJob.getName(),
                renovationJob.getDescription(), new ArrayList<Room>(), dueDate, user1Record);

        mockMvc.perform(get("/renovation/{id}/job/edit/{recordId}/{jobId}", user2.getUid(), user1Record.getRenovationId(), user1Job.getJobId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/redirect-all-renovations"));
    }

    @Test
    void testEditJob_UserNotLoggedIn_RedirectsToLogin() throws Exception {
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
    void testEditJob_WithValidInput_RedirectsToViewPage() throws Exception {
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
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/job/" + user1Record.getRenovationId()));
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
                .andExpect(view().name("editJob"))
                .andExpect(model().attributeExists("jobNameErrorMessage"));
    }

    @Test
    @Transactional
    void testEditJob_WithImages_MoreThan3Images() throws Exception {
        MockMultipartFile file1 = new MockMultipartFile("jobImages", "img1.jpg", "image/jpeg", lessThanFiveMb);
        MockMultipartFile file2 = new MockMultipartFile("jobImages", "img2.png", "image/png", lessThanFiveMb);
        saveUser();
        RenovationRecord savedRenovation = saveRecordForUserWithRooms();
        LocalDate futureDate = LocalDate.now().plusDays(5);
        String dueDate = futureDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String fullPath1 = Paths.get(currentDir, imagePathDirectory, jobImagePathDirectory, "2_9275863e-a007-4d3d-b407-dfaebf498843.png").toString();
        String fullPath2 = Paths.get(currentDir, imagePathDirectory, jobImagePathDirectory, "2_7b95acc9-89a1-49b1-9b5a-9603cb47beff.png").toString();
        Job job = jobService.createJobWithImages("job1", "this is a job",
                List.of(), dueDate, savedRenovation, new ArrayList<>(List.of(fullPath1, fullPath2)));

        mockMvc.perform(multipart("/renovation/{id}/job/edit/{recordId}/{jobId}",
                        validUser.getUid(), savedRenovation.getRenovationId(), job.getJobId())
                        .file(file1)
                        .file(file2)
                        .param("jobName", "Job 1")
                        .param("jobDescription", "Limpiar cocina")
                        .param("jobDate",
                                futureDate.format(DateTimeFormatter.ofPattern("dd/MM" +
                                        "/yyyy")))
                        .param("existingImages", "2_9275863e-a007-4d3d-b407-dfaetestEditJob_WithImages_bigFile()bf498843.png")
                        .param("existingImages", "2_7b95acc9-89a1-49b1-9b5a" +
                                "-9603cb47beff.png"))
                .andExpect(view().name(
                        "editJob")).andExpect(model().attribute(FILE_ERROR_ATTRIBUTE, JOB_IMAGE_COUNT_LIMIT_EXCEEDED));
    }

    @Test
    @Transactional
    void testEditJob_WithImages_bigFile() throws Exception {
        MockMultipartFile file2 = new MockMultipartFile("jobImages", "img2.png", "image/png", largerThanFiveMb);
        saveUser();
        RenovationRecord savedRenovation = saveRecordForUserWithRooms();
        LocalDate futureDate = LocalDate.now().plusDays(5);
        String dueDate = futureDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String fullPath1 = Paths.get(currentDir, imagePathDirectory, jobImagePathDirectory, "2_9275863e-a007-4d3d-b407-dfaebf498843.png").toString();
        String fullPath2 = Paths.get(currentDir, imagePathDirectory, jobImagePathDirectory, "2_7b95acc9-89a1-49b1-9b5a-9603cb47beff.png").toString();
        Job job = jobService.createJobWithImages("job1", "this is a job",
                List.of(), dueDate, savedRenovation, new ArrayList<>(List.of(fullPath1, fullPath2)));

        mockMvc.perform(multipart("/renovation/{id}/job/edit/{recordId}/{jobId}",
                        validUser.getUid(), savedRenovation.getRenovationId(), job.getJobId())
                        .file(file2)
                        .param("jobName", "Job 1")
                        .param("jobDescription", "Limpiar cocina")
                        .param("jobDate",
                                futureDate.format(DateTimeFormatter.ofPattern("dd/MM" +
                                        "/yyyy")))
                        .param("existingImages", "2_9275863e-a007-4d3d-b407-dfaebf498843.png"))
                .andExpect(view().name(
                        "editJob")).andExpect(model().attribute(FILE_ERROR_ATTRIBUTE, INVALID_JOB_IMAGE_SIZE));
        assertFalse(Files.exists(Path.of(currentDir + imagePathDirectory + jobImagePathDirectory)));
    }

    @Test
    @Transactional
    void testEditJob_WithImages_invalidType() throws Exception {
        MockMultipartFile file2 = new MockMultipartFile("jobImages", "img2.gif"
                , "image/gif", lessThanFiveMb);
        saveUser();
        RenovationRecord savedRenovation = saveRecordForUserWithRooms();
        LocalDate futureDate = LocalDate.now().plusDays(5);
        String dueDate = futureDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String fullPath1 = Paths.get(currentDir, imagePathDirectory, jobImagePathDirectory, "2_9275863e-a007-4d3d-b407-dfaebf498843.png").toString();
        String fullPath2 = Paths.get(currentDir, imagePathDirectory, jobImagePathDirectory, "2_7b95acc9-89a1-49b1-9b5a-9603cb47beff.png").toString();
        Job job = jobService.createJobWithImages("job1", "this is a job",
                List.of(), dueDate, savedRenovation, new ArrayList<>(List.of(fullPath1, fullPath2)));

        mockMvc.perform(multipart("/renovation/{id}/job/edit/{recordId}/{jobId}",
                        validUser.getUid(), savedRenovation.getRenovationId(), job.getJobId())
                        .file(file2)
                        .param("jobName", "Job 1")
                        .param("jobDescription", "Limpiar cocina")
                        .param("jobDate",
                                futureDate.format(DateTimeFormatter.ofPattern("dd/MM" +
                                        "/yyyy")))
                        .param("existingImages", "2_9275863e-a007-4d3d-b407-dfaebf498843.png"))
                .andExpect(view().name(
                        "editJob")).andExpect(model().attribute(FILE_ERROR_ATTRIBUTE, INVALID_IMAGE_TYPE));
        assertFalse(Files.exists(Path.of(currentDir + imagePathDirectory + jobImagePathDirectory)));
    }

    @Test
    @Transactional
    void testEditJob_AddNewImages_RemoveOldImages() throws Exception {
        saveUser();
        RenovationRecord savedRenovation = saveRecordForUserWithRooms();

        MockMultipartFile file1 = new MockMultipartFile("jobImages", "img1.png", "image/png", lessThanFiveMb);
        MockMultipartFile file2 = new MockMultipartFile("jobImages", "img2.png", "image/png", lessThanFiveMb);

        String fullPath1 = Paths.get(currentDir, imagePathDirectory, jobImagePathDirectory, "2_9275863e-a007-4d3d-b407-dfaebf498843.png").toString();
        String fullPath2 = Paths.get(currentDir, imagePathDirectory, jobImagePathDirectory, "2_7b95acc9-89a1-49b1-9b5a-9603cb47beff.png").toString();
        LocalDate futureDate = LocalDate.now().plusDays(5);
        String dueDate = futureDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        Job job = jobService.createJobWithImages("job1", "this is a job",
                List.of(), dueDate, savedRenovation, new ArrayList<>(List.of(fullPath1, fullPath2)));

        mockMvc.perform(multipart("/renovation/{id}/job/edit/{recordId}/{jobId}",
                        validUser.getUid(), savedRenovation.getRenovationId(), job.getJobId())
                        .file(file1)
                        .file(file2)
                        .param("jobName", "Job After Edit")
                        .param("jobDescription", "Updated desc")
                        .param("jobDate", dueDate)
                        .param("existingImages", "2_9275863e-a007-4d3d-b407-dfaebf498843.png")

                )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/job/" + job.getJobId()));

        Optional<Job> updated = jobService.getOneJob(job.getJobId());

        List<String> storedImagePaths = updated.get().getImageFilenames();
        assertEquals(3, storedImagePaths.size());
        System.out.println(storedImagePaths);
        assertTrue(storedImagePaths.stream().anyMatch(p -> p.contains("2_9275863e-a007-4d3d-b407-dfaebf498843.png")));
        assertFalse(storedImagePaths.stream().anyMatch(p -> p.contains(
                "2_7b95acc9-89a1-49b1-9b5a-9603cb47beff.png")));
    }

    @Test
    void testGetJobImages_ReturnsRealImageList_SaveInJob() throws Exception {
        saveUser();
        RenovationRecord savedRenovation = saveRecordForUserWithRooms();
        Path imagePath1 = Paths.get(currentDir, imagePathDirectory, jobImagePathDirectory, "2_img1.png");
        Path imagePath2 = Paths.get(currentDir, imagePathDirectory, jobImagePathDirectory, "2_img2.png");
        Files.createDirectories(imagePath1.getParent());
        Files.write(imagePath1, "dummy1".getBytes());
        Files.write(imagePath2, "dummy2".getBytes());
        LocalDate futureDate = LocalDate.now().plusDays(5);
        String dueDate = futureDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        Job job = jobService.createJobWithImages(
                "job1", "desc", List.of(), dueDate, savedRenovation,
                List.of(imagePath1.toString(), imagePath2.toString())
        );
        mockMvc.perform(MockMvcRequestBuilders.get("/get-job-images")
                        .param("jobId", job.getJobId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].filename").value("2_img1.png"))
                .andExpect(jsonPath("$[0].dataUrl").exists())
                .andExpect(jsonPath("$[1].filename").value("2_img2.png"))
                .andExpect(jsonPath("$[1].dataUrl").exists());
        Files.deleteIfExists(imagePath1);
        Files.deleteIfExists(imagePath2);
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
                        .param("jobDate", "03/09/2083"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/job/" + user1Job.getJobId()));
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
                .andExpect(view().name("editJob"))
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
                .andExpect(view().name("editJob"))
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
                .andExpect(view().name("editJob"))
                .andExpect(model().attribute(SUBURB_ERROR_ATTRIBUTE, INVALID_SUBURB_NAME));
        Optional<Job> testJob = jobService.getJobByJobNameAndRenovationId("Job 7", renovationRecord.getRenovationId());
        Assertions.assertFalse(testJob.isPresent());
    }

    @Test
    void TestEditJob_JobLocationPrepopulated() throws Exception {
        saveUser();
        RenovationRecord user1Record = saveRecordForUserWithRooms();

        Location testLocation = new Location("testAddress", "testSuburb", "testCity", "testPost", "testCountry");
        renovationRecord.setLocation(testLocation);
        renovationService.newRenovationRecord(renovationRecord);
        String dueDate = "10/11/2101";
        Location newValidLocation = new Location("testAddress", "NEWSUBURB", "NEWCITY", "testPost", "testCountry");
        Job user1Job = jobService.createJob(renovationJob.getName(),
                renovationJob.getDescription(), List.of(), dueDate, user1Record);
        user1Job.setLocation(newValidLocation);
        jobService.updateJob(user1Job);

        mockMvc.perform(get("/renovation/{id}/job/edit/{recordId}/{jobId}", validUser.getUid(),
                        user1Record.getRenovationId(), user1Job.getJobId()))
                .andExpect(status().isOk())
                .andExpect(view().name("editJob.html"))
                .andExpect(model().attribute("suburb", "NEWSUBURB"))
                .andExpect(model().attribute("city", "NEWCITY"));
    }

    @Test
    void TestEditJob_NoLocationEntered_RenovationLocationPrepopulated() throws Exception {
        saveUser();
        RenovationRecord user1Record = saveRecordForUserWithRooms();

        Location testLocation = new Location("testAddress", "testSuburb", "testCity", "testPost", "testCountry");
        renovationRecord.setLocation(testLocation);
        renovationService.newRenovationRecord(renovationRecord);
        String dueDate = "10/11/2101";
        Job user1Job = jobService.createJob(renovationJob.getName(),
                renovationJob.getDescription(), List.of(), dueDate, user1Record);
        user1Job.setLocation(validLocation);
        jobService.updateJob(user1Job);

        mockMvc.perform(post("/renovation/{id}/job/edit/{recordId}/{jobId}", validUser.getUid(), user1Record.getRenovationId(), user1Job.getJobId())
                        .param("jobName", "JobNoLocation")
                        .param("jobDescription", "Description 2")
                        .param("city", "")
                        .param("suburb", "")
                        .param("jobDate", "03/1/2125"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/job/" + user1Job.getJobId()));
        Optional<Job> testJob = jobService.getJobByJobNameAndRenovationId("JobNoLocation", renovationRecord.getRenovationId());
        Assertions.assertTrue(testJob.isPresent());

        Location jobLocation = testJob.get().getLocation();
        Location renoLocation = renovationRecord.getLocation();
        Assertions.assertEquals(jobLocation.getCity(), renoLocation.getCity());
        Assertions.assertEquals(jobLocation.getSuburb(), renoLocation.getSuburb());
    }

    @Test
    void TestCannotDeletePostedJobLocation_JobIsPosted_ErrorStopsLocationDeletion() throws Exception {
        saveUser();
        RenovationRecord user1Record = saveRecordForUserWithRooms();

        Location testLocation = new Location("testAddress", "testSuburb", "testCity", "testPost", "testCountry");
        renovationRecord.setLocation(testLocation);
        renovationService.newRenovationRecord(renovationRecord);
        String dueDate = "10/11/2101";
        Job user1Job = jobService.createJob(renovationJob.getName(),
                renovationJob.getDescription(), List.of(), dueDate, user1Record);
        user1Job = jobService.updateJob(user1Job);

        jobPostingService.createJobPosting(user1Job, 1, BigDecimal.ONE);
        mockMvc.perform(post("/renovation/" + validUser.getUid() + "/job/edit/" + renovationRecord.getRenovationId() + "/" + user1Job.getJobId())
                        .param("jobName", user1Job.getName())
                        .param("jobDescription", user1Job.getDescription())
                        .param("jobDate", "01/01/2090"))
                .andExpect(status().isOk())
                .andExpect(model().attribute(EDIT_JOB_GENERIC_ERROR_ATTRIBUTE, JOB_POSTING_NEEDS_LOCATION));
    }
}