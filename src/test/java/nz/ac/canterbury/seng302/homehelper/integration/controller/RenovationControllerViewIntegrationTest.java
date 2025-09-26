package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.controller.RenovationRecordController;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.ModelAndView;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_CLASS)
class RenovationControllerViewIntegrationTest {

    private static final String VALID_USER_PASSWORD = "Password123!";

    private UserProfile currentUserProfile;
    private UserProfile otherUserProfile;

    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private JavaMailSender javaMailSender;
    @MockBean
    private SessionValidator sessionValidator;
    @Autowired
    private RenovationRecordController renovationRecordController;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JobRepository jobRepository;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private UserService userService;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JobPostingRepository postingRepository;


    public void saveRenovationWithJobs(UserProfile userProfile) {
        RenovationRecord renovationRecord = new RenovationRecord("Name", "Description", userProfile);
        renovationRecord.setPublicity(true);
        Room room1 = new Room("room1", renovationRecord);
        Room room2 = new Room("room2", renovationRecord);
        Room room3 = new Room("room3", renovationRecord);
        List<Room> rooms = List.of(room1, room2, room3);
        renovationRecord.setRoomsList(rooms);

        renovationRecord = renovationService.newRenovationRecord(renovationRecord);
        for (int i = 1; i <= 25; i++) {
            Job job = new Job("Test Job " + i, "description", null, renovationRecord);
            Job savedJob = jobRepository.save(job);
            renovationRecord.addJob(savedJob);
        }
        renovationService.updateRenovationRecord(renovationRecord);
    }


    private UserProfile saveUser(UserProfile userProfile) {
        if (userProfile != null &&
                userProfile.getEmail() != null &&
                userRepository.findByEmail(userProfile.getEmail()).isPresent()) {
            return null;
        }

        String uniqueEmail = "renconvieinttest+" + java.util.UUID.randomUUID() + "@gmail.com";
        userProfile = userRepository.save(new UserProfile("Grey rat", "Lucy", uniqueEmail, VALID_USER_PASSWORD, BigDecimal.valueOf(50)));
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                userProfile.getEmail(), VALID_USER_PASSWORD, List.of(new SimpleGrantedAuthority("ROLE_USER"))));

        saveRenovationWithJobs(userProfile);
        userProfile = userService.getUserById(userProfile.getUid()).orElse(null);

        return userProfile;
    }


    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationRecordController).build();
        currentUserProfile = saveUser(currentUserProfile);
        otherUserProfile = saveUser(otherUserProfile);
    }


    @Test
    void testViewRecord_ValidUserAndRecord_ReturnsRecordPage() throws Exception {
        RenovationRecord renovationRecord = currentUserProfile.getRenovationRecords().getFirst();
        when(sessionValidator.isUserLoggedIn(currentUserProfile.getUid())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(currentUserProfile.getUid(), renovationRecord.getRenovationId())).thenReturn(true);
        mockMvc.perform(get("/renovation/" + currentUserProfile.getUid() + "/view/" + renovationRecord.getRenovationId())
                        .param("pageNo", "1")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("viewRenovation"))
                .andExpect(model().attribute("name", renovationRecord.getName()))
                .andExpect(model().attribute("description", renovationRecord.getDescription()))
                .andExpect(model().attribute("userId", currentUserProfile.getUid().intValue()))
                .andExpect(model().attribute("pageNo", 1))
                .andExpect(model().attribute("userId", currentUserProfile.getUid().intValue()));
    }

    @Test
    void testViewRecord_UserNotLoggedIn_RedirectToLoginPage() throws Exception {
        when(sessionValidator.isUserLoggedIn(anyLong())).thenReturn(false);
        mockMvc.perform(get("/renovation/1/view/1")).andExpect(view().name("loggedInError"));
    }

    @Test
    void testPagination_PageOutOfRange_NotFoundPage() throws Exception {
        when(sessionValidator.isUserLoggedIn(currentUserProfile.getUid())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(eq(currentUserProfile.getUid()), anyLong()))
                .thenReturn(true);
        RenovationRecord renovationRecord = currentUserProfile.getRenovationRecords().getFirst();
        mockMvc.perform(get("/renovation/" + currentUserProfile.getUid() + "/view/" + renovationRecord.getRenovationId())
                        .param("pageNo", "10")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("notFound"));
    }

    @Test
    void testPagination_InvalidNegativePage_NotFoundPage() throws Exception {
        when(sessionValidator.isUserLoggedIn(currentUserProfile.getUid())).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(eq(currentUserProfile.getUid()), anyLong()))
                .thenReturn(true);
        RenovationRecord renovationRecord = currentUserProfile.getRenovationRecords().getFirst();
        mockMvc.perform(get("/renovation/" + currentUserProfile.getUid() + "/view/" + renovationRecord.getRenovationId())
                        .param("pageNo", "-1")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("notFound"));
    }

    @Test
    void testIsFromSearch_ViewRecordFromSearchResult_FromSearchIsTrue() throws Exception {
        RenovationRecord publicRecord1 = new RenovationRecord("user 1 public record", "its public", currentUserProfile);
        publicRecord1.setPublicity(true);
        when(sessionValidator.isUserLoggedIn(currentUserProfile.getUid())).thenReturn(true);
        RenovationRecord renovationRecord = renovationService.addRenovationRecord(publicRecord1);
        mockMvc.perform(get("/renovation/" + currentUserProfile.getUid() + "/view/" + renovationRecord.getRenovationId())
                        .param("pageNo", "0")
                        .param("pageSize", "6")
                        .param("browsePageNo", "5")
                        .param("browsePageSize", "5"))
                .andExpect(status().isOk())
                .andExpect(view().name("viewRenovation"))
                .andExpect(model().attribute("name", renovationRecord.getName()))
                .andExpect(model().attribute("description", renovationRecord.getDescription()))
                .andExpect(model().attribute("userId", currentUserProfile.getUid().intValue()))
                .andExpect(model().attribute("pageNo", 0))
                .andExpect(model().attribute("userId", currentUserProfile.getUid().intValue()))
                .andExpect(model().attribute("fromSearch", true));
    }

    @Test
    void testUserOwnRecords_ViewOtherUserProfilePublicRecordThatUser1DoesNotOwn_UserOwnsRecordIsFalse() throws Exception {
        RenovationRecord renovationRecord = currentUserProfile.getRenovationRecords().getFirst();
        Job firstJob = jobRepository.findAllJobsByRecord(renovationRecord.getRenovationId()).get().getFirst();
        JobPosting jobPosting = new JobPosting();
        jobPosting.setPointValue(BigDecimal.TEN);
        jobPosting.setAssociatedJob(firstJob);
        postingRepository.save(jobPosting);
        when(sessionValidator.isUserLoggedIn(otherUserProfile.getUid())).thenReturn(true);

        mockMvc.perform(get("/renovation/" + otherUserProfile.getUid() + "/view/" + renovationRecord.getRenovationId())
                        .param("pageNo", "1")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("viewRenovation"))
                .andExpect(model().attribute("name", renovationRecord.getName()))
                .andExpect(model().attribute("description", renovationRecord.getDescription()))
                .andExpect(model().attribute("userId", otherUserProfile.getUid().intValue()))
                .andExpect(model().attribute("pageNo", 1))
                .andExpect(model().attribute("userOwnsRecord", false));
    }

    @Test
    void testJobVisibility_ViewOtherUserProfilePublicRecordThatUser1DoesNotOwn_PrivateJobsNotShown() throws Exception {
        RenovationRecord renovationRecord = currentUserProfile.getRenovationRecords().getFirst();
        Job secondJob = jobRepository.findAllJobsByRecord(renovationRecord.getRenovationId()).get().get(1);
        JobPosting jobPosting = new JobPosting();
        jobPosting.setPointValue(BigDecimal.TEN);
        jobPosting.setAssociatedJob(secondJob);
        postingRepository.save(jobPosting);

        when(sessionValidator.isUserLoggedIn(otherUserProfile.getUid())).thenReturn(true);
        Assertions.assertEquals(25, renovationRecord.getJobs().size());
        MvcResult result = mockMvc.perform(get("/renovation/" + otherUserProfile.getUid() + "/view/" + renovationRecord.getRenovationId())
                        .param("pageNo", "0")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("viewRenovation"))
                .andExpect(model().attribute("userOwnsRecord", false))
                .andReturn();

        ModelAndView modelAndView = result.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        Page<Job> jobsPage = (Page<Job>) modelAndView.getModel().get("renovationJobs");
        Assertions.assertNotNull(jobsPage);
        List<Job> jobsList = jobsPage.getContent();
        Assertions.assertEquals(1, jobsList.size());
    }
}