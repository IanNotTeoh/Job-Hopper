package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationJobController;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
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
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RenovationJobControllerPostJobIntegrationTest {
    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Grey rat", "Lucy", "lucygreyrat@gmail.com", validUserPassword);
    private final RenovationRecord renovationRecord = new RenovationRecord("Name", "Description", validUser);
    private final Job testJob = new Job("test job", "desc", null, renovationRecord);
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
                        .param("city", "Nevada Central"))
                .andExpect(status().isOk())
                .andExpect(view().name("jobDetails"))
                .andExpect(model().attribute("repopulateFields", false))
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
                        .param("city", "Nevada Central"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/renovation/" + validUser.getUid() + "/job/" + testJob.getJobId()));
        Optional<JobPosting> testJobPosting = jobPostingService.getJobPostingByJobId(testJob.getJobId());
        Assertions.assertNotNull(testJobPosting);
        Assertions.assertEquals(testJobPosting.get().getPointValue(), Integer.parseInt(testPoints));
        Assertions.assertEquals(testJobPosting.get().getRequestedPeople(), Integer.parseInt(testWorkers));
    }
}