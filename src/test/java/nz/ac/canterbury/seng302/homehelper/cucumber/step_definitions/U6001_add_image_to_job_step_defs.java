package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.CucumberTestContext;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
    private JobService jobService;
    @Autowired
    private AuthenticationManager authenticationManager;
    private MvcResult mvcResult;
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


    @Before
    public void setupMockMvc() {
        userRepository.deleteAll();

        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(anyLong(), anyLong())).thenReturn(true);
    }

    @Given("I am logged in as a user with a renovation")
    public void i_am_logged_in_as_a_user_with_renovation() throws Exception {
        userRepository.deleteAll();
        SecurityContextHolder.clearContext();
        UserProfile validUser = new UserProfile("John", "Cucumber", "test@gmail.com", "1234Test!");
        this.cucumberTestContext.currentUser = userService.addUser(validUser);
        SecurityContextHolder.getContext().setAuthentication(authenticationManager.authenticate(new UsernamePasswordAuthenticationToken("test@gmail.com", "1234Test!")));

        cucumberTestContext.currentRenovation = new RenovationRecord("Test Renovation", "A renovation description", this.cucumberTestContext.currentUser);
        renovationService.newRenovationRecord(cucumberTestContext.currentRenovation);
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

        mvcResult = mockMvc.perform(multipart("/renovation/" + cucumberTestContext.currentUser.getUid() + "/job/new/" + cucumberTestContext.currentRenovation.getRenovationId())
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

        mvcResult = mockMvc.perform(multipart("/renovation/" + cucumberTestContext.currentUser.getUid() + "/job/new/" + cucumberTestContext.currentRenovation.getRenovationId())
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

        mvcResult = mockMvc.perform(multipart("/renovation/" + cucumberTestContext.currentUser.getUid() + "/job/new/" + cucumberTestContext.currentRenovation.getRenovationId())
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
        mvcResult = mockMvc.perform(multipart("/renovation/" + cucumberTestContext.currentUser.getUid() + "/job/new/" + cucumberTestContext.currentRenovation.getRenovationId())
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

    @Then("an error message tells me {string}")
    public void error_message_for_invalid_image_type(String errorMessage) {
        var modelAndView = mvcResult.getModelAndView();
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
