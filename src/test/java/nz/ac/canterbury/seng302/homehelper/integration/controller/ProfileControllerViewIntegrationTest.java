package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.ProfileController;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

import static org.hamcrest.CoreMatchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class ProfileControllerViewIntegrationTest {

    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", validUserPassword, BigDecimal.valueOf(50));
    @Autowired
    private final AuthenticationManager authenticationManager;
    private UserProfile user2;
    private Job createdJob;
    private JobPosting jobPosting;
    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ProfileController profileController;
    @Autowired
    private JobService jobService;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private JobPostingService jobPostingService;
    @Autowired
    private JobApplicationService jobApplicationService;

    @Autowired
    public ProfileControllerViewIntegrationTest(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @BeforeEach
    void resetRepository() {
        userRepository.deleteAll();
        SecurityContextHolder.clearContext();
    }


    @PostConstruct
    public void setup() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    private void saveUser1() {
        UserProfile user = userService.addUser(validUser);
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(validUser.getEmail(),
                        validUserPassword));
        SecurityContextHolder.getContext().setAuthentication(key);
    }

    private void saveUser2() {
        user2 = new UserProfile("Kay", "Smith", "ksmith@gmail.com",
                "P4$$word", BigDecimal.valueOf(50));
        userService.addUser(user2);

    }

    private void addRenovstionAndPostedJobToUser1() {
        RenovationRecord renovationRecord = new RenovationRecord("Home", "this" +
                " is new", validUser);
        renovationService.addRenovationRecord(renovationRecord);
        createdJob = jobService.createJob("job1", "this is a job",
                new ArrayList<>(),
                String.valueOf(LocalDate.now().plusDays(10)), renovationRecord);

        jobPosting = jobPostingService.createJobPosting(createdJob, 2, BigDecimal.ONE);
    }

    @Test
    void ViewUserProfile_NoUserLoggedIn_RedirectToLogin() throws Exception {
        mockMvc.perform(get("/redirect-user-profile"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/login"));
    }

    @Test
    void ViewUserProfile_UserLoggedIn_RedirectToUserProfile() throws Exception {
        saveUser1();

        mockMvc.perform(get("/redirect-user-profile"))
                .andExpect(status().is3xxRedirection()) //redirect to profile 1 since it's the first user
                .andExpect(view().name("redirect:profile/1"));
    }

    @Test
    void TryToViewUserProfile2_UserNotLoggedIn_RedirectedToErrorPage() throws Exception {
        mockMvc.perform(get("/profile/2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", endsWith("/login")));
        userRepository.deleteAll();
    }

    @Test
    void ViewUserProfile1_UserLoggedInIsUser1_User1ProfileShown() throws Exception {
        saveUser1();
        System.out.println(userRepository.findByEmail(SecurityContextHolder.getContext().getAuthentication().getName()).get().getUid());
        mockMvc.perform(get("/profile/1"))
                .andExpect(status().isOk())
                .andExpect(view().name(("userProfile")))
                .andExpect(model().attribute("firstName", validUser.getFirstName()))
                .andExpect(model().attribute("lastName", validUser.getLastName()))
                .andExpect(model().attribute("email", validUser.getEmail()))
                .andExpect(model().attribute("timeStamp", validUser.getCreatedTimestamp()))
                .andExpect(model().attribute("fromJobDetail", false))
                .andExpect(model().attribute("myProfile", true));

    }

    @Test
     void ViewUserProfile1_UserLoggedIn_User2ProfileShown() throws Exception {
        saveUser1();
        saveUser2();
        System.out.println(userRepository.findByEmail(SecurityContextHolder.getContext().getAuthentication().getName()).get().getUid());
        mockMvc.perform(get("/profile/2"))
                .andExpect(status().isOk())
                .andExpect(view().name(("userProfile")))
                .andExpect(model().attribute("firstName", user2.getFirstName()))
                .andExpect(model().attribute("lastName", user2.getLastName()))
                .andExpect(model().attribute("email", user2.getEmail()))
                .andExpect(model().attribute("timeStamp",
                        user2.getCreatedTimestamp()))
                .andExpect(model().attribute("myProfile", false)) // no edit
                .andExpect(model().attribute("fromJobDetail", false)); // not
        // back to renovation page
    }

    @Test
    void ViewUserProfile_FromJobPosting_UserLoggedIn_ApplicantProfileShownWithBackLink() throws Exception {
        saveUser1();
        addRenovstionAndPostedJobToUser1();
        saveUser2();
        jobApplicationService.createApplication(jobPosting.getJobPostingId(),
                "please hire me", user2.getUid());
        String refererUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/local/renovation/job/" + jobPosting.getAssociatedJob().getJobId())
                .build().toUriString();


        mockMvc.perform(get("/profile/" + user2.getUid())
                        .header("Referer", refererUrl))
                .andExpect(status().isOk())
                .andExpect(view().name("userProfile"))
                .andExpect(model().attribute("myProfile", false))
                .andExpect(model().attribute("fromJobDetail", true))
                .andExpect(model().attribute("backLink", refererUrl + "#viewApplicants"));

    }

    @Test
    void ViewUserProfile_FromJobPosting_UserLoggedIn_OwnerJobShownWithoutBackLink_() throws Exception {
        saveUser1();
        addRenovstionAndPostedJobToUser1();
        saveUser2();
        jobApplicationService.createApplication(jobPosting.getJobPostingId(),
                "please hire me", user2.getUid());
        String refererUrl = "/local/renovation/job/" + jobPosting.getAssociatedJob().getJobId();

        mockMvc.perform(get("/profile/" + validUser.getUid())
                        .header("Referer", refererUrl))
                .andExpect(status().isOk())
                .andExpect(view().name("userProfile"))
                .andExpect(model().attribute("myProfile", true))
                .andExpect(model().attribute("fromJobDetail", false))
                .andExpect(model().attribute("backLink", (Object) null));
    }
}


