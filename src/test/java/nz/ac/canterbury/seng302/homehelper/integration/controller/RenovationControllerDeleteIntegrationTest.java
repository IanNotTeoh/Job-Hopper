package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.controller.RenovationRecordController;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.*;
import nz.ac.canterbury.seng302.homehelper.service.JobApplicationService;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.ModelAndView;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class RenovationControllerDeleteIntegrationTest {

    private static final String VALID_USER_PASSWORD = "Password123!";
    @Autowired
    private final AuthenticationManager authenticationManager;
    private UserProfile currentUserProfile;
    private Long userId;
    @Autowired
    private RenovationRepository renovationRepository;
    @Autowired
    private JobPostingRepository jobPostingRepository;
    @Autowired
    private JobApplicationRepository jobApplicationRepository;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private RenovationRecordController renovationRecordController;
    @Autowired
    private JobRepository jobRepository;
    @Autowired
    private JobPostingService jobPostingService;
    @Autowired
    private JobApplicationService jobApplicationService;
    @MockBean
    private JavaMailSender javaMailSender;

    @Autowired
    private RenovationControllerDeleteIntegrationTest(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationRecordController).build();
        if (currentUserProfile != null &&
                currentUserProfile.getEmail() != null &&
                userRepository.findByEmail(currentUserProfile.getEmail()).isPresent()) {
            return;
        }

        String uniqueEmail = "rencondelinttest+" + java.util.UUID.randomUUID() + "@gmail.com";
        currentUserProfile = userService.addUser(new UserProfile("Grey rat", "Lucy", uniqueEmail, VALID_USER_PASSWORD, BigDecimal.valueOf(50)));
        userId = currentUserProfile.getUid();
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                currentUserProfile.getEmail(), VALID_USER_PASSWORD, List.of(new SimpleGrantedAuthority("ROLE_USER"))));
    }

    public RenovationRecord saveRecords(UserProfile userProfile) {
        RenovationRecord record1 = new RenovationRecord("newRecord" + java.util.UUID.randomUUID(),
                "A record", userProfile);
        Room room1 = new Room("room1", record1);
        Room room2 = new Room("room2", record1);
        Room room3 = new Room("room3", record1);
        List<Room> rooms = List.of(room1, room2, room3);

        record1.setRoomsList(rooms);

        renovationService.newRenovationRecord(record1);
        return record1;
    }

    @Test
    void DeleteRenovation_UserIsInvalid_LoginErrorShown() throws Exception {
        mockMvc.perform(post("/renovation/2/delete/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("loggedInError"));
    }

    @Test
    void DeleteRenovation_UserIsValid_DeleteRenovation() throws Exception {
        RenovationRecord userRecord = saveRecords(currentUserProfile);

        Assertions.assertNotNull(renovationService.getRenovationRecordById(userRecord.getRenovationId()));
        MvcResult result = mockMvc.perform(post("/renovation/" + userId + "/delete/" + userRecord.getRenovationId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/redirect-all-renovations"))
                .andReturn();
        ModelAndView modelAndView = result.getModelAndView();
        Assertions.assertNotNull(modelAndView);
        List<RenovationRecord> modelRecords = (List<RenovationRecord>) modelAndView.getModel().get("navRenovationRecords");
        Assertions.assertNull(modelRecords);
        Assertions.assertNull(renovationService.getRenovationRecordByNameAndId("Record1", 1));
    }

    @Test
    void deletingRenovationRecord_cascadesToJobsAndApplications() {
        long beforeRenovations = renovationRepository.count();
        long beforeJobs = jobRepository.count();
        long beforePostings = jobPostingRepository.count();
        long beforeApplications = jobApplicationRepository.count();

        RenovationRecord records = new RenovationRecord("Record1", "A record", currentUserProfile);
        records = renovationService.addRenovationRecord(records);

        Job job = new Job("Job1", "This is a description",
                LocalDate.now().plusDays(1L), records);
        records.addJob(job);
        renovationService.updateRenovationRecord(records);
        jobRepository.save(job);
        JobPosting jobPosting = jobPostingService.createJobPosting(job, 2, BigDecimal.valueOf(3));
        jobApplicationService.createApplication(jobPosting.getJobPostingId(), "message", currentUserProfile.getUid());

        assertEquals(beforeJobs + 1, jobRepository.count());
        assertEquals(beforePostings + 1, jobPostingRepository.count());
        assertEquals(beforeApplications + 1, jobApplicationRepository.count());

        renovationService.deleteRenovationRecord(records.getRenovationId());

        assertEquals(beforeRenovations, renovationRepository.count());
        assertEquals(beforeJobs, jobRepository.count());
        assertEquals(beforePostings, jobPostingRepository.count());
        assertEquals(beforeApplications, jobApplicationRepository.count());
    }

}
