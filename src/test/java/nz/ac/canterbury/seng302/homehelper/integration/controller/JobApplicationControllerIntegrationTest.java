package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationJobController;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.*;
import nz.ac.canterbury.seng302.homehelper.service.JobApplicationService;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.JOB_ALREADY_APPLIED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class JobApplicationControllerIntegrationTest {
    private static final String VALID_PWD = "Password123!";

    private UserProfile owner;
    private UserProfile applicant;
    private RenovationRecord record;
    private Job job;
    private JobPosting posting;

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
    @MockBean
    private SessionValidator sessionValidator;
    @Autowired
    private JobApplicationService jobApplicationService;
    @Autowired
    private JobApplicationRepository jobApplicationRepository;

    @BeforeEach
    void setUp() {
        // Build fresh fixtures (auto-rolled back after each test)
        owner = userRepository.save(new UserProfile("Grey rat", "Lucy",
                "jobappowner+" + System.nanoTime() + "@mail.com", VALID_PWD,
                BigDecimal.valueOf(50)));
        applicant = userRepository.save(new UserProfile("rat", "Bobbina",
                "jobappapplicant+" + System.nanoTime() + "@mail.com", VALID_PWD,
                BigDecimal.valueOf(50)));

        record = renovationRepository.save(new RenovationRecord("Name", "Description", owner));
        job = jobRepository.save(new Job("test job", "desc", null, record));

        posting = new JobPosting();
        posting.setAssociatedJob(job);
        posting.setRequestedPeople(1);
        posting.setPointValue(BigDecimal.valueOf(10));
        posting = jobPostingRepository.save(posting);

        job.setJobPosting(posting);
        jobRepository.save(job);

        // Login checks are delegated to SessionValidator → mock it
        Mockito.when(sessionValidator.isUserLoggedIn(owner.getUid())).thenReturn(true);
        Mockito.when(sessionValidator.isUserLoggedIn(applicant.getUid())).thenReturn(true);
    }

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationJobController).build();
    }


    @Test
    @Transactional
    void testSubmitApplication() throws Exception {
        mockMvc.perform(post("/job/" + posting.getJobPostingId() +
                        "/application/" + applicant.getUid())
                        .param("messageApplication", "I want to apply").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true)).andDo(result -> System.out.println(result.getResponse().getContentAsString()));
    }

    @Test
    @Transactional
    void testSubmitApplication_whenUserIsNotLoggedIn() throws Exception {
        Mockito.when(sessionValidator.isUserLoggedIn(applicant.getUid()))
                .thenReturn(false);
        mockMvc.perform(post("/job/" + posting.getJobPostingId() +
                        "/application/" + applicant.getUid())
                        .param("messageApplication", "I want to apply"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.redirect").value("redirect:/login")).andDo(result -> System.out.println(result.getResponse().getContentAsString()));
    }

    @Test
    @Transactional
    void testSubmitApplication_whenJobIsNotPosted() throws Exception {
        mockMvc.perform(post("/job/" + "2" +
                        "/application/" + applicant.getUid())
                        .param("messageApplication", "I want to apply"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.redirect").value("redirect:/main")).andDo(result -> System.out.println(result.getResponse().getContentAsString()));
    }

    @Test
    @Transactional
    void testSubmitApplication_whenMessageIsNotValid() throws Exception {
        mockMvc.perform(post("/job/" + posting.getJobPostingId() +
                        "/application/" + applicant.getUid())
                        .param("messageApplication", "I want to apply".repeat(100)))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String json = result.getResponse().getContentAsString();
                    assertTrue(json.contains("Job application message must not exceed 150 characters.")); // success is false or missing
                });
    }

    @Test
    @Transactional
    void testSubmitApplication_noMessage() throws Exception {
        mockMvc.perform(post("/job/" + posting.getJobPostingId() +
                        "/application/" + applicant.getUid()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andDo(result -> System.out.println(result.getResponse().getContentAsString()));
    }

    @Test
    @Transactional
    void testSubmitApplication_ApplyAgain_ErrorMessage() throws Exception {
        mockMvc.perform(post("/job/" + posting.getJobPostingId() +
                        "/application/" + applicant.getUid()).with(csrf()))
                .andExpect(status().isOk());
        assertTrue(jobPostingService.hasUserAppliedOrAcceptedForPostedJob(posting.getJobPostingId(), applicant.getUid()));
        assertEquals(1, jobApplicationRepository.findAll().size());
        mockMvc.perform(post("/job/" + posting.getJobPostingId() +
                        "/application/" + applicant.getUid())
                        .param("messageApplication", "Second application").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String json = result.getResponse().getContentAsString();
                    assertTrue(json.contains(JOB_ALREADY_APPLIED));
                });
        assertEquals(1, jobApplicationRepository.findAll().size());
    }
}