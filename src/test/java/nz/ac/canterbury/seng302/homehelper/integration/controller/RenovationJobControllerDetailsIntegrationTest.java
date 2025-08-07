package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationJobController;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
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
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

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
    private JobPostingService jobPostingService;

    @BeforeEach
    void resetRepository() {
        userRepository.deleteAll();
        jobRepository.deleteAll();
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
    void testDetailsPage_UserDoesNotOwnThisJob_RedirectsToIndex() throws Exception {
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
}