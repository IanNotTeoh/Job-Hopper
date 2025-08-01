package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    public Long notificationId;

    @Column(nullable = false)
    public String message;

    @Column(nullable = false)
    public LocalDate date;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "job_posting_id")
    private JobPosting jobPosting;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private UserProfile userProfile;


    public Notification(String message, LocalDate date, JobPosting jobPosting, UserProfile userProfile) {
        this.message = message;
        this.date = date;
        this.jobPosting = jobPosting;
        this.userProfile = userProfile;
    }

    public Notification(String message, LocalDate date, UserProfile userProfile) {
        this.message = message;
        this.date = date;
        this.userProfile = userProfile;
    }

    /**
     * JPA required no-args constructor
     */
    public Notification() {}


    public void setNotificationId(Long notificationId) {this.notificationId = notificationId;}
    public Long getNotificationId() {return notificationId;}
    public void setMessage(String message) {this.message = message;}
    public String getMessage() {return message;}
    public void setDate(LocalDate date) {this.date = date;}
    public LocalDate getDate() {return date;}
    public void setJobPosting(JobPosting jobPosting) {this.jobPosting = jobPosting;}
    public JobPosting getJobPosting() {return jobPosting;}
    public void setUserProfile(UserProfile userProfile) {this.userProfile = userProfile;}
    public UserProfile getUserProfile() {return userProfile;}
}
