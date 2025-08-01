package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.controller.MainController;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class MainControllerIntegrationTest {
    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Grey rat", "Lucy", "lucygreyrat@gmail.com", validUserPassword);
    private final RenovationRecord record1 = new RenovationRecord("Record1", "A record", validUser);
    private final UserProfile validUserImage = new UserProfile("Test", "User", "testemail@example.com",
            "D:\\Users\\Markus\\Pictures\\Skink02.png", "1234Test!");
    @Autowired
    private MainController mainController;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private RenovationRepository renovationRepository;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JobService jobService;
    @Autowired
    private JobRepository jobRepository;
    @Autowired
    private JobPostingService jobPostingService;
    @Autowired
    private JobPostingRepository jobPostingRepository;
    @MockBean
    private JavaMailSender javaMailSender;

    @BeforeEach
    void setUpTest() {
        userRepository.deleteAll();
        mockMvc = MockMvcBuilders.standaloneSetup(mainController).build();
/*        jobRepository.deleteAll();
        renovationRepository.deleteAll();
        jobPostingRepository.deleteAll();*/
        SecurityContextHolder.clearContext();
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
            Location location = new Location(null, "Suburb " + i, "City " + i, null, null);
            jobService.updateJob(job);
            jobPostingService.createJobPosting(job, i, i, location);
        }
    }

    @Test
    void ViewMain_NoUserLoggedIn_RedirectToLogin() throws Exception {
        mockMvc.perform(get("/main"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/login"));
    }

    //TODO: implement below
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

/*

Currently unimplementable due to the pagination-specific feature not being fully implemented

    @Test
    void ViewPageOfJobs_PageOutOfRange_NotFoundPage() throws Exception {
        saveUser(validUser);
        populateJobPostings();

        mockMvc.perform(get("/main")
                        .param("pageNo", "35")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("notFound"));
    }
*/

    /*

    See above

    @Test
    void ViewPageOfJobs_InvalidNegativePage_NotFoundPage() throws Exception {
//        UserProfile savedUserProfile = saveValidUser(validUser1);
//        populateRecords(savedUserProfile);

        mockMvc.perform(get("/main")
                        .param("pageNo", "-1")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("notFound")); // Default/fallback or handled as first page
    }
*/

    @Test
    void ViewPageOfJobs_User1HasPostedJob_User2CanSeeIt() throws Exception {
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

        Job job = new Job("Private Job", "Description", jobService.returnFormattedLocalDate("01/01/2000"), record1);
        jobService.updateJob(job);
        Location location = new Location(null, "Suburb", "City", null, null);
        jobPostingService.createJobPosting(job, 2, 2, location);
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
}



