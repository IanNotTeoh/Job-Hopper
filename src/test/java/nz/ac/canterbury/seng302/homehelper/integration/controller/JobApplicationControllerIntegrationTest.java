package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class JobApplicationControllerIntegrationTest {
    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Grey rat", "Lucy", "lucygreyrat@gmail.com", validUserPassword, 50L);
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
    @MockBean
    private SessionValidator sessionValidator;

    @BeforeEach
    void AllSetup() {
        userRepository.deleteAll();
        jobRepository.deleteAll();
        renovationRepository.deleteAll();
        jobPostingRepository.deleteAll();

        userRepository.save(validUser);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(validUser.getEmail(), validUser.getPassword())
        );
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
        posting.setPointValue(10);

        JobPosting jobPost = jobPostingRepository.save(posting);
        testJob.setJobPosting(jobPost);
        jobRepository.save(testJob);
        return jobPost;
    }

    @Test
    @Transactional
    void testSubmitApplication() throws Exception {
        Mockito.when(sessionValidator.isUserLoggedInCheckinItsOwnData(validUser.getUid()))
                .thenReturn(true);
        JobPosting posting = createJobPosting(validUser);
        mockMvc.perform(post("/job/" + posting.getJobPostingId() +
                        "/application/" + validUser.getUid())
                        .param("messageApplication", "I want to apply"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true)).andDo(result -> System.out.println(result.getResponse().getContentAsString()));
    }

    @Test
    @Transactional
    void testSubmitApplication_whenUserIsNotLoggedIn() throws Exception {
        JobPosting posting = createJobPosting(validUser);
        mockMvc.perform(post("/job/" + posting.getJobPostingId() +
                        "/application/" + validUser.getUid())
                        .param("messageApplication", "I want to apply"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.redirect").value("redirect:/login")).andDo(result -> System.out.println(result.getResponse().getContentAsString()));
    }

    @Test
    @Transactional
    void testSubmitApplication_whenJobIsNotPosted() throws Exception {
        Mockito.when(sessionValidator.isUserLoggedInCheckinItsOwnData(validUser.getUid())).thenReturn(true);
        mockMvc.perform(post("/job/" + "1" +
                        "/application/" + validUser.getUid())
                        .param("messageApplication", "I want to apply"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.redirect").value("redirect:/main")).andDo(result -> System.out.println(result.getResponse().getContentAsString()));
    }

    @Test
    @Transactional
    void testSubmitApplication_whenMessageIsNotValid() throws Exception {
        Mockito.when(sessionValidator.isUserLoggedInCheckinItsOwnData(validUser.getUid()))
                .thenReturn(true);
        JobPosting posting = createJobPosting(validUser);
        mockMvc.perform(post("/job/" + posting.getJobPostingId() +
                        "/application/" + validUser.getUid())
                        .param("messageApplication", "I want to apply".repeat(100)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors.jobApplicationMessageError").value("Job application message must not exceed 150 characters.")).andDo(result -> System.out.println(result.getResponse().getContentAsString()));
    }

    @Test
    @Transactional
    void testSubmitApplication_noMessage() throws Exception {
        Mockito.when(sessionValidator.isUserLoggedInCheckinItsOwnData(validUser.getUid()))
                .thenReturn(true);
        JobPosting posting = createJobPosting(validUser);
        mockMvc.perform(post("/job/" + posting.getJobPostingId() +
                        "/application/" + validUser.getUid()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true)).andDo(result -> System.out.println(result.getResponse().getContentAsString()));
    }
}
