package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.controller.MainController;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.ModelAndView;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MainControllerIntegrationTest {
    @Autowired
    private MainController mainController; // kept to ensure controller bean exists
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JobService jobService;
    @Autowired
    private JobPostingService jobPostingService;
    @Autowired
    private JobRepository jobRepository;
    @Autowired
    private JobPostingRepository jobPostingRepository;

    @MockBean
    private JavaMailSender javaMailSender;

    private UserProfile newUser() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        return userRepository.save(new UserProfile("User" + suffix, "Test",
                "test_" + suffix + "@example.com", "Password123!", BigDecimal.valueOf(50L)));
    }

    private RenovationRecord newRecord(UserProfile owner, String name) {
        RenovationRecord r = new RenovationRecord(name, "Desc for " + name, owner);
        return renovationService.addRenovationRecord(r);
    }

    private void authenticate(UserProfile user) {
        SecurityContextHolder.clearContext();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword())
        );
    }

    private void populateJobPostings(RenovationRecord record, int count) {
        for (int i = 1; i <= count; i++) {
            Job job = new Job("Job " + i, "Description" + i, null, record);
            jobService.updateJob(job);
            jobPostingService.createJobPosting(job, i, BigDecimal.valueOf(i));
        }
    }

    private RenovationRecord populateJobForSearch(UserProfile owner) {
        RenovationRecord rec = newRecord(owner, "Kitchen Upgrade");

        Job job1 = new Job("Cleaning Toilet", "please clean all toilet",
                LocalDate.now().plusDays(1), rec);
        jobRepository.save(job1);
        jobPostingService.createJobPosting(job1, 1, BigDecimal.valueOf(2));

        Job job2 = new Job("Cleaning KITCHEN", "CLEAN ALL ROOMS",
                LocalDate.now().plusDays(1), rec);
        jobRepository.save(job2);
        jobPostingService.createJobPosting(job2, 1, BigDecimal.valueOf(2));

        Job job3 = new Job("painting", "Paint all rooms in the house",
                LocalDate.now().plusDays(1), rec);
        jobRepository.save(job3);
        jobPostingService.createJobPosting(job3, 1, BigDecimal.valueOf(2));

        Job job4 = new Job("Flooring", "Flooring of the house kitchen",
                LocalDate.now().plusDays(1), rec);
        jobRepository.save(job4);
        jobPostingService.createJobPosting(job4, 1, BigDecimal.valueOf(2));

        Job job5Exp = new Job("Expire job", "minus 1 day",
                LocalDate.now().minusDays(1), rec);
        jobRepository.save(job5Exp);
        jobPostingService.createJobPosting(job5Exp, 1, BigDecimal.valueOf(2));

        return rec;
    }

    @BeforeEach
    void setUpTest() {
        mockMvc = MockMvcBuilders.standaloneSetup(mainController).build();
        SecurityContextHolder.clearContext();
    }

    @Test
    void ViewMain_NoUserLoggedIn_RedirectToLogin() throws Exception {
        mockMvc.perform(get("/main"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/login"));
    }

    @Test
    void ViewAllPostedJobs_PostedJobsExist_AllPostedJobsAreShown() throws Exception {
        UserProfile user = newUser();
        authenticate(user);
        RenovationRecord record = newRecord(user, "Record");
        populateJobPostings(record, 100);

        MvcResult result = mockMvc.perform(get("/main")
                        .param("pageNo", "4")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("main.html"))
                .andExpect(model().attributeExists("allJobPostings"))
                .andExpect(model().attribute("pageNo", 4))
                .andReturn();
        ModelAndView modelAndView = result.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        Page<RenovationRecord> modelJobs = (Page<RenovationRecord>) modelAndView.getModel().get("allJobPostings");
        Assertions.assertNotNull(modelJobs);
        Assertions.assertEquals(100L, modelJobs.getTotalElements());
    }

    @Test
    void ViewAllPostedJobs_NoPostedJobsExist_NoJobsAreShown() throws Exception {
        UserProfile user = newUser();
        authenticate(user);
        MvcResult result = mockMvc.perform(get("/main")
                        .param("pageNo", "4")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("main.html"))
                .andExpect(model().attributeExists("allJobPostings"))
                .andExpect(model().attribute("pageNo", 4))
                .andReturn();
        ModelAndView modelAndView = result.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        Page<RenovationRecord> modelJobs = (Page<RenovationRecord>) modelAndView.getModel().get("allJobPostings");
        Assertions.assertNotNull(modelJobs);
        Assertions.assertTrue(modelJobs.isEmpty());
    }

    @Test
    void ViewPageOfJobs_User1HasPostedJob_User2CanSeeIt() throws Exception {
        UserProfile poster = newUser();
        UserProfile viewer = newUser();
        authenticate(viewer);

        RenovationRecord record = newRecord(poster, "Record1");
        populateJobPostings(record, 100);

        MvcResult result = mockMvc.perform(get("/main")
                        .param("pageNo", "4")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("main.html"))
                .andExpect(model().attributeExists("allJobPostings"))
                .andExpect(model().attribute("pageNo", 4))
                .andReturn();

        ModelAndView modelAndView = result.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        Page<RenovationRecord> modelJobs = (Page<RenovationRecord>) modelAndView.getModel().get("allJobPostings");
        Assertions.assertNotNull(modelJobs);
        Assertions.assertFalse(modelJobs.isEmpty());
    }

    @Test
    void ViewPageOfJobs_User1HasNotPostedJob_User2CantSeeIt() throws Exception {
        UserProfile viewer = newUser();
        authenticate(viewer);
        UserProfile other = newUser();
        RenovationRecord otherRec = newRecord(other, "Other Record");
        Job job = new Job("Private Job", "Description", null, otherRec);
        jobService.updateJob(job);
        MvcResult result = mockMvc.perform(get("/main")
                        .param("pageNo", "4")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("main.html"))
                .andExpect(model().attributeExists("allJobPostings"))
                .andExpect(model().attribute("pageNo", 4))
                .andReturn();

        ModelAndView modelAndView = result.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        Page<RenovationRecord> modelJobs = (Page<RenovationRecord>) modelAndView.getModel().get("allJobPostings");
        Assertions.assertNotNull(modelJobs);
        Assertions.assertTrue(modelJobs.isEmpty());
    }

    @Test
    void ViewPageOfJobs_User1HasPostedJobPastDueDate_User2CantSeeIt() throws Exception {
        UserProfile viewer = newUser();
        authenticate(viewer);
        UserProfile poster = newUser();
        RenovationRecord rec = newRecord(poster, "RecordFour");
        Job job = new Job("Private Job", "Description",
                jobService.returnFormattedLocalDate("01/01/2000"), rec);
        jobService.updateJob(job);
        jobPostingService.createJobPosting(job, 2, BigDecimal.valueOf(2));
        MvcResult result = mockMvc.perform(get("/main")
                        .param("pageNo", "4")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("main.html"))
                .andExpect(model().attributeExists("allJobPostings"))
                .andExpect(model().attribute("pageNo", 4))
                .andReturn();

        ModelAndView modelAndView = result.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        Page<RenovationRecord> modelJobs = (Page<RenovationRecord>) modelAndView.getModel().get("allJobPostings");
        Assertions.assertNotNull(modelJobs);
        Assertions.assertTrue(modelJobs.isEmpty());
    }

    @Test
    void mainSearch_givenExactQuery_returnsSingleMatchingJob() throws Exception {
        UserProfile viewer = newUser();
        authenticate(viewer);
        UserProfile owner = newUser();
        populateJobForSearch(owner);

        mockMvc.perform(get("/main")
                        .param("searchString", "painting"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("allJobPostings"))
                .andExpect(model().attribute("allJobPostings",
                        hasProperty("content", hasSize(1))));
    }

    @Test
    void mainSearch_givenExpiredJobTitle_returnsNoResults() throws Exception {
        UserProfile viewer = newUser();
        authenticate(viewer);
        UserProfile poster = newUser();
        populateJobForSearch(poster);
        mockMvc.perform(get("/main")
                        .param("searchString", "minus 1 day"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("allJobPostings"))
                .andExpect(model().attribute("allJobPostings",
                        hasProperty("content", hasSize(0))));
    }

    @Test
    void mainSearch_givenPartialQuery_returnsMultipleMatchingJobs() throws Exception {
        UserProfile viewer = newUser();
        authenticate(viewer);
        UserProfile poster = newUser();
        populateJobForSearch(poster);
        mockMvc.perform(get("/main")
                        .param("searchString", "C"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("allJobPostings"))
                .andExpect(model().attribute("allJobPostings",
                        hasProperty("content", hasSize(3))));
    }

    @Test
    void mainSearch_sameNameOneCompleted_returnsOnlyOpenJob() throws Exception {
        UserProfile viewer = newUser();
        authenticate(viewer);
        UserProfile owner = newUser();
        RenovationRecord record = newRecord(owner, "Record1");

        String jobName = "Duplicate Job Name";

        Job activeJob = new Job(jobName, "active job", LocalDate.now().plusDays(7), record);
        jobService.updateJob(activeJob);
        jobPostingService.createJobPosting(activeJob, 1, BigDecimal.valueOf(1));

        Job completedJob = new Job(jobName, "completed job", LocalDate.now().plusDays(7), record);
        completedJob.setCompleted(true);
        jobService.updateJob(completedJob);
        jobPostingService.createJobPosting(completedJob, 1, BigDecimal.valueOf(1));

        MvcResult result = mockMvc.perform(get("/main")
                        .param("searchString", jobName))
                .andExpect(status().isOk())
                .andExpect(view().name("main.html"))
                .andReturn();

        Page<JobPosting> page = (Page<JobPosting>) result.getModelAndView().getModel().get("allJobPostings");
        Assertions.assertEquals(1, page.getContent().size());
        JobPosting onlyReturnedJob = page.getContent().get(0);
        Assertions.assertEquals(activeJob.getJobId(), onlyReturnedJob.getAssociatedJob().getJobId());
        Assertions.assertFalse(onlyReturnedJob.getAssociatedJob().getCompleted());
    }

    @Test
    void mainSearch_onlyCompletedMatch_returnsNoResults() throws Exception {
        UserProfile viewer = newUser();
        authenticate(viewer);
        UserProfile poster = newUser();
        RenovationRecord record = newRecord(poster, "RecordTree");

        String name = "Unique Completed";

        Job completed = new Job(name, "only completed", LocalDate.now().plusDays(3), record);
        completed.setCompleted(true);
        jobService.updateJob(completed);
        jobPostingService.createJobPosting(completed, 1, BigDecimal.valueOf(1));

        mockMvc.perform(get("/main")
                        .param("searchString", name)
                        .param("pageNo", "0")
                        .param("pageSize", "50"))
                .andExpect(status().isOk())
                .andExpect(view().name("main.html"))
                .andExpect(model().attributeExists("allJobPostings"))
                .andExpect(model().attribute("allJobPostings",
                        hasProperty("content", hasSize(0))));
    }
}
