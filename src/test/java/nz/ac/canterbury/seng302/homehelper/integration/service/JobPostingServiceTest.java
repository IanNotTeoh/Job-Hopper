package nz.ac.canterbury.seng302.homehelper.integration.service;

import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.mail.javamail.JavaMailSender;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest
class JobPostingServiceTest {
    private static final String VALID_USER_PASSWORD = "Password123!";
    private UserProfile currentUserProfile;

    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private JobService jobService;
    @Autowired
    private JobPostingService jobPostingService;
    @Autowired
    private UserService userService;
    @Autowired
    private JobPostingRepository jobPostingRepository;
    @Autowired
    private JobRepository jobRepository;


    public RenovationRecord saveRecord(UserProfile currentUserProfile, int testId) {
        RenovationRecord record1 = new
                RenovationRecord("Record1" + testId, "A record", currentUserProfile);
        renovationService.newRenovationRecord(record1);
        return record1;
    }


    public void saveAndPostJob(RenovationRecord renovationRecord, String name, String description, String date) {
        Job newJob = jobService.createJob(name, description, new ArrayList<>(), date, renovationRecord);
        jobPostingService.createJobPosting(newJob, 2, BigDecimal.valueOf(2));
    }


    @BeforeEach
    void setup() {
        currentUserProfile = userService.getUserByEmail("renconallinttest476459764858523@gmail.com").orElse(null);
        if (currentUserProfile != null &&
                currentUserProfile.getEmail() != null &&
                userRepository.findByEmail(currentUserProfile.getEmail()).isPresent()) {
            return;
        }
        userRepository.deleteAll();

        String uniqueEmail = "renconallinttest476459764858523" + "@gmail.com";
        currentUserProfile = userService.addUser(new UserProfile("Grey rat", "Lucy", uniqueEmail,
                VALID_USER_PASSWORD, BigDecimal.valueOf(50)));
        saveRecord(currentUserProfile, 1);
        RenovationRecord renovationRecord2 = saveRecord(currentUserProfile, 2);
        String tomorrow = LocalDate.now().plusDays(1).toString();
        saveAndPostJob(renovationRecord2, "Cleaning Toilet", "please clean all toilet", tomorrow);
        saveAndPostJob(renovationRecord2, "Cleaning KITCHEN PLODDING", "CLEAN ALL ROOMS", tomorrow);
        saveAndPostJob(renovationRecord2, "painting", "Paint all rooms in the house", tomorrow);
        saveAndPostJob(renovationRecord2, "Flooring", "Flooring of the house kitchen plodding", tomorrow);
        saveAndPostJob(renovationRecord2, "Expire job", "minus 1 day", "03/09/2025");
        userService.updateUser(currentUserProfile);
        currentUserProfile = userService.getUserById(currentUserProfile.getUid()).orElse(null);
    }

    @Test
    void testCreateJobPosting_PostingInformationValid_PostingIsCreated() {
        JobPosting jobPosting = currentUserProfile.getRenovationRecords().get(1).getJobs().get(0).getJobPosting();
        Assertions.assertFalse(jobPostingService.getJobPostingById(jobPosting.getJobPostingId()).isEmpty());
        Assertions.assertEquals(2, jobPostingService.getJobPostingById(jobPosting.getJobPostingId()).get().getRequestedPeople());
    }

    @Test
    void testFetchJobPostingOfJob_JobHasPosting_PostingIsFetched() {
        Job postableJob1 = currentUserProfile.getRenovationRecords().get(1).getJobs().get(0);
        Assertions.assertFalse(jobPostingService.getJobPostingByJobId(postableJob1.getJobId()).isEmpty());
        Assertions.assertEquals(2, jobPostingService.getJobPostingByJobId(postableJob1.getJobId()).get().getRequestedPeople());
    }

    @Test
    void testFetchJobPostingsByRecord_RecordHasJobPostings_PostingsAreFetched() {
        Job postableJob1 = currentUserProfile.getRenovationRecords().get(1).getJobs().get(0);
        Job postableJob2 = currentUserProfile.getRenovationRecords().get(1).getJobs().get(1);
        Location validLocation = new Location(null, "Mordheim", "Ostermark", null, null);
        RenovationRecord renovationRecord2 = currentUserProfile.getRenovationRecords().get(1);
        postableJob2.setLocation(validLocation);
        postableJob2 = jobService.updateJob(postableJob2);
        currentUserProfile = userService.getUserById(currentUserProfile.getUid()).orElse(null);
        List<JobPosting> fetchedPostings = jobPostingService.getRenovationJob(renovationRecord2.getRenovationId());

        Assertions.assertFalse(fetchedPostings.isEmpty());
        Assertions.assertEquals(postableJob1.getJobId(), fetchedPostings.getFirst().getAssociatedJob().getJobId());
        Assertions.assertEquals(2, fetchedPostings.getFirst().getRequestedPeople());
        Assertions.assertEquals(postableJob1.getLocation(), fetchedPostings.getFirst().getAssociatedJob().getLocation());
        Assertions.assertEquals(postableJob2.getJobId(), fetchedPostings.get(1).getAssociatedJob().getJobId());
        Assertions.assertEquals(2, fetchedPostings.get(1).getRequestedPeople());
        Assertions.assertEquals(validLocation.getSuburb(), fetchedPostings.get(1).getAssociatedJob().getLocation().getSuburb());
    }

    @Test
    void testFetchJobPostingsByRecord_RecordHasNoPostings_NoPostingsFetched() {
        RenovationRecord renovationRecord = currentUserProfile.getRenovationRecords().get(0);
        List<JobPosting> fetchedJobPosting = jobPostingService.getRenovationJob(renovationRecord.getRenovationId());
        Assertions.assertTrue(fetchedJobPosting.isEmpty(), "Expected no job " +
                "postings for this renovation" + fetchedJobPosting);
    }

    @Test
    void testFindingIfJobIsPosted_JobHasPosting_ReturnsTrue() {
        Job postableJob1 = currentUserProfile.getRenovationRecords().get(1).getJobs().get(0);
        Assertions.assertTrue(jobPostingService.isJobPosted(postableJob1.getJobId()));
    }

    @Test
    void testFindingIfJobIsPosted_JobNotPosted_ReturnsFalse() {
        RenovationRecord renovationRecord2 = currentUserProfile.getRenovationRecords().get(1);
        jobService.createJob("name", "desc", new ArrayList<>(),
                String.valueOf(LocalDate.now().plusDays(1)), renovationRecord2);
        currentUserProfile = userService.getUserById(currentUserProfile.getUid()).orElse(null);
        if (currentUserProfile != null) {
            Job postableJob = currentUserProfile.getRenovationRecords().get(1).getJobs().get(5);
            Assertions.assertFalse(jobPostingService.isJobPosted(postableJob.getJobId()));
        }
    }

    @Test
    void testUpdateJobPosting_PostingInformationIsValid_JobPostingIsUpdated() {
        JobPosting jobPosting = currentUserProfile.getRenovationRecords().get(1).getJobs().get(0).getJobPosting();
        Assertions.assertFalse(jobPostingService.getJobPostingById(jobPosting.getJobPostingId()).isEmpty());
        JobPosting testPosting = jobPostingService.getJobPostingById(jobPosting.getJobPostingId()).get();
        Assertions.assertEquals(2, testPosting.getRequestedPeople());
        testPosting.setRequestedPeople(28);
        jobPostingService.updateJobPosting(testPosting);
        Assertions.assertEquals(28, testPosting.getRequestedPeople());
        currentUserProfile = userService.getUserById(currentUserProfile.getUid()).orElse(null);
    }

    @Test
    void jobPostingSearch_givenNoQuery_returnsOnlyNonExpiredJobs() {
        Page<JobPosting> jobPostings = jobPostingService.getAllJobPostings(0, 6, "");
        Assertions.assertFalse(jobPostings.getContent().isEmpty());
        Assertions.assertEquals(jobPostingRepository.findAll().size() - 1, jobPostings.getTotalElements());
        Assertions.assertTrue(jobPostings.getContent().stream().map(jobPosting -> jobPosting.getAssociatedJob().getDueDate()).allMatch(dueDate -> dueDate == null || !dueDate.isBefore(LocalDate.now())));
    }

    @Test
    void jobPostingSearch_givenLowercaseQuery_returnsMatchingJobs() {
        Page<JobPosting> jobPostings = jobPostingService.getAllJobPostings(0, 6, "plodding");
        Assertions.assertFalse(jobPostings.getContent().isEmpty());
        Assertions.assertEquals(2, jobPostings.getTotalElements());
        Assertions.assertTrue(jobPostings.getContent().stream().map(jobPosting -> jobPosting.getAssociatedJob().getDueDate()).allMatch(dueDate -> dueDate == null || !dueDate.isBefore(LocalDate.now())));
    }

    @Test
    void jobPostingSearch_givenUppercaseQuery_returnsMatchingJobs() {
        currentUserProfile = userService.getUserById(currentUserProfile.getUid()).orElse(null);
        Page<JobPosting> jobPostings = jobPostingService.getAllJobPostings(0, 6, "CLEAN");
        Assertions.assertFalse(jobPostings.getContent().isEmpty());
        Assertions.assertEquals(2, jobPostings.getTotalElements());
        Assertions.assertTrue(jobPostings.getContent().stream().map(jobPosting -> jobPosting.getAssociatedJob().getDueDate()).allMatch(dueDate -> dueDate == null || !dueDate.isBefore(LocalDate.now())));
        List<String> jobDescription = jobPostings.getContent().stream()
                .map(jp -> jp.getAssociatedJob().getDescription())
                .toList();
        Assertions.assertTrue(
                jobDescription.stream().anyMatch(desc -> desc.toLowerCase().contains("clean"))
        );
    }

    @Test
    void jobPostingSearch_givenDescriptionQuery_returnsMatchingJob() {
        Page<JobPosting> jobPostings = jobPostingService.getAllJobPostings(0, 6, "please clean all toilet");
        Assertions.assertFalse(jobPostings.getContent().isEmpty());
        Assertions.assertEquals(1, jobPostings.getTotalElements());
        List<String> jobDescription = jobPostings.getContent().stream()
                .map(jp -> jp.getAssociatedJob().getDescription())
                .toList();
        Assertions.assertTrue(jobDescription.contains("PLEASE CLEAN ALL " +
                "TOILET") || jobDescription.contains("please clean all " +
                "toilet"));

    }

    @Test
    void jobPostingSearch_givenExpiredJobTitle_returnsNoResults() {
        Page<JobPosting> jobPostings = jobPostingService.getAllJobPostings(0, 6, "minus 1 day");
        Assertions.assertTrue(jobPostings.getContent().isEmpty());
    }

    @Test
    void jobPostingSearch_sameNameOneCompleted_returnsOnlyOpen() {
        RenovationRecord renovationRecord2 = currentUserProfile.getRenovationRecords().get(1);
        String jobName = "Duplicate Job Name";

        Job activeJob = new Job(jobName, "active job", LocalDate.now().plusDays(7), renovationRecord2);
        jobRepository.save(activeJob);
        jobPostingService.createJobPosting(activeJob, 1, BigDecimal.ONE);

        Job completedJob = new Job(jobName, "completed job", LocalDate.now().plusDays(7), renovationRecord2);
        completedJob.setCompleted(true);
        jobRepository.save(completedJob);
        jobPostingService.createJobPosting(completedJob, 1, BigDecimal.ONE);

        Page<JobPosting> page = jobPostingService.getAllJobPostings(0, 10, jobName);

        Assertions.assertEquals(1, page.getTotalElements()); // only the active job returned
        JobPosting jobReturned = page.getContent().getFirst();
        Assertions.assertEquals(activeJob.getJobId(), jobReturned.getAssociatedJob().getJobId());
        Assertions.assertFalse(jobReturned.getAssociatedJob().getCompleted());
    }

    @Test
    void jobPostingSearch_onlyCompletedMatch_returnsNoResults() {
        RenovationRecord renovationRecord2 = currentUserProfile.getRenovationRecords().get(1);
        String jobName = "Completed Job";
        Job completedJob = new Job(jobName, "only completed job", LocalDate.now().plusDays(3), renovationRecord2);
        completedJob.setCompleted(true);
        jobRepository.save(completedJob);
        jobPostingService.createJobPosting(completedJob, 1, BigDecimal.ONE);

        Page<JobPosting> page = jobPostingService.getAllJobPostings(0, 10, jobName);
        Assertions.assertTrue(page.isEmpty());
    }

    @Test
    void jobPostingSearch_noCompletedJobsReturned() {
        Page<JobPosting> jobPostings = jobPostingService.getAllJobPostings(0, 1000, ""); // large page size
        for (JobPosting jp : jobPostings.getContent()) {
            Assertions.assertFalse(jp.getAssociatedJob().getCompleted());
        }
    }
}
