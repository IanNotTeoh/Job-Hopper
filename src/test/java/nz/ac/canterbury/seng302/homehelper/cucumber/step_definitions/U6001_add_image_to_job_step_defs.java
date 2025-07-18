package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class U6001_add_image_to_job_step_defs {
    public static final String CURRENT_DIR = new File(System.getProperty("user.dir")).getAbsolutePath();
    private final byte[] lessThanFiveMb = new byte[1];
    private final byte[] largerThanFiveMb = new byte[5 * 1024 * 1024];
    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private UserService userService;
    @Autowired
    private RoomRepository roomRepository;
    @Autowired
    private JobService jobService;
    @Autowired
    private AuthenticationManager authenticationManager;
    private String jobName;
    private String jobDescription;
    private String dueDate;
    private MockMvc mockMvc;
    @Value("${app.job-image-path-directory}")
    private String jobImagePathDirectory;
    @Value("${app.image-path-directory}")
    private String imagePathDirectory;
    @Autowired
    private SessionValidator sessionValidator;
    @Autowired
    private CucumberTestContext cucumberTestContext;
    private String ROOM_1 = "room1";
    private String ROOM_2 = "room2";
    private Job createdJob;
    private MvcResult editPage;
    private List<String> jobEditImagesAttr;
    String currentDir = new File(System.getProperty("user.dir")).getAbsolutePath();


    @Before
    public void setupMockMvc() {
        userRepository.deleteAll();

        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(anyLong(), anyLong())).thenReturn(true);
    }

    @Given("I have already created a job that includes 2 uploaded images")
    public void  i_have_already_created_a_job_that_includes_2_uploaded_images () throws ParseException, IOException {
        RenovationRecord savedRenovation = renovationService.newRenovationRecord(cucumberTestContext.currentRenovation);

        Room room1 = roomRepository.save(new Room(ROOM_1, savedRenovation));
        Room room2 = roomRepository.save(new Room(ROOM_2, savedRenovation));

        savedRenovation.setRoomsList(List.of(room1, room2));
        renovationService.updateRenovationRecord(savedRenovation);

        LocalDate futureDate = LocalDate.now().plusDays(5);
        dueDate = futureDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        Path imagePath1 = Paths.get(currentDir, imagePathDirectory, jobImagePathDirectory, "image1.png");
        Path imagePath2 = Paths.get(currentDir, imagePathDirectory, jobImagePathDirectory, "image2.png");
        Files.createDirectories(imagePath1.getParent());
        Files.write(imagePath1, "dummy image content".getBytes());
        Files.write(imagePath2, "dummy image content".getBytes());
        jobEditImagesAttr =List.of(imagePath1.toString(),
                imagePath2.toString());

        createdJob = jobService.createJobWithImages("job1", "this is a job",
                List.of(), dueDate, savedRenovation,jobEditImagesAttr);

    }

    @Given("I have already created a job that includes 3 uploaded images")
    public void i_have_already_created_a_job_that_includes_3_uploaded_images () throws ParseException, IOException {
        RenovationRecord savedRenovation = renovationService.newRenovationRecord(cucumberTestContext.currentRenovation);

        Room room1 = roomRepository.save(new Room(ROOM_1, savedRenovation));
        Room room2 = roomRepository.save(new Room(ROOM_2, savedRenovation));

        savedRenovation.setRoomsList(List.of(room1, room2));
        renovationService.updateRenovationRecord(savedRenovation);

        LocalDate futureDate = LocalDate.now().plusDays(5);
        dueDate = futureDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        Path imagePath1 = Paths.get(currentDir, imagePathDirectory, jobImagePathDirectory, "image1.png");
        Path imagePath2 = Paths.get(currentDir, imagePathDirectory, jobImagePathDirectory, "image2.png");
        Path imagePath3 = Paths.get(currentDir, imagePathDirectory,
                jobImagePathDirectory, "image3.png");
        Files.createDirectories(imagePath1.getParent());
        Files.write(imagePath1, "dummy image content".getBytes());
        Files.write(imagePath2, "dummy image content".getBytes());
        Files.write(imagePath3, "dummy image content".getBytes());
        createdJob = jobService.createJobWithImages("job1", "this is a job",
                List.of(), dueDate, savedRenovation,
                List.of(imagePath1.toString(), imagePath2.toString(),
                        imagePath3.toString()));
    }


    @When ("I navigate to the edit job page for that job")
    public void i_navigate_to_the_edit_job_page_for_that_job() throws Exception {

        editPage = mockMvc.perform(get("/renovation/{id}/job/edit" +
                                "/{recordId}/{jobId}",
                        cucumberTestContext.currentUser.getUid(), cucumberTestContext.currentRenovation.getRenovationId(),
                        createdJob.getJobId()))
                .andExpect(status().isOk())
                .andExpect(view().name("editJob.html"))
                .andExpect(model().attribute("jobName", "job1"))
                .andExpect(model().attribute("jobDescription", "this is a job"))
                .andExpect(model().attribute("jobDate", dueDate))
                .andExpect(model().attribute("rooms", Matchers.contains(
                        Matchers.hasProperty("name", is("room1")),
                        Matchers.hasProperty("name", is("room2"))
                )))
                .andReturn();

    }

    @When ("I submit a file that is valid")
    public void i_submit_a_file_that_is_valid() throws Exception {
        MockMultipartFile validFile = new MockMultipartFile(
                "jobImages", "largeImage.png", "image/png", lessThanFiveMb
        );

        CucumberTestContext.mvcResult = mockMvc.perform(multipart("/renovation/" + cucumberTestContext.currentUser.getUid()
                        + "/job/edit/" + cucumberTestContext.currentRenovation.getRenovationId()
                        + "/" + createdJob.getJobId())
                        .file(validFile)
                        .with(csrf())
                        .param("jobName", "Edited Name")
                        .param("jobDescription", "Edited Description")
                        .param("jobDate", dueDate)
                        .param("existingImages","image1.png")
                        .param("existingImages","image2.png")
                        .param("existingImages","image3.png"))
                .andExpect(status().isOk())
                .andReturn();
    }

    @When("I submit a file that is valid to the 2 uploaded images")
    public void I_submit_a_file_that_is_valid_to_the_2_uploaded_images () throws Exception {
        MockMultipartFile validFile = new MockMultipartFile(
                "jobImages", "largeImage.png", "image/png", lessThanFiveMb
        );

        mvcResult = mockMvc.perform(multipart("/renovation/" + cucumberTestContext.currentUser.getUid()
                        + "/job/edit/" + cucumberTestContext.currentRenovation.getRenovationId()
                        + "/" + createdJob.getJobId())
                        .file(validFile)
                        .with(csrf())
                        .param("jobName", "Edited Name")
                        .param("jobDescription", "Edited Description")
                        .param("jobDate", dueDate)
                        .param("existingImages", "image1.png", "image2.png"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
    }
    @Then("No error message is shown")
    public void no_error_message_is_shown() {
        var modelAndView = mvcResult.getModelAndView();
        assertTrue(modelAndView == null || !modelAndView.getModel().containsKey("fileErrorMessage"));
    }
    @Then("The previously uploaded images displayed on the screen")
    public void the_previously_uploaded_images_displayed_on_the_screen() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/get-job-images")
                        .param("jobId", createdJob.getJobId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].filename").value("image1.png"))
                .andExpect(jsonPath("$[0].dataUrl").exists())
                .andExpect(jsonPath("$[1].filename").value("image2.png"))
                .andExpect(jsonPath("$[1].dataUrl").exists())
                .andReturn();

    }
    @When("I submit a file that is larger than 5MB during job editing")
    public void i_submit_large_file_during_edit() throws Exception {
        MockMultipartFile invalidFile = new MockMultipartFile(
                "jobImages", "largeImage.png", "image/png", largerThanFiveMb
        );

        CucumberTestContext.mvcResult = mockMvc.perform(multipart("/renovation/" + cucumberTestContext.currentUser.getUid()
                        + "/job/edit/" + cucumberTestContext.currentRenovation.getRenovationId()
                        + "/" + createdJob.getJobId())
                        .file(invalidFile)
                        .with(csrf())
                        .param("jobName", "Edited Name")
                        .param("jobDescription", "Edited Description")
                        .param("jobDate", dueDate))
                .andExpect(status().isOk())
                .andReturn();
    }

    @When("I submit a file that is not either a png, jpg, or svg during job editing")
    public void i_submit_incorrect_type_file_during_edit() throws Exception {
        MockMultipartFile invalidFile = new MockMultipartFile(
                "jobImages", "largeImage.gif", "image/gif", lessThanFiveMb
        );

        CucumberTestContext.mvcResult = mockMvc.perform(multipart("/renovation/" + cucumberTestContext.currentUser.getUid()
                        + "/job/edit/" + cucumberTestContext.currentRenovation.getRenovationId()
                        + "/" + createdJob.getJobId())
                        .file(invalidFile)
                        .with(csrf())
                        .param("jobName", "Edited Name")
                        .param("jobDescription", "Edited Description")
                        .param("jobDate", dueDate))
                .andExpect(status().isOk())
                .andReturn();
    }

    @When("I try to create a job")
    public void i_create_a_job() {
        this.jobName = "Test Job";
        this.jobDescription = "Test job description";
        this.dueDate = LocalDate.now().plusDays(10).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    @When("I submit a file that is not either a png, jpg, or svg")
    public void i_submit_an_invalid_file() throws Exception {
        MockMultipartFile invalidFile = new MockMultipartFile("jobImages", "pain.gif", "image/gif", lessThanFiveMb);

        cucumberTestContext.mvcResult = mockMvc.perform(multipart("/renovation/" + cucumberTestContext.currentUser.getUid() + "/job/new/" + cucumberTestContext.currentRenovation.getRenovationId())
                        .file(invalidFile)
                        .with(csrf())
                        .param("jobName", jobName)
                        .param("jobDescription", jobDescription)
                        .param("jobDate", dueDate))
                .andExpect(status().isOk())
                .andReturn();
    }

    @When("I submit a file that is larger than 5MB")
    public void i_submit_a_file_that_is_larger_than_5MB() throws Exception {
        MockMultipartFile invalidFile = new MockMultipartFile("jobImages", "pain.gif", "image/gif", largerThanFiveMb);

        cucumberTestContext.mvcResult = mockMvc.perform(multipart("/renovation/" + cucumberTestContext.currentUser.getUid() + "/job/new/" + cucumberTestContext.currentRenovation.getRenovationId())
                        .file(invalidFile)
                        .with(csrf())
                        .param("jobName", jobName)
                        .param("jobDescription", jobDescription)
                        .param("jobDate", dueDate))
                .andExpect(status().isOk())
                .andReturn();
    }

    @When("I submit more than three files")
    public void i_submit_more_than_three_files() throws Exception {
        MockMultipartFile file1 = new MockMultipartFile("jobImages", "img1.png", "image/png", lessThanFiveMb);
        MockMultipartFile file2 = new MockMultipartFile("jobImages", "img2.png", "image/png", lessThanFiveMb);
        MockMultipartFile file3 = new MockMultipartFile("jobImages", "img3.png", "image/png", lessThanFiveMb);
        MockMultipartFile file4 = new MockMultipartFile("jobImages", "img4.png", "image/png", lessThanFiveMb);

        cucumberTestContext.mvcResult = mockMvc.perform(multipart("/renovation/" + cucumberTestContext.currentUser.getUid() + "/job/new/" + cucumberTestContext.currentRenovation.getRenovationId())
                        .file(file1)
                        .file(file2)
                        .file(file3)
                        .file(file4)
                        .with(csrf())
                        .param("jobName", jobName)
                        .param("jobDescription", jobDescription)
                        .param("jobDate", dueDate))
                .andExpect(status().isOk())
                .andReturn();
    }

    @When("I submit a valid number of valid files")
    public void i_submit_valid_files() throws Exception {
        MockMultipartFile file1 = new MockMultipartFile("jobImages", "img1.jpg", "image/jpeg", lessThanFiveMb);
        MockMultipartFile file2 = new MockMultipartFile("jobImages", "img2.png", "image/png", lessThanFiveMb);
        MockMultipartFile file3 = new MockMultipartFile("jobImages", "img3.svg", "image/svg+xml", lessThanFiveMb);
        cucumberTestContext.mvcResult = mockMvc.perform(multipart("/renovation/" + cucumberTestContext.currentUser.getUid() + "/job/new/" + cucumberTestContext.currentRenovation.getRenovationId())
                        .file(file1)
                        .file(file2)
                        .file(file3)
                        .with(csrf())
                        .param("jobName", jobName)
                        .param("jobDescription", jobDescription)
                        .param("jobDate", dueDate))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + cucumberTestContext.currentUser.getUid() + "/view/" + cucumberTestContext.currentRenovation.getRenovationId()))
                .andReturn();
    }

    @Then("an error message for the image tells me {string}")
    public void error_message_for_invalid_image_type(String errorMessage) {
        var modelAndView = cucumberTestContext.mvcResult.getModelAndView();
        assert modelAndView != null;

        String content = modelAndView.getModel().get("fileErrorMessage").toString();
        assertThat(content, containsString(errorMessage));
    }

    @Then("the images is successfully added to the job")
    public void the_images_is_successfully_added_to_the_job() {

        Job fetchedJob = jobService.getJobByJobNameAndRenovationId(jobName, cucumberTestContext.currentRenovation.getRenovationId()).orElse(null);
        assert fetchedJob != null;
        Assertions.assertTrue(!fetchedJob.getImageFilenames().isEmpty() && fetchedJob.getImageFilenames().size() < 4);
        Assertions.assertTrue(Files.exists(Path.of(CURRENT_DIR + imagePathDirectory + jobImagePathDirectory)));
    }

    @Then("the job is not saved")
    public void the_job_is_not_saved() {
        Job fetchedJob = jobService.getJobByJobNameAndRenovationId(jobName, cucumberTestContext.currentRenovation.getRenovationId()).orElse(null);
        Assertions.assertNull(fetchedJob);
    }

    @Then("the job is saved")
    public void the_job_is_saved() {
        Job fetchedJob = jobService.getJobByJobNameAndRenovationId(jobName, cucumberTestContext.currentRenovation.getRenovationId()).orElse(null);
        Assertions.assertNotNull(fetchedJob);
    }

    @After("@job-image")
    public void cleanUpJobImages() throws Exception {
        Job job = jobService.getJobByJobNameAndRenovationId(jobName, cucumberTestContext.currentRenovation.getRenovationId()).orElse(null);
        if (job != null) {
            for (String filename : job.getImageFilenames()) {
                Path filePath = Path.of(filename);
                Files.deleteIfExists(filePath);
            }
        }
    }
}
