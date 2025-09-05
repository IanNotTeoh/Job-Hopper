package nz.ac.canterbury.seng302.homehelper.integration.controller;

import org.junit.jupiter.api.Assertions;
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
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
 class ProfileControllerViewIntegrationTest {

    private final String validUserPassword = "Password123!";
    private final UserProfile validUser = new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", validUserPassword, BigDecimal.valueOf(50));
    @Autowired
    private final AuthenticationManager authenticationManager;
    private UserProfile user2;
    private Job createdJob;
    private JobPosting jobPosting;
    @Autowired
    private AuthenticationManager authenticationManager;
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

    @BeforeEach
    void setup() {
        SecurityContextHolder.clearContext();
    }

    private UserProfile saveUser1() {
        validUser.grantAuthority("ROLE_USER");
        UserProfile user = userService.addUser(validUser);
        Authentication key = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getEmail(), validUserPassword));
        SecurityContextHolder.getContext().setAuthentication(key);
        return user;
    }

    private UserProfile saveUser2() {
        UserProfile user2 = new UserProfile("Kay", "Smith", "ksmith@gmail.com", "P4$$word", BigDecimal.valueOf(50));
        user2.grantAuthority("ROLE_USER");
        return userService.addUser(user2);
    }

    private JobPosting addRenovstionAndPostedJobToUser1(UserProfile user) {
        RenovationRecord renovationRecord = new RenovationRecord("Home", "this is new", user);

    private void addRenovstionAndPostedJobToUser1() {
        RenovationRecord renovationRecord = new RenovationRecord("Home", "this" +
                " is new", validUser);
        renovationService.addRenovationRecord(renovationRecord);
        Job createdJob = jobService.createJob("job1", "this is a job", new ArrayList<>(), String.valueOf(LocalDate.now().plusDays(10)), renovationRecord);
        return jobPostingService.createJobPosting(createdJob, 2, 1);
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
        UserProfile savedUser = saveUser1();

        mockMvc.perform(get("/redirect-user-profile"))
                .andExpect(status().is3xxRedirection()) //redirect to profile 1 since it's the first user
                .andExpect(view().name("redirect:profile/" + savedUser.getUid()));
    }

    @Test
     void TryToViewUserProfile2_UserNotLoggedIn_RedirectedToErrorPage() throws Exception {
        MvcResult result = mockMvc.perform(get("/profile/999"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        String redirectedUrl = result.getResponse().getRedirectedUrl();
        Assertions.assertTrue(redirectedUrl != null && redirectedUrl.endsWith("/login"));
    }

    @Test
     void ViewUserProfile1_UserLoggedInIsUser1_User1ProfileShown() throws Exception {
        UserProfile savedUser = saveUser1();

        System.out.println(userRepository.findByEmail(SecurityContextHolder.getContext().getAuthentication().getName()).get().getUid());
        mockMvc.perform(get("/profile/" + savedUser.getUid()))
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
        UserProfile savedUser = saveUser2();
        System.out.println(userRepository.findByEmail(SecurityContextHolder.getContext().getAuthentication().getName()).get().getUid());
        mockMvc.perform(get("/profile/" + savedUser.getUid()))
                .andExpect(status().isOk())
                .andExpect(view().name(("userProfile")))
                .andExpect(model().attribute("firstName", savedUser.getFirstName()))
                .andExpect(model().attribute("lastName", savedUser.getLastName()))
                .andExpect(model().attribute("email", savedUser.getEmail()))
                .andExpect(model().attribute("timeStamp",
                        savedUser.getCreatedTimestamp()))
                .andExpect(model().attribute("myProfile", false)) // no edit
                .andExpect(model().attribute("fromJobDetail", false)); // not
        // back to renovation page
    }

    @Test
     void ViewUserProfile_FromJobPosting_UserLoggedIn_ApplicantProfileShownWithBackLink() throws Exception {
        UserProfile jobOwner = saveUser1();
        JobPosting jobPosting = addRenovstionAndPostedJobToUser1(jobOwner);
        UserProfile applicant = saveUser2();
        jobApplicationService.createApplication(jobPosting.getJobPostingId(), "please hire me", applicant.getUid());
        String refererUrl = "/local/renovation/job/" + jobPosting.getAssociatedJob().getJobId();

        mockMvc.perform(get("/profile/" + applicant.getUid())
                        .header("Referer", refererUrl))
                .andExpect(status().isOk())
                .andExpect(view().name("userProfile"))
                .andExpect(model().attribute("myProfile", false))
                .andExpect(model().attribute("fromJobDetail", true))
                .andExpect(model().attribute("backLink", refererUrl + "#viewApplicants"));

    }

    @Test
     void ViewUserProfile_FromJobPosting_UserLoggedIn_OwnerJobShownWithoutBackLink_() throws Exception {
        UserProfile jobOwner = saveUser1();
        JobPosting jobPosting = addRenovstionAndPostedJobToUser1(jobOwner);
        UserProfile applicant = saveUser2();
        jobApplicationService.createApplication(jobPosting.getJobPostingId(), "please hire me", applicant.getUid());
        String refererUrl = "/local/renovation/job/" + jobPosting.getAssociatedJob().getJobId();

        mockMvc.perform(get("/profile/" + jobOwner.getUid())
                        .header("Referer", refererUrl))
                .andExpect(status().isOk())
                .andExpect(view().name("userProfile"))
                .andExpect(model().attribute("myProfile", true))
                .andExpect(model().attribute("fromJobDetail", false))
                .andExpect(model().attribute("backLink", refererUrl));
    }
}


