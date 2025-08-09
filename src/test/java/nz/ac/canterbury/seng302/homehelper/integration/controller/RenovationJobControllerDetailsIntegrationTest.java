package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationJobController;
import nz.ac.canterbury.seng302.homehelper.dto.JobApplicationDTO;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobApplicationService;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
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
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.ModelMap;

import java.util.List;
import java.util.Objects;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RenovationJobControllerDetailsIntegrationTest {
    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Grey rat", "Lucy", "lucygreyrat@gmail.com", validUserPassword, 50L);
    private final RenovationRecord renovationRecord = new RenovationRecord("Name", "Description", validUser);
    private final Job testJob = new Job("test job", "desc", null, renovationRecord);
    private final UserProfile otherUser = new UserProfile("Greg", "Davies", "greg@taskmaster.com", validUserPassword, 50L);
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
    private RenovationRepository renovationRepository;
    @Autowired
    private JobPostingRepository jobPostingRepository;
    @Autowired
    private JobPostingService jobPostingService;
    @Autowired
    private JobApplicationService jobApplicationService;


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

    private void saveUser(UserProfile user) {
        // Register a user in the repository
        userRepository.save(user);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));
    }

    private Long applyForJob(UserProfile user, JobPosting jobPosting, String message) {
        return jobApplicationService.createApplication(jobPosting.getJobPostingId(), message, user.getUid());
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
        jobPostingService.createJobPosting(testJob, 1, 1);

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
        jobPostingService.createJobPosting(testJob, 1, 1);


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
        JobPosting jobPosting = jobPostingService.createJobPosting(testJob, 1, 1);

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
        UserProfile thirdUser = new UserProfile("Third", "User", "third@gmail.com", validUserPassword, 50L);
        userRepository.save(thirdUser);
        JobPosting jobPosting = jobPostingService.createJobPosting(testJob, 1, 1);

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
        jobPostingService.createJobPosting(testJob, 1, 1);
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
        jobPostingService.createJobPosting(testJob, 1, 1);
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
        userRepository.save(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        jobPostingService.createJobPosting(testJob, 1, 1);

        mockMvc.perform(get("/renovation/{id}/job/{jobId}", validUser.getUid(), testJob.getJobId()))
                .andExpect(status().isOk())
                .andExpect(view().name("jobDetails"))
                .andExpect(model().attributeExists("userOwnsJob"))
                .andExpect(model().attribute("userOwnsJob", true));
    }

    @Test
    void viewPostedJobFromSearch_BackToSearch_SearchParametersRetained() throws Exception {
        userRepository.save(validUser);
        renovationService.newRenovationRecord(renovationRecord);
        jobRepository.save(testJob);
        jobPostingService.createJobPosting(testJob, 1, 1);
        SecurityContextHolder.clearContext();
        saveUser(otherUser);

        MvcResult result = mockMvc.perform(get("/renovation/{id}/job/{jobId}", otherUser.getUid(), testJob.getJobId())
                        .param("browsePageNo", "1")
                        .param("browsePageSize", "10")
                        .param("searchString", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("jobDetails"))
                .andExpect(model().attributeExists("fromSearch"))
                .andExpect(model().attribute("fromSearch", true))
                .andReturn();
        Assertions.assertNotNull(result.getModelAndView());
        ModelMap modelMap = result.getModelAndView().getModelMap();
        mockMvc.perform(get("/main")
                        .param("pageNo", modelMap.get("browsePageNo").toString())
                        .param("pageSize", modelMap.get("browsePageSize").toString())
                        .param("searchString", modelMap.get("searchString").toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("main"))
                .andExpect(model().attribute("pageNo", 1))
                .andExpect(model().attribute("pageSize", 10))
                .andExpect(model().attribute("searchString", ""))
                .andReturn();
    }

    @Test
    void testDetailsPage_JobDoesNotExist_RedirectsToMain() throws Exception {
        userRepository.save(validUser);
        renovationService.newRenovationRecord(renovationRecord);

        mockMvc.perform(get("/renovation/{id}/job/{jobId}", otherUser.getUid(), -1L))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/main"));
    }

    @Test
    void testDetailsPage_JobInvalid_RedirectsToMain() throws Exception {
        userRepository.save(validUser);
        renovationService.newRenovationRecord(renovationRecord);

        mockMvc.perform(get("/renovation/{id}/job/{jobId}", otherUser.getUid(), "notAnId"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/main"));
    }
}