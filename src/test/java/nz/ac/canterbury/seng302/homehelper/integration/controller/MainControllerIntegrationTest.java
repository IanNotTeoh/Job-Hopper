package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.controller.MainController;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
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
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDate;

import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class MainControllerIntegrationTest {
    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Grey rat", "Lucy", "lucygreyrat@gmail.com", validUserPassword, 50L);
    private final RenovationRecord record1 = new RenovationRecord("Record1", "A record", validUser);
    private final UserProfile validUserImage = new UserProfile("Test", "User", "testemail@example.com",
            "D:\\Users\\Markus\\Pictures\\Skink02.png", "1234Test!", 50L);
    @Autowired
    private MainController mainController;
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
    RenovationRecord renovationRecord2;

    @BeforeEach
    void setUpTest() {
        userRepository.deleteAll();
        mockMvc = MockMvcBuilders.standaloneSetup(mainController).build();
        SecurityContextHolder.clearContext();
        jobPostingRepository.deleteAll();
        jobRepository.deleteAll();
        userRepository.deleteAll();
    }

    private void saveUser(UserProfile user) {
        // Register a user in the repository
        userRepository.save(user);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));
    }

    private void populateJobPostings() {
        renovationService.newRenovationRecord(record1);
        for (int i = 1; i <= 100; i++) {
            Job job = new Job("Job " + i, "Description" + i, null, record1);
            jobService.updateJob(job);
            jobPostingService.createJobPosting(job, i, i);
        }
    }

    private void populateJobForSearch() {
        jobPostingRepository.deleteAll();
        jobRepository.deleteAll();
        renovationRecord2 =
                renovationService.addRenovationRecord(new RenovationRecord("Kitchen Upgrade", "New cabinets", validUser));

        Job job1 = new Job("Cleaning Toilet", "please clean all toilet",
                LocalDate.now().plusDays(1),renovationRecord2);
        jobRepository.save(job1);
        jobPostingService.createJobPosting(job1,1,2);

        Job job2 = new Job("Cleaning KITCHEN", "CLEAN ALL ROOMS",
                LocalDate.now().plusDays(1),renovationRecord2);
        jobRepository.save(job2);
        jobPostingService.createJobPosting(job2,1,2);

        Job job3 = new Job("painting", "Paint all rooms in the house",
                LocalDate.now().plusDays(1),renovationRecord2);
        jobRepository.save(job3);
        jobPostingService.createJobPosting(job3,1,2);

        Job job4 = new Job("Flooring", "Flooring of the house kitchen",
                LocalDate.now().plusDays(1),renovationRecord2);
        jobRepository.save(job4);
        jobPostingService.createJobPosting(job4,1,2);

        Job job5Exp= new Job("Expire job", "minus 1 day",
                LocalDate.now().minusDays(1),renovationRecord2);
        jobRepository.save(job5Exp);
        jobPostingService.createJobPosting(job5Exp,1,2);
    }

    @Test
    void ViewMain_NoUserLoggedIn_RedirectToLogin() throws Exception {
        mockMvc.perform(get("/main"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/login"));
    }

    @Test
    void ViewAllPostedJobs_PostedJobsExist_AllPostedJobsAreShown() throws Exception {
        saveUser(validUser);
        populateJobPostings();

        // The user id 1 is the uid of valid_User1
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
        saveUser(validUser);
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
        userRepository.save(validUser);
        saveUser(validUserImage);
        populateJobPostings();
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
        saveUser(validUserImage);
        userRepository.save(validUser);
        renovationService.newRenovationRecord(record1);
        Job job = new Job("Private Job", "Description", null, record1);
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
        saveUser(validUserImage);
        userRepository.save(validUser);
        renovationService.newRenovationRecord(record1);
        Job job = new Job("Private Job", "Description", jobService.returnFormattedLocalDate("01/01/2000"), record1);
        jobService.updateJob(job);
        jobPostingService.createJobPosting(job, 2, 2);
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
        saveUser(validUserImage);
        userRepository.save(validUser);
        populateJobForSearch();
        mockMvc.perform(get("/main")
                        .param("searchString", "painting"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("allJobPostings"))
                .andExpect(model().attribute("allJobPostings",
                        hasProperty("content", hasSize(1))));
    }
    @Test
    void mainSearch_givenExpiredJobTitle_returnsNoResults() throws Exception {
        saveUser(validUserImage);
        userRepository.save(validUser);
        populateJobForSearch();
        mockMvc.perform(get("/main")
                        .param("searchString", "minus 1 day"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("allJobPostings"))
                .andExpect(model().attribute("allJobPostings",
                        hasProperty("content", hasSize(0))));
    }
    @Test
    void mainSearch_givenPartialQuery_returnsMultipleMatchingJobs() throws Exception {
        saveUser(validUserImage);
        userRepository.save(validUser);
        populateJobForSearch();
        mockMvc.perform(get("/main")
                        .param("searchString", "C"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("allJobPostings"))
                .andExpect(model().attribute("allJobPostings",
                        hasProperty("content", hasSize(3))));
    }
}
