package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

@Entity
public class JobApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "job_application_id", nullable = false)
    private Long jobApplicationId;

    @Column(length = 300,nullable = true)
    private String applicationMessage;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private UserProfile user;


    public JobApplication() {

    }

    public JobApplication(UserProfile user,String applicationMessage) {
        this.user = user;
        this.applicationMessage = applicationMessage;
    }
    public JobApplication(UserProfile user) {
        this.user = user;
    }

    public Long getJobPostingId() {
        return jobApplicationId;
    }
    public void setJobPostingId(Long jobPostingId) {
        this.jobApplicationId = jobPostingId;
    }
    public String getApplicationMessage() {
        return applicationMessage;
    }
    public void setApplicationMessage(String applicationMessage) {
        this.applicationMessage = applicationMessage;
    }
    public UserProfile getUser() {
        return user;
    }
    public void setUser(UserProfile user) {
        this.user = user;
    }

}
