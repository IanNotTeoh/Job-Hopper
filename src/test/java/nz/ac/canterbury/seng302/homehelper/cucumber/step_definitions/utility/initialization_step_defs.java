package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility;

import io.cucumber.java.en.Given;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility.StepUtils.parseCsv;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class initialization_step_defs {
    @Autowired
    private RenovationService renovationService;
    @Autowired
    private JobPostingService jobPostingService;
    @Autowired
    private JobApplicationService jobApplicationService;
    @Autowired
    private UserService userService;
    @Autowired
    private JobService jobService;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private CucumberTestContext cucumberTestContext;

    @Given("I am logged in as a user")
    public void i_am_logged_in_as_a_user() {
        cucumberTestContext.currentUser = new UserProfile("TestUser", "Test", "test" + cucumberTestContext.testEmailCounter + "@example.com", "Password123!", BigDecimal.valueOf(50));
        cucumberTestContext.currentUser = userService.addUser(cucumberTestContext.currentUser);

        var authToken = new UsernamePasswordAuthenticationToken(cucumberTestContext.currentUser.getEmail(), "Password123!");
        var authentication = authenticationManager.authenticate(authToken);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        cucumberTestContext.testEmailCounter = cucumberTestContext.testEmailCounter + 1;
    }

    @Given("I have a renovation record")
    public void i_have_a_renovation_record() {
        cucumberTestContext.currentRenovation = renovationService.newRenovationRecord(new RenovationRecord("Test Renovation", "A renovation description", cucumberTestContext.currentUser));
    }

    @Given("the renovation record has a job")
    public void the_renovation_record_has_a_job() {
        List<Room> roomsList = new ArrayList<>();

        String jobName = "Test Job";
        String jobDescription = "Test job description";
        String dueDate = LocalDate.now().plusDays(10).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        cucumberTestContext.currentJob = jobService.createJob(jobName, jobDescription, roomsList, dueDate, cucumberTestContext.currentRenovation);
    }

    @Given("the tags {string} exists")
    public void the_tags_exists(String csvTags) {
        List<String> tags = parseCsv(csvTags);
        for (String tag : tags) {
            jobService.saveTag(jobService.createTag(tag));
        }
        cucumberTestContext.currentJob = jobService.getOneJob(cucumberTestContext.currentJob.getJobId()).orElseThrow();
    }

    @Given("the job already has five tags")
    public void theJobAlreadyHasFiveTags() {
        List<String> tags = List.of("plumbing", "electrical", "kitchen", "painting", "flooring");
        for (String tag : tags) {
            Tag savedTag = jobService.saveTag(jobService.createTag(tag));
            if (!cucumberTestContext.currentJob.getTags().contains(savedTag)) {
                jobService.addTagToJob(savedTag, cucumberTestContext.currentJob);
            }
        }
        cucumberTestContext.currentJob = jobService.getOneJob(cucumberTestContext.currentJob.getJobId()).orElseThrow();
    }

    @Given("there is a posted job")
    public void thereIsAPostedJob() {
        RenovationRecord renovation = new RenovationRecord("Test", "Description", cucumberTestContext.currentUser);
        renovationService.updateRenovationRecord(renovation);
        Job job = new Job("Job", "Description", LocalDate.of(2030, 12, 12), renovation);
        Location location = new Location(null, "Suburb", "City", null, null);
        job.setLocation(location);
        jobService.updateJob(job);
        cucumberTestContext.postedJob = jobPostingService.createJobPosting(job, 1, BigDecimal.ONE);
    }

    @Given("the job is posted")
    public void the_job_is_posted() {
        cucumberTestContext.postedJob = jobPostingService.createJobPosting(cucumberTestContext.currentJob, 1, BigDecimal.ONE);
    }

    @Given("someone has applied for my job")
    public void someone_has_applied_for_my_job() {
        cucumberTestContext.otherUser = new UserProfile("OtherUser", "Test", "otherApplicant" + cucumberTestContext.testEmailCounter + "@example.com", "Password123!", BigDecimal.valueOf(50));
        cucumberTestContext.otherUser = userService.addUser(cucumberTestContext.otherUser);
        cucumberTestContext.testEmailCounter = cucumberTestContext.testEmailCounter + 1;
        jobApplicationService.createApplication(cucumberTestContext.currentJob.getJobId(), "I have applied for your job", cucumberTestContext.otherUser.getUid());
        cucumberTestContext.postedJob = jobPostingService.getJobPostingById(cucumberTestContext.postedJob.getJobPostingId()).orElseThrow();
    }

    @Given("multiple people have applied for my job")
    public void multiplePeopleHaveAppliedForMyJob() {
        UserProfile earlyUser = userService.addUser(new UserProfile("MrEarly", "Test", "earlyApplicant" + cucumberTestContext.testEmailCounter + "@example.com", "Password123!", BigDecimal.valueOf(50)));
        jobApplicationService.createApplication(cucumberTestContext.currentJob.getJobId(), "I have applied for your job early", earlyUser.getUid());
        cucumberTestContext.testEmailCounter = cucumberTestContext.testEmailCounter + 1;

        cucumberTestContext.otherUser = new UserProfile("OtherUser", "Test", "lateApplicant" + cucumberTestContext.testEmailCounter + "@example.com", "Password123!", BigDecimal.valueOf(50));
        cucumberTestContext.otherUser = userService.addUser(cucumberTestContext.otherUser);
        cucumberTestContext.testEmailCounter = cucumberTestContext.testEmailCounter + 1;

        jobApplicationService.createApplication(cucumberTestContext.currentJob.getJobId(), "I have applied for your job most recently", cucumberTestContext.otherUser.getUid());
    }

    @Given("there is an existing job posted by another user")
    public void there_is_an_existing_job_posted_by_another_user() {
        cucumberTestContext.otherUser = new UserProfile("OtherUser", "Test", "otherJobPost" + cucumberTestContext.testEmailCounter + "@example.com", "Password123!", BigDecimal.valueOf(50));
        cucumberTestContext.otherUser = userService.addUser(cucumberTestContext.otherUser);
        cucumberTestContext.testEmailCounter = cucumberTestContext.testEmailCounter + 1;

        RenovationRecord renovation = renovationService.newRenovationRecord(new RenovationRecord("Test Renovation", "A renovation description", cucumberTestContext.otherUser));
        List<Room> roomsList = new ArrayList<>();
        String jobName = "OtherJob Job";
        String jobDescription = "OtherJob description";
        String dueDate = LocalDate.now().plusDays(10).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        Job job = jobService.createJob(jobName, jobDescription, roomsList, dueDate, renovation);

        cucumberTestContext.jobPostingByOtherUser = jobPostingService.createJobPosting(job, 2, BigDecimal.valueOf(3));
    }

    @Given("there are many existing jobs posted by another user")
    public void there_are_many_existing_jobs_posted_by_another_user() {
        cucumberTestContext.otherUser = new UserProfile("OtherUser", "Test", "otherManyJobPost" + cucumberTestContext.testEmailCounter + "@example.com", "Password123!", BigDecimal.valueOf(50));
        cucumberTestContext.otherUser = userService.addUser(cucumberTestContext.otherUser);
        cucumberTestContext.testEmailCounter = cucumberTestContext.testEmailCounter + 1;

        RenovationRecord renovation = renovationService.newRenovationRecord(
                new RenovationRecord("Test Renovation", "A renovation description", cucumberTestContext.otherUser)
        );
        List<Room> roomsList = new ArrayList<>();
        String dueDate = LocalDate.now().plusDays(10).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        for (int i = 1; i <= 10; i++) {
            String jobName = "OtherJob Job " + i;
            String jobDescription = "OtherJob description " + i;
            Job job = jobService.createJob(jobName, jobDescription, roomsList, dueDate, renovation);
            JobPosting posted = jobPostingService.createJobPosting(job, 2, BigDecimal.valueOf(3));
            if (i == 3) {
                cucumberTestContext.oneOfManyOtherJobPosting = posted;
            }
        }
    }
}