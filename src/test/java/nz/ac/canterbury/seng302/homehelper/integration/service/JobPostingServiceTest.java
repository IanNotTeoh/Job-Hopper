package nz.ac.canterbury.seng302.homehelper.integration.service;

import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.LocationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.LocationService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;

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
    private Job postableJob1;
    private Job postableJob2;
    private Location validLocation;
    @Autowired
    private LocationService locationService;
    @Autowired
    private JobService jobService;
    @Autowired
    private JobPostingService jobPostingService;
    @Autowired
    private LocationRepository locationRepository;

    @BeforeEach
    void setup() {
        validUser = userRepository.save(new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", "Password123!"));
        renovationRecord = renovationService.addRenovationRecord(new RenovationRecord("Kitchen Upgrade", "New cabinets", validUser));
        postableJob1 = jobService.createJob("testJob", "description", new ArrayList<Room>(), "22/09/2904", renovationRecord);
        postableJob2 = jobService.createJob("otherTestJob", "description 2", new ArrayList<Room>(), "23/09/2904", renovationRecord);
        validLocation = locationService.updateOrAddJobLocationById("Mordheim", "Ostermark", postableJob1.getJobId());
        locationRepository.save(validLocation);
    }

    @Test
    void testCreateJobPosting_PostingInformationValid_PostingIsCreated() {
        locationRepository.save(validLocation);
        locationRepository.save(this.validLocation);
        jobPostingService.createJobPosting(postableJob1, 2, 3, validLocation);
        Assertions.assertFalse(jobPostingService.getJobPostingById(1L).isEmpty());
        Assertions.assertEquals(2, jobPostingService.getJobPostingById(1L).get().getRequestedPeople());
    }

    @Test
    void testFetchJobPostingOfJob_JobHasPosting_PostingIsFetched() {
        Location validLocation = locationService.createJobLocation("Mordheim", "Ostermark");
        jobPostingService.createJobPosting(postableJob1, 9, 11, validLocation);
        Assertions.assertFalse(jobPostingService.getJobPostingByJobId(postableJob1.getJobId()).isEmpty());
        Assertions.assertEquals(9, jobPostingService.getJobPostingByJobId(postableJob1.getJobId()).get().getRequestedPeople());
    }

    @Test
    void testFetchJobPostingsByRecord_RecordHasJobPostings_PostingsAreFetched() throws Exception {
        Location validLocation = locationService.createJobLocation("Mordheim", "Ostermark");
        jobPostingService.createJobPosting(postableJob1, 1, 4, validLocation);
        jobPostingService.createJobPosting(postableJob2, 5, 10, validLocation);
        List<JobPosting> fetchedPostings =
                jobPostingService.getRenovationJob(renovationRecord.getRenovationId());
        Assertions.assertFalse(fetchedPostings.isEmpty());
        Assertions.assertEquals(1, fetchedPostings.getFirst().getJobPostingId());
        Assertions.assertEquals(postableJob1, fetchedPostings.getFirst().getAssociatedJob());
        Assertions.assertEquals(1, fetchedPostings.getFirst().getRequestedPeople());
        Assertions.assertEquals(validLocation, fetchedPostings.getFirst().getLocation());
        Assertions.assertEquals(2, fetchedPostings.getLast().getJobPostingId());
        Assertions.assertEquals(postableJob2, fetchedPostings.getLast().getAssociatedJob());
        Assertions.assertEquals(5, fetchedPostings.getLast().getRequestedPeople());
        Assertions.assertEquals(validLocation, fetchedPostings.getLast().getLocation());
    }

    @Test
    void testFetchJobPostingsByRecord_RecordHasNoPostings_NoPostingsFetched() {
        List<JobPosting> fetchedJobPosting =
                jobPostingService.getRenovationJob(renovationRecord.getRenovationId());
        Assertions.assertTrue(fetchedJobPosting.isEmpty());
    }

    @Test
    void testFindingIfJobIsPosted_JobHasPosting_ReturnsTrue() {
        Location validLocation = locationService.createJobLocation("Mordheim", "Ostermark");
        jobPostingService.createJobPosting(postableJob1, 12, 23, validLocation);
        Assertions.assertTrue(jobPostingService.isJobPosted(postableJob1.getJobId()));
    }

    @Test
    void testFindingIfJobIsPosted_JobNotPosted_ReturnsFalse() {
        Assertions.assertFalse(jobPostingService.isJobPosted(postableJob1.getJobId()));
    }

    @Test
    void testUpdateJobPosting_PostingInformationIsValid_JobPostingIsUpdated() {
        Location validLocation = locationService.createJobLocation("Mordheim", "Ostermark");
        jobPostingService.createJobPosting(postableJob1, 16, 9, validLocation);
        Assertions.assertFalse(jobPostingService.getJobPostingById(1L).isEmpty());
        JobPosting testPosting = jobPostingService.getJobPostingById(1L).get();
        Assertions.assertEquals(16, testPosting.getRequestedPeople());
        testPosting.setRequestedPeople(28);
        jobPostingService.updateJobPosting(testPosting);
        Assertions.assertEquals(28, testPosting.getRequestedPeople());
    }

    @Test
    void testDeleteJobPosting_PostingInformationIsValid_JobPostingIsUpdated() {
        Location validLocation = locationService.createJobLocation("Mordheim", "Ostermark");
        jobPostingService.createJobPosting(postableJob1, 35, 99, validLocation);
        Assertions.assertFalse(jobPostingService.getJobPostingById(1L).isEmpty());
        JobPosting testPosting = jobPostingService.getJobPostingById(1L).get();
        jobPostingService.deleteJobPosting(1L);
        Assertions.assertTrue(jobPostingService.getJobPostingByJobId(postableJob1.getJobId()).isEmpty());
        Assertions.assertTrue(jobPostingService.getRenovationJob(renovationRecord.getRenovationId()).isEmpty());
        Assertions.assertTrue(jobPostingService.getJobPostingById(testPosting.getJobPostingId()).isEmpty());
    }
}
