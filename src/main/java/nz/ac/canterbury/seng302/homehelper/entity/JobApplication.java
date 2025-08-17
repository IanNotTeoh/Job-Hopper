package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

@Entity
public class JobApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "job_application_id", nullable = false)
    private Long jobApplicationId;

    @Column(length = 300, nullable = true)
    private String applicationMessage;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private UserProfile user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "job_posting_id", nullable = false)
    private JobPosting jobPosting;

    public JobApplication() {
    }

    /**
     * Constructs a job application with a user and an application message.
     *
     * @param user               the user submitting the application
     * @param applicationMessage the message accompanying the application
     */
    public JobApplication(UserProfile user, String applicationMessage, JobPosting jobPosting) {
        this.user = user;
        this.applicationMessage = applicationMessage;
        this.jobPosting = jobPosting;
    }

    /**
     * Constructs a job application with only the applicant user.
     *
     * @param user the user submitting the application
     */
    public JobApplication(UserProfile user) {
        this.user = user;
    }

    /**
     * Gets the ID of the job application.
     *
     * @return the application ID
     */
    public Long getJobApplicationId() {
        return jobApplicationId;
    }

    /**
     * Sets the ID of the job application.
     *
     * @param jobPostingId the application ID to set
     */
    public void setJobApplicationId(Long jobPostingId) {
        this.jobApplicationId = jobPostingId;
    }

    /**
     * Gets the user's application message.
     *
     * @return the application message, or {@code null} if not provided
     */
    public String getApplicationMessage() {
        return applicationMessage;
    }

    /**
     * Sets the user's application message.
     *
     * @param applicationMessage the message to set
     */
    public void setApplicationMessage(String applicationMessage) {
        this.applicationMessage = applicationMessage;
    }

    /**
     * Gets the user who submitted the job application.
     *
     * @return the user who applied
     */
    public UserProfile getUser() {
        return user;
    }

    /**
     * Sets the user who submitted the job application.
     *
     * @param user the user to set
     */
    public void setUser(UserProfile user) {
        this.user = user;
    }
}
