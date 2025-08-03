package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.JobApplication;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.JobApplicationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * Service class responsible for managing job applications.
 * <p>
 * This service handles the creation of {@link JobApplication} entities and
 * associates them
 * with a {@link JobPosting} and the applying {@link UserProfile}. It
 * performs repository
 * operations and enforces basic validation such as checking if the user and
 * job posting exist.
 */
@Service
public class JobApplicationService {
    private final JobApplicationRepository jobApplicationRepository;
    private final JobPostingRepository jobPostingRepository;
    private final UserRepository userRepository;
    private final SendEmailService sendEmailService;

    /**
     * Constructs a new {@code JobApplicationService} with required
     * repositories.
     *
     * @param jobApplicationRepository the repository for persisting job
     *                                 applications
     * @param jobPostingRepository     the repository for accessing job postings
     * @param userRepository           the repository for accessing users
     */
    @Autowired
    public JobApplicationService(JobApplicationRepository jobApplicationRepository, JobPostingRepository jobPostingRepository, UserRepository userRepository, SendEmailService sendEmailService) {
        this.jobApplicationRepository = jobApplicationRepository;
        this.jobPostingRepository = jobPostingRepository;
        this.userRepository = userRepository;
        this.sendEmailService = sendEmailService;
    }

    /**
     * Creates a new job application for a given job posting and user.
     * <p>
     * This method performs the following steps:
     * <ol>
     *     <li>Fetches the {@link UserProfile} by userId or throws a
     *     {@link RuntimeException} if not found.</li>
     *     <li>Fetches the {@link JobPosting} by idJobPosting or throws a
     *     {@link RuntimeException} if not found.</li>
     *     <li>Creates a new {@link JobApplication} and saves it in the
     *     repository.</li>
     *     <li>Associates the new job application with the job posting and
     *     persists the updated posting.</li>
     * </ol>
     *
     * @param idJobPosting the ID of the job posting to apply for
     * @param message      the application message submitted by the user
     * @param userId       the ID of the user submitting the application
     * @return the ID of the newly created job application
     * @throws RuntimeException if the user or job posting does not exist
     */
    public Long createApplication(long idJobPosting, String message,
                                  long userId) {
        UserProfile userProfile =
                userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        JobPosting jobPosting =
                jobPostingRepository.findJobPostingByJobId(idJobPosting).orElseThrow(() -> new RuntimeException("JobPosting not found"));
        JobApplication jobApplication = new JobApplication(userProfile,
                message);
        jobApplicationRepository.save(jobApplication);
        jobPosting.addJobApplication(jobApplication);
        jobPostingRepository.save(jobPosting);
        return jobApplication.getJobApplicationId();
    }

    /**
     * Sends the registration email to the temporary user identified via their UUID.
     * Then schedule the deletion of the temporary user after the duration expires.
     *
     * @param email      the string email to send to
     * @param uniqueCode the unique code for the registration of the temporary user
     * @param expiryTime {@link Duration
    } till the UUID expires
     */
    @Async
    public void sendEmailApplicantConfirmation(String email, Long jobId, String jobName, String userName) {
        String subject = "Home Helper Application Received";
        String template =
                "Hi %s,%n%n" +
                        "We've received your application for \"%s\" (ID %d).%n" +
                        "The owner will be in touch soon.%n%n" +
                        "Thanks for applying!%n%n" +
                        "– The HomeHelper Team";

        String messageContent = String.format(
                template,
                userName,  // %s applicant’s name
                jobName,   // %s job name
                jobId      // %d job ID
        );
        sendEmailService.sendEmail(email, subject, messageContent);
    }
}
