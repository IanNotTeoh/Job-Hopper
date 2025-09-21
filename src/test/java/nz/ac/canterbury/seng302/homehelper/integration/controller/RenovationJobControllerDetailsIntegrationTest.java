package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationJobController;
import nz.ac.canterbury.seng302.homehelper.dto.JobApplicationDTO;
import nz.ac.canterbury.seng302.homehelper.dto.UserDTO;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.availability.ApplicationAvailabilityBean;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static nz.ac.canterbury.seng302.homehelper.controller.RenovationRecordController.ERROR_PAGE_ERROR_MESSAGE;
import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RenovationJobControllerDetailsIntegrationTest {
    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Grey rat", "Lucy",
            "lucygreyrat@gmail.com", validUserPassword, BigDecimal.valueOf(50));
    private final RenovationRecord renovationRecord = new RenovationRecord(
            "Name", "Description", validUser);
    private final Job testJob = new Job("test job", "desc", null, renovationRecord);
    private final UserProfile otherUser = new UserProfile("Greg", "Davies", "greg@taskmaster.com", validUserPassword, BigDecimal.valueOf(50));
    private final UserProfile validUserOwner = new UserProfile("Grey rat",
            "Lucy", "lucygreyrat@gmail.com", "/image/1.png", validUserPassword, BigDecimal.valueOf(50));
    private final RenovationRecord renovationRecordWithApplicants =
            new RenovationRecord("Name", "Description", validUserOwner);
    private final Job testJobWithApplicants = new Job("test job", "desc", null, renovationRecordWithApplicants);
    private final UserProfile validWorker = new UserProfile("Rat", "Bobbina",
            "bobbinarat@gmail.com", validUserPassword, BigDecimal.valueOf(50));
    private MockMvc mockMvc;
    private JobPosting posting;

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
    private RenovationRepository renovationRepository;
    @Autowired
    private JobPostingRepository jobPostingRepository;
    @Autowired
    private JobPostingService jobPostingService;
    @Autowired
    private JobApplicationService jobApplicationService;
    @Autowired
    private JobService jobService;
    @Autowired
    private UserService userService;
    @SpyBean
    private SimpMessagingTemplate simpMessagingTemplate;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private ApplicationAvailabilityBean applicationAvailability;


    @BeforeEach
    void resetRepository() {
        userRepository.deleteAll();
        jobRepository.deleteAll();
        jobPostingRepository.deleteAll();
        renovationRepository.deleteAll();
        SecurityContextHolder.clearContext();
    }

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationJobController).build();
    }

    private void beforeSetupForJobWithWorkers() {
        userRepository.save(validUserOwner);
        userRepository.save(validWorker);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(validUserOwner.getEmail(), validUserOwner.getPassword())
        );

        posting = createJobPostingWithApplicant(validWorker);
    }

    private JobPosting createJobPostingWithApplicant(UserProfile worker) {
        renovationRepository.save(renovationRecordWithApplicants);
        jobRepository.save(testJobWithApplicants);
        posting = new JobPosting();
        posting.setAssociatedJob(testJobWithApplicants);

        posting.setRequestedPeople(1);
        posting.setPointValue(BigDecimal.valueOf(10));
        posting.setJobWorkers(List.of(worker));

        JobPosting jobPost = jobPostingRepository.save(posting);
        testJobWithApplicants.setJobPosting(jobPost);
        jobRepository.save(testJobWithApplicants);
        return jobPost;
    }

    private void saveUser(UserProfile user) {
        // Register a user in the repository
        userRepository.save(user);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));
    }

    private void applyForJob(UserProfile user, JobPosting jobPosting, String message) {
        jobApplicationService.createApplication(jobPosting.getJobPostingId(), message, user.getUid());
    }

    @Test
    void testDetailsPage_LoggedIn_ReturnsJobDetailsPage() throws Exception {
        saveUser(validUser);

        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);

        MvcResult mvcResult = mockMvc.perform(get("/renovation/{id}/job/{jobId}", validUser.getUid(), testJob.getJobId()))
                .andExpect(status().isOk())
                .andExpect(view().name("jobDetails"))
                .andReturn();
        Job modelJob = (Job) mvcResult.getModelAndView().getModel().get("job");
        Assertions.assertNotNull(modelJob);
        Assertions.assertEquals(modelJob.getJobId(), testJob.getJobId());
    }

    @Test
    void testDetailsPage_UserNotLoggedIn_RedirectsToLogin() throws Exception {
        userRepository.save(validUser);

        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);

        mockMvc.perform(get("/renovation/{id}/job/{jobId}", validUser.getUid(), testJob.getJobId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/login"));
    }

    @Test
    void testDetailsPage_UserDoesNotOwnThisJob_RedirectsToMain() throws Exception {
        userRepository.save(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        SecurityContextHolder.clearContext();
        saveUser(otherUser);

        mockMvc.perform(get("/renovation/{id}/job/{jobId}", otherUser.getUid(), testJob.getJobId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/main"));
    }

    @Test
    void TestViewApplicants_JobNotPosted_ViewApplicantsTabIsNotShown() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);

        mockMvc.perform(get("/renovation/{id}/job/{jobId}", validUser.getUid(), testJob.getJobId()))
                .andExpect(status().isOk())
                .andExpect(view().name("jobDetails"))
                .andExpect(model().attribute("userOwnsJob", true))
                .andExpect(model().attribute("isPosted", false));
    }

    @Test
    void TestViewApplicants_UserDoesNotOwnPostedJob_ViewApplicantsTabIsNotShown() throws Exception {
        userRepository.save(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        jobPostingService.createJobPosting(testJob, 1, BigDecimal.ONE);

        saveUser(otherUser);
        mockMvc.perform(get("/renovation/{id}/job/{jobId}", otherUser.getUid(), testJob.getJobId()))
                .andExpect(status().isOk())
                .andExpect(view().name("jobDetails"))
                .andExpect(model().attribute("userOwnsJob", false))
                .andExpect(model().attribute("isPosted", true));
    }

    @Test
    void TestViewApplicants_UserDoesOwnPostedJob_ViewApplicantsTabIsShown() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        jobPostingService.createJobPosting(testJob, 1, BigDecimal.ONE);


        mockMvc.perform(get("/renovation/{id}/job/{jobId}", validUser.getUid(), testJob.getJobId()))
                .andExpect(status().isOk())
                .andExpect(view().name("jobDetails"))
                .andExpect(model().attribute("userOwnsJob", true))
                .andExpect(model().attribute("isPosted", true));
    }

    @Test
    void TestViewApplicants_UserDoesOwnPostedJobAndHasApplicants_ApplicantDetailsShown() throws Exception {
        saveUser(validUser);
        userRepository.save(otherUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        JobPosting jobPosting = jobPostingService.createJobPosting(testJob, 1, BigDecimal.ONE);

        applyForJob(otherUser, jobPosting, "I applied for this job");

        MvcResult mvcResult = mockMvc.perform(get("/renovation/{id}/job/{jobId}", validUser.getUid(), testJob.getJobId()))
                .andExpect(status().isOk())
                .andExpect(view().name("jobDetails"))
                .andReturn();
        List<JobApplicationDTO> jobApplicationDTOS = (List<JobApplicationDTO>) Objects.requireNonNull(mvcResult.getModelAndView()).getModel().get("jobPostingApplicants");
        Assertions.assertNotNull(jobApplicationDTOS);
        JobApplicationDTO jobApplicationDTO = jobApplicationDTOS.getFirst();
        Assertions.assertEquals(otherUser.getUid(), jobApplicationDTO.getApplicant().getUid());
        Assertions.assertEquals("I applied for this job", jobApplicationDTO.getApplicationMessage());
    }

    @Test
    void TestViewApplicants_UserDoesOwnPostedJobAndHasApplicants_ApplicantsSortedByMostRecent() throws Exception {
        saveUser(validUser);
        userRepository.save(otherUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        UserProfile thirdUser = new UserProfile("Third", "User", "third@gmail.com", validUserPassword, BigDecimal.valueOf(50));
        userRepository.save(thirdUser);
        JobPosting jobPosting = jobPostingService.createJobPosting(testJob, 1, BigDecimal.ONE);

        applyForJob(otherUser, jobPosting, "I applied for this job first");
        applyForJob(thirdUser, jobPosting, "I applied for this job last");

        MvcResult mvcResult = mockMvc.perform(get("/renovation/{id}/job/{jobId}", validUser.getUid(), testJob.getJobId()))
                .andExpect(status().isOk())
                .andExpect(view().name("jobDetails"))
                .andReturn();
        List<JobApplicationDTO> jobApplicationDTOS = (List<JobApplicationDTO>) Objects.requireNonNull(mvcResult.getModelAndView()).getModel().get("jobPostingApplicants");
        Assertions.assertNotNull(jobApplicationDTOS);
        JobApplicationDTO jobApplicationDTO = jobApplicationDTOS.getFirst();
        Assertions.assertEquals(thirdUser.getUid(), jobApplicationDTO.getApplicant().getUid());
        Assertions.assertEquals("I applied for this job last", jobApplicationDTO.getApplicationMessage());
    }


    @Test
    void testDetailsPage_JobIsPosted_ReturnsJobDetailsPage() throws Exception {
        userRepository.save(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        jobPostingService.createJobPosting(testJob, 1, BigDecimal.ONE);
        SecurityContextHolder.clearContext();
        saveUser(otherUser);

        mockMvc.perform(get("/renovation/{id}/job/{jobId}", otherUser.getUid(), testJob.getJobId()))
                .andExpect(status().isOk())
                .andExpect(view().name("jobDetails"));
    }

    @Test
    void viewPostedJob_UserDoesNotOwnThisJob_CannotEditJob() throws Exception {
        userRepository.save(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        jobPostingService.createJobPosting(testJob, 1, BigDecimal.ONE);
        SecurityContextHolder.clearContext();
        saveUser(otherUser);

        mockMvc.perform(get("/renovation/{id}/job/{jobId}", otherUser.getUid(), testJob.getJobId()))
                .andExpect(status().isOk())
                .andExpect(view().name("jobDetails"))
                .andExpect(model().attributeExists("userOwnsJob"))
                .andExpect(model().attribute("userOwnsJob", false));
    }

    @Test
    void viewPostedJob_UserOwnsThisJob_CanEditJob() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        jobPostingService.createJobPosting(testJob, 1, BigDecimal.ONE);

        mockMvc.perform(get("/renovation/{id}/job/{jobId}", validUser.getUid(), testJob.getJobId()))
                .andExpect(status().isOk())
                .andExpect(view().name("jobDetails"))
                .andExpect(model().attributeExists("userOwnsJob"))
                .andExpect(model().attribute("userOwnsJob", true));
    }

    @Test
    void testDetailsPage_JobDoesNotExist_RedirectsToMain() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);

        mockMvc.perform(get("/renovation/{id}/job/{jobId}", validUser.getUid(), -1L))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/main"));
    }

    @Test
    void testMarkJobAsComplete_JobExists_RedirectsToJobDetails() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        jobPostingService.createJobPosting(testJob, 1, BigDecimal.ONE);

        userRepository.save(otherUser);
        List<UserProfile> workerList = new ArrayList<>();
        workerList.add(otherUser);
        testJob.getJobPosting().setJobWorkers(workerList);
        jobPostingService.updateJobPosting(testJob.getJobPosting());

        mockMvc.perform(post("/job/complete/" + validUser.getUid() + "/" + testJob.getJobId()))
                .andExpect(status().is3xxRedirection());
        assertTrue(jobService.getOneJob(testJob.getJobId()).get().getCompleted());
        Assertions.assertTrue(jobService.getOneJob(testJob.getJobId()).get().getCompleted());
        Assertions.assertEquals(BigDecimal.valueOf(51).setScale(0, RoundingMode.UNNECESSARY), userService.getUserById(otherUser.getUid()).get().getPoints());
    }

    @Test
    void testMarkJobAsComplete_JobAlreadyComplete_ReturnsError() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        jobPostingService.createJobPosting(testJob, 1, BigDecimal.ONE);
        testJob.setCompleted(true);
        jobService.updateJob(testJob);

        userRepository.save(otherUser);
        List<UserProfile> workerList = new ArrayList<>();
        workerList.add(otherUser);
        testJob.getJobPosting().setJobWorkers(workerList);
        jobPostingService.updateJobPosting(testJob.getJobPosting());

        mockMvc.perform(post("/job/complete/" + validUser.getUid() + "/" + testJob.getJobId()))
                .andExpect(status().isOk())
                .andExpect(view().name("loggedInError"))
                .andExpect(model().attribute(ERROR_PAGE_ERROR_MESSAGE, ERROR_DIRECTION_MESSAGE));
        Assertions.assertEquals(BigDecimal.valueOf(50).setScale(0, RoundingMode.UNNECESSARY), userService.getUserById(otherUser.getUid()).get().getPoints());
        Assertions.assertEquals(0, userService.getUserById(otherUser.getUid()).get().getTicketBalance());
    }

    @Test
    void testCannotApplyCompletedJob_JobExists_ErrorsPut() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        testJob.setCompleted(true);
        jobRepository.save(testJob);
        jobPostingService.createJobPosting(testJob, 1, BigDecimal.ONE);
        mockMvc.perform(post("/job/" + testJob.getJobId() + "/application/" + validUser.getUid()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors.jobApplicationMessageError").value(JOB_ALREADY_COMPLETED));
    }

    @Test
    void testCannotEditCompletedJob_JobExists_ErrorsPut() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        testJob.setCompleted(true);
        testJob.setLocation(new Location("suburb", "city"));
        jobRepository.save(testJob);
        jobPostingService.createJobPosting(testJob, 1, BigDecimal.ONE);
        mockMvc.perform(post("/renovation/" + validUser.getUid() + "/job/edit/" + renovationRecord.getRenovationId() + "/" + testJob.getJobId())
                        .param("jobName", testJob.getName())
                        .param("jobDescription", testJob.getDescription())
                        .param("jobDate", "01/01/2000")
                        .param("suburb", "suburb")
                        .param("city", "city"))
                .andExpect(status().isOk())
                .andExpect(model().attribute(EDIT_JOB_GENERIC_ERROR_ATTRIBUTE, JOB_ALREADY_COMPLETED));
    }

    @Test
    void jobDetailPage_rendersPeopleInvolved_whenWorkerPresent() throws Exception {
        beforeSetupForJobWithWorkers();
        MvcResult res = mockMvc.perform(get("/renovation/{id}/job/{jobId}", validUserOwner.getUid(),
                testJobWithApplicants.getJobId())).andReturn();

        Object attr = Objects.requireNonNull(res.getModelAndView()).getModel().get("jobWorkers");
        assertInstanceOf(List.class, attr);
        List<?> listWorkers = (List<?>) attr;
        assertTrue(listWorkers.stream().allMatch(UserDTO.class::isInstance));
        List<UserDTO> workersList = (List<UserDTO>) listWorkers;
        assertEquals(1, listWorkers.size());
        assertEquals(workersList.get(0).getUserName(), validWorker.getFirstName() + " " + validWorker.getLastName());
        assertEquals(workersList.get(0).getUserProfileImagePath(), userService.getUserProfilePicPath(validUser));
    }


    @Test
    void jobDetailPageAsNotOwner_rendersPeopleInvolved_whenWorkerPresent() throws Exception {
        beforeSetupForJobWithWorkers();
        saveUser(otherUser);
        MvcResult res = mockMvc.perform(get("/renovation/{id}/job/{jobId}",
                otherUser.getUid(),
                testJobWithApplicants.getJobId())).andReturn();

        Object attr = Objects.requireNonNull(res.getModelAndView()).getModel().get("jobWorkers");
        assertInstanceOf(List.class, attr);
        List<?> listWorkers = (List<?>) attr;
        assertTrue(listWorkers.stream().allMatch(UserDTO.class::isInstance));
        List<UserDTO> workersList = (List<UserDTO>) listWorkers;
        assertEquals(1, listWorkers.size());
        assertEquals(workersList.get(0).getUserName(), validWorker.getFirstName() + " " + validWorker.getLastName());
        assertEquals(workersList.get(0).getUserProfileImagePath(), userService.getUserProfilePicPath(validUser));
    }

    @Test
    void testMarkJobAsComplete_JobExistsWithLessWorkers_RedirectsToJobDetailsAndOwnerIsRefund() throws Exception {
        saveUser(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        jobPostingService.createJobPosting(testJob, 5, BigDecimal.TEN);

        userRepository.save(otherUser);
        List<UserProfile> workerList = new ArrayList<>();
        workerList.add(otherUser);
        testJob.getJobPosting().setJobWorkers(workerList);
        jobPostingService.updateJobPosting(testJob.getJobPosting());

        mockMvc.perform(post("/job/complete/" + validUser.getUid() + "/" + testJob.getJobId()))
                .andExpect(status().is3xxRedirection());
        assertTrue(jobService.getOneJob(testJob.getJobId()).get().getCompleted());
        Assertions.assertEquals(BigDecimal.valueOf(60).setScale(0, RoundingMode.UNNECESSARY),
                userService.getUserById(otherUser.getUid()).get().getPoints());
        Assertions.assertEquals(BigDecimal.valueOf(90).setScale(0, RoundingMode.UNNECESSARY),
                userService.getUserById(validUser.getUid()).get().getPoints());
    }

    @Test
    void testMarkJobAsComplete_NoWorkersValidRequest_ApplicantsRemoved() throws Exception {
        saveUser(validUser);
        userRepository.save(otherUser);
        renovationRecord.setUserProfile(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        testJob.setLocation(new Location("default suburb", "default city"));
        jobRepository.save(testJob);

        JobPosting jobPosting = new JobPosting(testJob, 5, BigDecimal.ONE);
        JobApplication jobApplication = new JobApplication(otherUser, "will you accept me? (to be your stalker)");
        jobPosting.setJobApplications(List.of(jobApplication));
        jobPosting = jobPostingRepository.save(jobPosting);

        mockMvc.perform(post("/job/complete/" + validUser.getUid() + "/" + testJob.getJobId()))
                .andExpect(status().is3xxRedirection());

        assertTrue(jobService.getOneJob(testJob.getJobId()).get().getCompleted());

        JobPosting completedPosting = jobPostingRepository.findById(jobPosting.getJobPostingId()).orElseThrow();

        assertNotNull(completedPosting.getJobApplications());
        assertTrue(completedPosting.getJobApplications().isEmpty());
    }
}