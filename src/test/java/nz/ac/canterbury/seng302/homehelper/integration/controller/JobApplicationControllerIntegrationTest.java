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
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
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
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class JobApplicationControllerIntegrationTest {
    private final String validUserPassword = "Password123!";
    private final UserProfile validUserOwner = new UserProfile("Grey rat", "Lucy", "lucygreyrat@gmail.com", validUserPassword, BigDecimal.valueOf(50L));
    private final RenovationRecord renovationRecord = new RenovationRecord("Name", "Description", validUserOwner);
    private final Job testJob = new Job("test job", "desc", null, renovationRecord);
    private final UserProfile validUserApplicant = new UserProfile(" rat", "Bobbina", "bobbinarat@gmail.com", validUserPassword, BigDecimal.valueOf(50L));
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
    void AllSetup() {
        userRepository.deleteAll();
        jobRepository.deleteAll();
        renovationRepository.deleteAll();
        jobPostingRepository.deleteAll();

        userRepository.save(validUserOwner);
        userRepository.save(validUserApplicant);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(validUserOwner.getEmail(), validUserOwner.getPassword())
        );

        Mockito.when(sessionValidator.isUserLoggedIn(validUserOwner.getUid()))
                .thenReturn(true);
        posting = createJobPosting(validUserOwner);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(validUserApplicant.getEmail(), validUserApplicant.getPassword())
        );
        Mockito.when(sessionValidator.isUserLoggedIn(validUserApplicant.getUid()))
                .thenReturn(true);

    }

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationJobController).build();
    }

    private JobPosting createJobPosting(UserProfile owner) {
        userRepository.save(owner);
        renovationRepository.save(renovationRecord);
        jobRepository.save(testJob);
        JobPosting posting = new JobPosting();
        posting.setAssociatedJob(testJob);

        posting.setRequestedPeople(1);
        posting.setPointValue(BigDecimal.valueOf(10));

        JobPosting jobPost = jobPostingRepository.save(posting);
        testJob.setJobPosting(jobPost);
        jobRepository.save(testJob);
        return jobPost;
    }

    @Test
    @Transactional
    void testSubmitApplication() throws Exception {
        mockMvc.perform(post("/job/" + posting.getJobPostingId() +
                        "/application/" + validUserApplicant.getUid())
                        .param("messageApplication", "I want to apply").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true)).andDo(result -> System.out.println(result.getResponse().getContentAsString()));
    }

    @Test
    @Transactional
    void testSubmitApplication_whenUserIsNotLoggedIn() throws Exception {
        Mockito.when(sessionValidator.isUserLoggedIn(validUserApplicant.getUid()))
                .thenReturn(false);
        mockMvc.perform(post("/job/" + posting.getJobPostingId() +
                        "/application/" + validUserApplicant.getUid())
                        .param("messageApplication", "I want to apply"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.redirect").value("redirect:/login")).andDo(result -> System.out.println(result.getResponse().getContentAsString()));
    }

    @Test
    @Transactional
    void testSubmitApplication_whenJobIsNotPosted() throws Exception {
        mockMvc.perform(post("/job/" + "2" +
                        "/application/" + validUserApplicant.getUid())
                        .param("messageApplication", "I want to apply"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.redirect").value("redirect:/main")).andDo(result -> System.out.println(result.getResponse().getContentAsString()));
    }

    @Test
    @Transactional
    void testSubmitApplication_whenMessageIsNotValid() throws Exception {
        mockMvc.perform(post("/job/" + posting.getJobPostingId() +
                        "/application/" + validUserApplicant.getUid())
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
                        "/application/" + validUserApplicant.getUid()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andDo(result -> System.out.println(result.getResponse().getContentAsString()));
    }

    @Test
    @Transactional
    void testSubmitApplication_ApplyAgain_ErrorMessage() throws Exception {
        mockMvc.perform(post("/job/" + posting.getJobPostingId() +
                        "/application/" + validUserApplicant.getUid()).with(csrf()))
                .andExpect(status().isOk());
        assertTrue(jobPostingService.hasUserAppliedOrAcceptedForPostedJob(posting.getJobPostingId(), validUserApplicant.getUid()));
        assertEquals(1, jobApplicationRepository.findAll().size());
        mockMvc.perform(post("/job/" + posting.getJobPostingId() +
                        "/application/" + validUserApplicant.getUid())
                        .param("messageApplication", "Second application").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String json = result.getResponse().getContentAsString();
                    assertTrue(json.contains(JOB_ALREADY_APPLIED));
                });
        assertEquals(1, jobApplicationRepository.findAll().size());
    }
}