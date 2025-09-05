package nz.ac.canterbury.seng302.homehelper.integration.service;

import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class JobPostingServiceTest {
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RenovationService renovationService;
    private UserProfile validUser;
    private RenovationRecord renovationRecord;
    private RenovationRecord renovationRecord2;
    private Job postableJob1;
    private Job postableJob2;
    private Location validLocation;
    @Autowired
    private JobService jobService;
    @Autowired
    private JobPostingService jobPostingService;
    @Autowired
    private JobPostingRepository jobPostingRepository;
    @Autowired
    private JobRepository jobRepository;

    @BeforeEach
    void setup() {
        jobPostingRepository.deleteAll();
        jobRepository.deleteAll();
        validUser = userRepository.save(new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", "Password123!", BigDecimal.valueOf(50)));
        renovationRecord = renovationService.addRenovationRecord(new RenovationRecord("Kitchen Upgrade", "New cabinets", validUser));
        postableJob1 = jobService.createJob("testJob", "description", new ArrayList<Room>(), "22/09/2904", renovationRecord);
        postableJob2 = jobService.createJob("otherTestJob", "description 2", new ArrayList<Room>(), "23/09/2904", renovationRecord);
        this.validLocation = new Location(null, "Mordheim", "Ostermark", null, null);
        renovationRecord2 =
                renovationService.addRenovationRecord(new RenovationRecord("Kitchen Upgrade", "New cabinets", validUser));

        Job job1 = new Job("Cleaning Toilet", "please clean all toilet",
                LocalDate.now().plusDays(1), renovationRecord2);
        jobRepository.save(job1);
        jobPostingService.createJobPosting(job1, 1, BigDecimal.valueOf(2));

        Job job2 = new Job("Cleaning KITCHEN", "CLEAN ALL ROOMS",
                LocalDate.now().plusDays(1), renovationRecord2);
        jobRepository.save(job2);
        jobPostingService.createJobPosting(job2, 1, BigDecimal.valueOf(2));

        Job job3 = new Job("painting", "Paint all rooms in the house",
                LocalDate.now().plusDays(1), renovationRecord2);
        jobRepository.save(job3);
        jobPostingService.createJobPosting(job3, 1, BigDecimal.valueOf(2));

        Job job4 = new Job("Flooring", "Flooring of the house kitchen",
                LocalDate.now().plusDays(1), renovationRecord2);
        jobRepository.save(job4);
        jobPostingService.createJobPosting(job4, 1, BigDecimal.valueOf(2));

        Job job5Exp = new Job("Expire job", "minus 1 day",
                LocalDate.now().minusDays(1), renovationRecord2);
        jobRepository.save(job5Exp);
        jobPostingService.createJobPosting(job5Exp, 1, BigDecimal.valueOf(2));
    }

    @Test
    void testCreateJobPosting_PostingInformationValid_PostingIsCreated() {
        JobPosting jobPosting = jobPostingService.createJobPosting(postableJob1, 2, BigDecimal.valueOf(3));
        Assertions.assertFalse(jobPostingService.getJobPostingById(jobPosting.getJobPostingId()).isEmpty());
        Assertions.assertEquals(2, jobPostingService.getJobPostingById(jobPosting.getJobPostingId()).get().getRequestedPeople());
    }

    @Test
    void testFetchJobPostingOfJob_JobHasPosting_PostingIsFetched() {
        jobPostingService.createJobPosting(postableJob1, 9, BigDecimal.valueOf(11));
        Assertions.assertFalse(jobPostingService.getJobPostingByJobId(postableJob1.getJobId()).isEmpty());
        Assertions.assertEquals(9, jobPostingService.getJobPostingByJobId(postableJob1.getJobId()).get().getRequestedPeople());
    }

    @Test
    void testFetchJobPostingsByRecord_RecordHasJobPostings_PostingsAreFetched() {
        postableJob2.setLocation(validLocation);
        postableJob2 = jobService.updateJob(postableJob2);
        jobPostingService.createJobPosting(postableJob1, 1, BigDecimal.valueOf(4));
        jobPostingService.createJobPosting(postableJob2, 5, BigDecimal.TEN);
        List<JobPosting> fetchedPostings =
                jobPostingService.getRenovationJob(renovationRecord.getRenovationId());
        Assertions.assertFalse(fetchedPostings.isEmpty());
        Assertions.assertEquals(postableJob1.getJobId(), fetchedPostings.getFirst().getAssociatedJob().getJobId());
        Assertions.assertEquals(1, fetchedPostings.getFirst().getRequestedPeople());
        Assertions.assertEquals(postableJob1.getLocation(), fetchedPostings.getFirst().getAssociatedJob().getLocation());
        Assertions.assertEquals(postableJob2.getJobId(), fetchedPostings.getLast().getAssociatedJob().getJobId());
        Assertions.assertEquals(5, fetchedPostings.getLast().getRequestedPeople());
        Assertions.assertEquals(validLocation.getSuburb(), fetchedPostings.getLast().getAssociatedJob().getLocation().getSuburb());
    }

    @Test
    void testFetchJobPostingsByRecord_RecordHasNoPostings_NoPostingsFetched() {
        List<JobPosting> fetchedJobPosting =
                jobPostingService.getRenovationJob(renovationRecord.getRenovationId());
        Assertions.assertTrue(fetchedJobPosting.isEmpty(), "Expected no job " +
                "postings for this renovation" + fetchedJobPosting);
    }

    @Test
    void testFindingIfJobIsPosted_JobHasPosting_ReturnsTrue() {
        jobPostingService.createJobPosting(postableJob1, 12, BigDecimal.valueOf(23));
        Assertions.assertTrue(jobPostingService.isJobPosted(postableJob1.getJobId()));
    }

    @Test
    void testFindingIfJobIsPosted_JobNotPosted_ReturnsFalse() {
        Assertions.assertFalse(jobPostingService.isJobPosted(postableJob1.getJobId()));
    }

    @Test
    void testUpdateJobPosting_PostingInformationIsValid_JobPostingIsUpdated() {
        JobPosting jobposting = jobPostingService.createJobPosting(postableJob1, 16, BigDecimal.valueOf(9));
        Assertions.assertFalse(jobPostingService.getJobPostingById(jobposting.getJobPostingId()).isEmpty());
        JobPosting testPosting = jobPostingService.getJobPostingById(jobposting.getJobPostingId()).get();
        Assertions.assertEquals(16, testPosting.getRequestedPeople());
        testPosting.setRequestedPeople(28);
        jobPostingService.updateJobPosting(testPosting);
        Assertions.assertEquals(28, testPosting.getRequestedPeople());
    }

    @Test
    void jobPostingSearch_givenNoQuery_returnsOnlyNonExpiredJobs() {
        Page<JobPosting> jobPostings = jobPostingService.getAllJobPostings(0, 6, "");
        Assertions.assertFalse(jobPostings.getContent().isEmpty());
        Assertions.assertEquals(4, jobPostings.getTotalElements());
        Assertions.assertTrue(jobPostings.getContent().stream().map(jobPosting -> jobPosting.getAssociatedJob().getDueDate()).allMatch(dueDate -> dueDate == null || !dueDate.isBefore(LocalDate.now())));
    }

    @Test
    void jobPostingSearch_givenLowercaseQuery_returnsMatchingJobs() {
        Page<JobPosting> jobPostings = jobPostingService.getAllJobPostings(0, 6, "kitchen");
        Assertions.assertFalse(jobPostings.getContent().isEmpty());
        Assertions.assertEquals(2, jobPostings.getTotalElements());
        Assertions.assertTrue(jobPostings.getContent().stream().map(jobPosting -> jobPosting.getAssociatedJob().getDueDate()).allMatch(dueDate -> dueDate == null || !dueDate.isBefore(LocalDate.now())));
    }

    @Test
    void jobPostingSearch_givenUppercaseQuery_returnsMatchingJobs() {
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
