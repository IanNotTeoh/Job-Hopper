package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationJobController;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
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
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RenovationJobControllerPostJobIntegrationTest {
    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Grey rat", "Lucy", "lucygreyrat@gmail.com", validUserPassword, BigDecimal.valueOf(50));
    private final RenovationRecord renovationRecord = new RenovationRecord("Name", "Description", validUser);
    private final Job testJob = new Job("test job", "desc", null, renovationRecord);
    private final UserProfile otherUser = new UserProfile("Greg", "Davies", "greg@taskmaster.com", validUserPassword, BigDecimal.valueOf(50));
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RenovationJobController renovationJobController;
    @Autowired
    private RenovationService renovationService;
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private JobRepository jobRepository;
    @Autowired
    private JobPostingService jobPostingService;
    @Autowired
    private JobPostingRepository jobPostingRepository;
    @Autowired
    private RenovationRepository renovationRepository;
    @Autowired
    private UserService userService;

    @BeforeEach
    void resetRepository() {
        userRepository.deleteAll();
        jobRepository.deleteAll();
        renovationRepository.deleteAll();
        jobPostingRepository.deleteAll();
        SecurityContextHolder.clearContext();
    }

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationJobController).build();
    }

    private void saveUser(UserProfile user) {
        // Register a user in the repository
        userRepository.save(user);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));
    }

    @Test
    void testGetSubmitPostJobForm_UserNotLoggedIn_RedirectedToLoginPage() throws Exception {
        userRepository.save(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        mockMvc.perform(get("/job/post/{userId}/{jobId}", validUser.getUid(), testJob.getJobId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/login"));
    }

    @Test
    void testGetSubmitPostJobForm_JobNotOwnedByUser_RedirectedToLoginPage() throws Exception {
        saveUser(validUser);
        userRepository.save(otherUser);
        renovationRecord.setUserProfile(otherUser);
        renovationService.newRenovationRecord(renovationRecord);
        testJob.setLocation(new Location("default suburb", "default city"));
        jobRepository.save(testJob);
        mockMvc.perform(get("/job/post/{userId}/{jobId}", validUser.getUid(), testJob.getJobId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/"));
    }

    @Test
    void testGetSubmitPostJobForm_JobHasLocation_LocationFormPrefilledAndLocked() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        testJob.setLocation(new Location("default suburb", "default city"));
        jobRepository.save(testJob);
        mockMvc.perform(get("/job/post/{userId}/{jobId}", validUser.getUid(), testJob.getJobId()))
                .andExpect(status().isOk())
                .andExpect(view().name("postJob"))
                .andExpect(model().attribute("editable", false))
                .andExpect(model().attribute("suburb", "default suburb"))
                .andExpect(model().attribute("city", "default city"));
    }

    @Test
    void testSubmitPostJobForm_WithValidInput_ConfirmationPopup() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        String testPoints = "1";
        String testWorkers = "2";

        mockMvc.perform(post("/job/post/{userId}/{jobId}", validUser.getUid(), testJob.getJobId())
                        .param("jobPoints", testPoints)
                        .param("numWorkers", testWorkers)
                        .param("suburb", "Somewhere in Nevada")
                        .param("city", "Nevada Central")
                        .param("jobDate", "31/12/2080"))
                .andExpect(status().isOk())
                .andExpect(view().name("postJob"))
                .andExpect(model().attribute("displayConfirmation", true))
                .andExpect(model().attribute("jobPoints", testPoints))
                .andExpect(model().attribute("numWorkers", testWorkers))
                .andExpect(model().attribute("isPosted", false));
    }

    @Test
    void testSubmitPostConfirmation_WithValidInput_JobIsPosted() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        String testPoints = "3";
        String testWorkers = "5";

        mockMvc.perform(post("/job/post/{userId}/{jobId}/confirm", validUser.getUid(), testJob.getJobId())
                        .param("jobPoints", testPoints)
                        .param("numWorkers", testWorkers)
                        .param("suburb", "Somewhere in Nevada")
                        .param("city", "Nevada Central")
                        .param("jobDate", "31/12/2080"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/job/" + testJob.getJobId()));
        Optional<JobPosting> testJobPosting = jobPostingService.getJobPostingByJobId(testJob.getJobId());
        Assertions.assertNotNull(testJobPosting);
        Assertions.assertEquals(testJobPosting.get().getPointValue(), new BigDecimal(testPoints).setScale(0, RoundingMode.UNNECESSARY));
        Assertions.assertEquals(testJobPosting.get().getRequestedPeople(), Integer.parseInt(testWorkers));
    }

    @Test
    void testSubmitPostJobForm_WithEmptyInput_FormErrors() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        String testPoints = "";
        String testWorkers = "";

        MvcResult mvcResult = mockMvc.perform(post("/job/post/{userId}/{jobId}", validUser.getUid(), testJob.getJobId())
                        .param("jobPoints", testPoints)
                        .param("numWorkers", testWorkers)
                        .param("suburb", "")
                        .param("city", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("postJob"))
                .andExpect(model().attribute("displayConfirmation", false))
                .andExpect(model().attribute("isPosted", false))
                .andReturn();
        Assertions.assertNotNull(mvcResult.getModelAndView().getModel());
        Map<String, Object> modelResult = mvcResult.getModelAndView().getModel();
        Assertions.assertTrue(modelResult.containsKey(CITY_ERROR_ATTRIBUTE) &&
                modelResult.containsKey(JOB_POINTS_ERROR_ATTRIBUTE) &&
                modelResult.containsKey(JOB_NUM_WORKERS_ERROR_ATTRIBUTE));
    }

    @Test
    void testSubmitPostJobForm_WithInvalidNumberOfPeopleValue_ReturnsFormWithErrors() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        String testPoints = "7";
        String testWorkers = "invalid";

        mockMvc.perform(post("/job/post/{userId}/{jobId}", validUser.getUid(), testJob.getJobId())
                        .param("jobPoints", testPoints)
                        .param("numWorkers", testWorkers)
                        .param("suburb", "Somewhere in Nevada")
                        .param("city", "Nevada Central"))
                .andExpect(status().isOk())
                .andExpect(view().name("postJob"))
                .andExpect(model().attribute("displayConfirmation", false))
                .andExpect(model().attribute("isPosted", false))
                .andExpect(model().attribute(JOB_NUM_WORKERS_ERROR_ATTRIBUTE, INVALID_NUM_PEOPLE_FORMAT));
    }

    @Test
    void testSubmitPostJobForm_WithOutOfBoundsNumberOfPeopleValue_ReturnsFormWithErrors() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        String testPoints = "11";
        String testWorkers = "8000";

        mockMvc.perform(post("/job/post/{userId}/{jobId}", validUser.getUid(), testJob.getJobId())
                        .param("jobPoints", testPoints)
                        .param("numWorkers", testWorkers)
                        .param("suburb", "Somewhere in Nevada")
                        .param("city", "Nevada Central"))
                .andExpect(status().isOk())
                .andExpect(view().name("postJob"))
                .andExpect(model().attribute("displayConfirmation", false))
                .andExpect(model().attribute("isPosted", false))
                .andExpect(model().attribute(JOB_NUM_WORKERS_ERROR_ATTRIBUTE, NUM_WORKERS_OUT_OF_BOUNDS));
    }

    @Test
    void testSubmitPostJobForm_WithInvalidPointValueReturnsFormWithErrors() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        String testPoints = "invalid";
        String testWorkers = "13";

        mockMvc.perform(post("/job/post/{userId}/{jobId}", validUser.getUid(), testJob.getJobId())
                        .param("jobPoints", testPoints)
                        .param("numWorkers", testWorkers)
                        .param("suburb", "Somewhere in Nevada")
                        .param("city", "Nevada Central"))
                .andExpect(status().isOk())
                .andExpect(view().name("postJob"))
                .andExpect(model().attribute("displayConfirmation", false))
                .andExpect(model().attribute("isPosted", false))
                .andExpect(model().attribute(JOB_POINTS_ERROR_ATTRIBUTE, INVALID_POINTS_FORMAT));
    }

    @Test
    void testSubmitPostJobForm_WithOutOfBoundsPointValueReturnsFormWithErrors() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        String testPoints = "8002";
        String testWorkers = "17";

        mockMvc.perform(post("/job/post/{userId}/{jobId}", validUser.getUid(), testJob.getJobId())
                        .param("jobPoints", testPoints)
                        .param("numWorkers", testWorkers)
                        .param("suburb", "Somewhere in Nevada")
                        .param("city", "Nevada Central"))
                .andExpect(status().isOk())
                .andExpect(view().name("postJob"))
                .andExpect(model().attribute("displayConfirmation", false))
                .andExpect(model().attribute("isPosted", false))
                .andExpect(model().attribute(JOB_POINTS_ERROR_ATTRIBUTE, POINTS_OUT_OF_BOUNDS));
    }

    @Test
    void testSubmitPostJobForm_ValidLocation_LocationIsAddedToDatabase() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        String testPoints = "2";
        String testWorkers = "23";

        mockMvc.perform(post("/job/post/{userId}/{jobId}/confirm", validUser.getUid(), testJob.getJobId())
                        .param("jobPoints", testPoints)
                        .param("numWorkers", testWorkers)
                        .param("suburb", "Somewhere in Nevada")
                        .param("city", "Nevada Central")
                        .param("jobDate", "31/12/2080"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/job/" + testJob.getJobId()));
        Optional<JobPosting> testJobPosting = jobPostingService.getJobPostingByJobId(testJob.getJobId());
        Assertions.assertTrue(testJobPosting.isPresent());
        Location location = testJobPosting.get().getAssociatedJob().getLocation();
        Assertions.assertEquals("Somewhere in Nevada", location.getSuburb());
        Assertions.assertEquals("Nevada Central", location.getCity());
    }

    @Test
    void testSubmitPostJobForm_EmptyCityInput_ReturnsError() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        String testPoints = "29";
        String testWorkers = "31";

        mockMvc.perform(post("/job/post/{userId}/{jobId}", validUser.getUid(), testJob.getJobId())
                        .param("jobPoints", testPoints)
                        .param("numWorkers", testWorkers)
                        .param("suburb", "Nowhere in Nevada")
                        .param("city", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("postJob"))
                .andExpect(model().attribute("displayConfirmation", false))
                .andExpect(model().attribute("isPosted", false))
                .andExpect(model().attribute(CITY_ERROR_ATTRIBUTE, CITY_EMPTY));
    }

    @Test
    void testSubmitPostJobForm_InvalidCityInput_ReturnsError() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        String testPoints = "37";
        String testWorkers = "41";

        mockMvc.perform(post("/job/post/{userId}/{jobId}", validUser.getUid(), testJob.getJobId())
                        .param("jobPoints", testPoints)
                        .param("numWorkers", testWorkers)
                        .param("suburb", "Nowhere in Nevada")
                        .param("city", "Nexu$ Core"))
                .andExpect(status().isOk())
                .andExpect(view().name("postJob"))
                .andExpect(model().attribute("displayConfirmation", false))
                .andExpect(model().attribute("isPosted", false))
                .andExpect(model().attribute(CITY_ERROR_ATTRIBUTE, INVALID_CITY_NAME));
    }

    @Test
    void testSubmitPostJobForm_InvalidSuburbInput_ReturnsError() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        String testPoints = "43";
        String testWorkers = "47";

        mockMvc.perform(post("/job/post/{userId}/{jobId}", validUser.getUid(), testJob.getJobId())
                        .param("jobPoints", testPoints)
                        .param("numWorkers", testWorkers)
                        .param("suburb", "Bad Suburb!")
                        .param("city", "Nevada North"))
                .andExpect(status().isOk())
                .andExpect(view().name("postJob"))
                .andExpect(model().attribute("displayConfirmation", false))
                .andExpect(model().attribute("isPosted", false))
                .andExpect(model().attribute(SUBURB_ERROR_ATTRIBUTE, INVALID_SUBURB_NAME));
    }

    @Test
    void testDeleteJobPosting_UserDoesNotOwnJob_ReturnsError() throws Exception {
        userRepository.save(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        String testWorkers = "53";

        int jobWorkers = Integer.parseInt(testWorkers.trim());
        jobPostingService.createJobPosting(testJob, jobWorkers, BigDecimal.valueOf(49));

        Optional<JobPosting> presentJobPosting = jobPostingService.getJobPostingByJobId(testJob.getJobId());
        Assertions.assertNotNull(presentJobPosting);

        saveUser(otherUser);

        mockMvc.perform(post("/job/post/delete/{userId}/{jobId}", validUser.getUid(), testJob.getJobId()))
                .andExpect(status().isOk())
                .andExpect(view().name("loggedInError"));
        Optional<JobPosting> deletedJobPosting = jobPostingService.getJobPostingByJobId(testJob.getJobId());
        Assertions.assertTrue(deletedJobPosting.isPresent());
    }

    @Test
    void testDeleteJobPosting_UserNotLoggedIn_ReturnsError() throws Exception {
        userRepository.save(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        String testWorkers = "53";

        int jobWorkers = Integer.parseInt(testWorkers.trim());
        jobPostingService.createJobPosting(testJob, jobWorkers, BigDecimal.valueOf(49));

        Optional<JobPosting> presentJobPosting = jobPostingService.getJobPostingByJobId(testJob.getJobId());
        Assertions.assertNotNull(presentJobPosting);

        mockMvc.perform(post("/job/post/delete/{userId}/{jobId}", validUser.getUid(), testJob.getJobId()))
                .andExpect(status().isOk())
                .andExpect(view().name("loggedInError"));
        Optional<JobPosting> deletedJobPosting = jobPostingService.getJobPostingByJobId(testJob.getJobId());
        Assertions.assertTrue(deletedJobPosting.isPresent());
    }

    @Test
    void testSubmitPostJobForm_WithOutEnoughPoint_ErrorMessageShow() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        String testPoints = "12";
        String testWorkers = "44";

        mockMvc.perform(post("/job/post/{userId}/{jobId}", validUser.getUid(), testJob.getJobId())
                        .param("jobPoints", testPoints)
                        .param("numWorkers", testWorkers)
                        .param("suburb", "Somewhere in Nevada")
                        .param("city", "Nevada Central"))
                .andExpect(status().isOk())
                .andExpect(view().name("postJob"))
                .andExpect(model().attributeExists(JOB_POINTS_ERROR_ATTRIBUTE))
                .andExpect(model().attribute(JOB_POINTS_ERROR_ATTRIBUTE, "You do not have enough points"));
        Assertions.assertEquals(0, userService.getUserById(validUser.getUid()).get().getPoints().compareTo(BigDecimal.valueOf(50)));
    }

    @Test
    void testSubmitPostJobForm_WithOutEnoughPointAndCharacterPoint_ErrorMessageShow() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        String testPoints = "fdsafdsa";
        String testWorkers = "44";

        mockMvc.perform(post("/job/post/{userId}/{jobId}", validUser.getUid(), testJob.getJobId())
                        .param("jobPoints", testPoints)
                        .param("numWorkers", testWorkers)
                        .param("suburb", "Somewhere in Nevada")
                        .param("city", "Nevada Central"))
                .andExpect(status().isOk())
                .andExpect(view().name("postJob"))
                .andExpect(model().attributeExists(JOB_POINTS_ERROR_ATTRIBUTE))
                .andExpect(model().attribute(JOB_POINTS_ERROR_ATTRIBUTE, "Number of points contains invalid characters."));
    }

    @Test
    void testSubmitPostJobForm_WithOutEnoughPointAndCharacterWorker_ErrorMessageShow() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        String testPoints = "33";
        String testWorkers = "fasfadsfdsa";

        mockMvc.perform(post("/job/post/{userId}/{jobId}", validUser.getUid(), testJob.getJobId())
                        .param("jobPoints", testPoints)
                        .param("numWorkers", testWorkers)
                        .param("suburb", "Somewhere in Nevada")
                        .param("city", "Nevada Central"))
                .andExpect(status().isOk())
                .andExpect(view().name("postJob"))
                .andExpect(model().attributeExists(JOB_NUM_WORKERS_ERROR_ATTRIBUTE))
                .andExpect(model().attribute(JOB_NUM_WORKERS_ERROR_ATTRIBUTE, "Number of people must be an integer."));
    }

    @Test
    void testSubmitPostJobForm_WithEnoughPoint_NoErrorMessageShow() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        String testPoints = "12";
        String testWorkers = "2";

        mockMvc.perform(post("/job/post/{userId}/{jobId}/confirm",
                        validUser.getUid(), testJob.getJobId())
                        .param("jobPoints", testPoints)
                        .param("numWorkers", testWorkers)
                        .param("suburb", "Somewhere in Nevada")
                        .param("city", "Nevada Central")
                        .param("jobDate", "31/12/2080").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/job/" + testJob.getJobId()));
        BigDecimal points = userRepository.findById(validUser.getUid()).orElseThrow().getPoints();
        Assertions.assertEquals(0, points.compareTo(new BigDecimal(26)), "User should be deducted 24 points");
    }

    @Test
    void testGetPostJobForm_JobHasFutureDate_DateFormPrefilledAndLocked() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);

        LocalDate futureDate = LocalDate.now().plusDays(10);
        testJob.setDate(futureDate);
        jobRepository.save(testJob);

        mockMvc.perform(get("/job/post/{userId}/{jobId}", validUser.getUid(), testJob.getJobId()))
                .andExpect(status().isOk())
                .andExpect(view().name("postJob"))
                .andExpect(model().attribute("editableDate", false))
                .andExpect(model().attribute("jobDate", futureDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
    }

    @Test
    void testSubmitPostJobForm_DateInputInPast_ReturnsError() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        String testPoints = "37";
        String testWorkers = "41";

        mockMvc.perform(post("/job/post/{userId}/{jobId}", validUser.getUid(), testJob.getJobId())
                        .param("jobPoints", testPoints)
                        .param("numWorkers", testWorkers)
                        .param("jobDate", "02/02/2000"))
                .andExpect(status().isOk())
                .andExpect(view().name("postJob"))
                .andExpect(model().attribute("displayConfirmation", false))
                .andExpect(model().attribute("isPosted", false))
                .andExpect(model().attribute(RENOVATION_JOB_DATE_ERROR_ATTRIBUTE, DATE_IN_PAST_ERROR));
    }

    @Test
    void testSubmitPostJobForm_InvalidDateInput_ReturnsError() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        String testPoints = "37";
        String testWorkers = "41";

        mockMvc.perform(post("/job/post/{userId}/{jobId}", validUser.getUid(), testJob.getJobId())
                        .param("jobPoints", testPoints)
                        .param("numWorkers", testWorkers)
                        .param("jobDate", "02/02"))
                .andExpect(status().isOk())
                .andExpect(view().name("postJob"))
                .andExpect(model().attribute("displayConfirmation", false))
                .andExpect(model().attribute("isPosted", false))
                .andExpect(model().attribute(RENOVATION_JOB_DATE_ERROR_ATTRIBUTE, INVALID_DATE_FORMAT));
    }

    @Test
    void testSubmitPostJobForm_ValidDate_DateIsAddedToDatabase() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        String testPoints = "2";
        String testWorkers = "23";

        mockMvc.perform(post("/job/post/{userId}/{jobId}/confirm", validUser.getUid(), testJob.getJobId())
                        .param("jobPoints", testPoints)
                        .param("numWorkers", testWorkers)
                        .param("suburb", "Somewhere in Nevada")
                        .param("city", "Nevada Central")
                        .param("jobDate", "02/02/2100"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/job/" + testJob.getJobId()));
        Optional<JobPosting> testJobPosting = jobPostingService.getJobPostingByJobId(testJob.getJobId());
        Assertions.assertTrue(testJobPosting.isPresent());
        LocalDate date = testJobPosting.get().getAssociatedJob().getDueDate();
        Assertions.assertEquals("2100-02-02", date.toString());
    }
}