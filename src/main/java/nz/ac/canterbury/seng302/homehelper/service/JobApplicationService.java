package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.dto.JobApplicationDTO;
import nz.ac.canterbury.seng302.homehelper.entity.JobApplication;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.notifications.JobApplicationEvent;
import nz.ac.canterbury.seng302.homehelper.repository.JobApplicationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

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
    private final UserService userService;
    private final ApplicationEventPublisher events;
    Logger logger = LoggerFactory.getLogger(JobApplicationService.class);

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
    public JobApplicationService(JobApplicationRepository jobApplicationRepository, JobPostingRepository jobPostingRepository,
                                 UserRepository userRepository, UserService userService, SendEmailService sendEmailService,
                                 ApplicationEventPublisher events) {
        this.jobApplicationRepository = jobApplicationRepository;
        this.jobPostingRepository = jobPostingRepository;
        this.userRepository = userRepository;
        this.events = events;
        this.sendEmailService = sendEmailService;
        this.userService = userService;
    }

    /**
     * Creates a new job application for a given job posting and user.
     * <p>
     * This method performs the following steps:
     * <ol>
     *     <li>Fetches the {@link UserProfile} by userId or throws a
     *     {@link RuntimeException} if not found.</li>
     *     <li>Fetches the {@link JobPosting} by jobId or throws a
     *     {@link RuntimeException} if not found.</li>
     *     <li>Creates a new {@link JobApplication} and saves it in the
     *     repository.</li>
     *     <li>Associates the new job application with the job posting and
     *     persists the updated posting.</li>
     * </ol>
     *
     * @param jobId   the ID of the job to apply for
     * @param message the application message submitted by the user
     * @param userId  the ID of the user submitting the application
     * @return the ID of the newly created job application
     * @throws RuntimeException if the user or job posting does not exist
     */
    public Long createApplication(long jobId, String message,
                                  long userId) {
        UserProfile userProfile =
                userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        JobPosting jobPosting =
                jobPostingRepository.findJobPostingByJobId(jobId).orElseThrow(() -> new RuntimeException("JobPosting not found"));
        JobApplication jobApplication = new JobApplication(userProfile,
                message, jobPosting);
        jobApplicationRepository.save(jobApplication);
        jobPosting.addJobApplication(jobApplication);
        jobPostingRepository.save(jobPosting);

        logger.info("Job application created");

        events.publishEvent(new JobApplicationEvent(jobPosting, userProfile));

        return jobApplication.getJobApplicationId();
    }

    /**
     * Service method that takes in a Job's list of application and returns a list of JobApplication DTOs for ease of display
     * on the front end. Sorted based on most recent via ID as the job applciation ids are sequential
     *
     * @param applications list of {@link JobApplication}
     * @return list of {@link JobApplicationDTO}
     */
    public List<JobApplicationDTO> getJobApplicationDTOs(List<JobApplication> applications) {
        return applications.stream().
                sorted(Comparator.comparing(JobApplication::getJobApplicationId).reversed())
                .map(application -> new JobApplicationDTO(application, userService.getUserProfilePicPath(application.getUser())))
                .toList();
    }

    /**
     * Sends the job confirmation email to the user who applied to the job identified via their UUID.
     *
     * @param email    the string email to send to
     * @param jobId    the jobs id
     * @param jobName  the jobs name
     * @param userName the username of the user applying
     * @param jobDesc  the description of the job
     * @param applicationMessage the applicants message
     */
    @Async
    public void sendEmailApplicantConfirmation(String email, Long jobId, String jobName, String userName, String jobDesc, String applicationMessage) {
        String subject = "Job Application Received";

        String applicationMessageLine = "";
        if (applicationMessage != null && !applicationMessage.isEmpty()) {
            applicationMessageLine = String.format("Application Message: \"%s\".%n", applicationMessage);
        }

        String template =
                "Hi %s,%n%n" +
                        "We've received your application for \"%s\" (ID %d).%n" +
                        "Job Description: \"%s\".%n" +
                        "%s" +
                        "The owner will be in touch soon.%n%n" +
                        "Thanks for applying!%n%n" +
                        "– The HomeHelper Team";

        String messageContent = String.format(
                template,
                userName,
                jobName,
                jobId,
                jobDesc,
                applicationMessageLine
        );
        sendEmailService.sendEmail(email, subject, messageContent);
    }

    /**
     * Sends the worker application received confirmation email to the user who owns the job identified via their UUID.
     *
     * @param email              the string email to send to
     * @param jobId              the jobs id
     * @param jobName            the jobs name
     * @param applicantName      the name of the user applying
     * @param ownerName          the name of the job owner
     * @param applicationMessage the message the applicant sent in the job application
     */
    @Async
    public void sendEmailOwnerConfirmation(String email, Long jobId, String jobName, String ownerName, String applicantName, String applicationMessage) {
        String subject = "New Application for Your Job Posting";

        String applicationMessageLine = "";
        if (applicationMessage != null && !applicationMessage.isEmpty()) {
            applicationMessageLine = String.format("Application Message: \"%s\".%n", applicationMessage);
        }

        String template =
                "Hi %s,%n%n" +
                        "%s has applied to your job posting (%s) posting (ID %d).%n" +
                        "%s%n" +
                        "Please log in to HomeHelper to review and respond to this application.%n%n" +
                        "– The HomeHelper Team";

        String messageContent = String.format(
                template,
                ownerName,
                applicantName,
                jobName,
                jobId,
                applicationMessageLine
        );
        sendEmailService.sendEmail(email, subject, messageContent);
    }


    /**
     * Retrieves a JobApplication by its ID.
     *
     * @param jobApplicationId the ID of the job application
     * @return the JobApplication entity or null if not found
     */
    public JobApplication getJobApplicationById(Long jobApplicationId) {
        return jobApplicationRepository.findByJobApplicationId(jobApplicationId);
    }

    /**
     * Sends email saying that the user was rejected for a job
     *
     * @param email    the string email to send to
     * @param jobId    the jobs id
     * @param jobName  the jobs name
     * @param userName the username of the user applying
     * @param jobDesc  the description of the job
     */
    @Async
    public void sendEmailApplicantRejected(String email, Long jobId, String jobName, String userName, String jobDesc) {
        String subject = "Job Application Rejected";

        String template =
                "Hi %s,%n%n" +
                        "Thank you for your application for \"%s\" (ID %d).%n" +
                        "Job Description: \"%s\".%n" +
                        "The job owner has reviewed your application and decided not to proceed with it at this time.%n" +
                        "Thank you again for your interest, and we encourage you to apply for other opportunities on HomeHelper.%n%n" +
                        "– The HomeHelper Team";

        String messageContent = String.format(
                template,
                userName,
                jobName,
                jobId,
                jobDesc
        );
        sendEmailService.sendEmail(email, subject, messageContent);
    }

    /**
     * Sends email saying that the user was accepted for a job
     *
     * @param email    the string email to send to
     * @param jobId    the jobs id
     * @param jobName  the jobs name
     * @param userName the username of the user applying
     * @param jobDesc  the description of the job
     */
    @Async
    public void sendEmailApplicantAccepted(String email, Long jobId, String jobName, String userName, String jobDesc) {
        String subject = "Job Application Accepted";

        String template =
                "Hi %s,%n%n" +
                        "Thank you for your application for \"%s\" (ID %d).%n" +
                        "Job Description: \"%s\".%n" +
                        "The job owner has reviewed your application and is happy to accept you for this role.%n" +
                        "They will be in touch with you directly soon to discuss next steps.%n%n" +
                        "– The HomeHelper Team";

        String messageContent = String.format(
                template,
                userName,
                jobName,
                jobId,
                jobDesc
        );
        sendEmailService.sendEmail(email, subject, messageContent);
    }
}
