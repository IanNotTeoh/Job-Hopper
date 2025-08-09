package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    public Long notificationId;

    @Column(nullable = false)
    public String message;

    @Column(nullable = false)
    public LocalDateTime date;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "job_posting_id")
    private JobPosting jobPosting;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private UserProfile recipient;

    @Column(nullable = false)
    private boolean read;


    public Notification(String message, LocalDateTime date, JobPosting jobPosting, UserProfile recipient) {
        this.message = message;
        this.date = date;
        this.jobPosting = jobPosting;
        this.recipient = recipient;
        this.read = false;
    }

    public Notification(String message, LocalDateTime date, UserProfile recipient) {
        this.message = message;
        this.date = date;
        this.recipient = recipient;
        this.read = false;
    }

    /**
     * JPA required no-args constructor
     */
    public Notification() {}


    public void setNotificationId(Long notificationId) {this.notificationId = notificationId;}
    public Long getNotificationId() {return notificationId;}
    public void setMessage(String message) {this.message = message;}
    public String getMessage() {return message;}
    public void setDate(LocalDateTime date) {this.date = date;}
    public LocalDateTime getDate() {return date;}
    public void setJobPosting(JobPosting jobPosting) {this.jobPosting = jobPosting;}
    public JobPosting getJobPosting() {return jobPosting;}
    public void setRecipient(UserProfile recipient) {this.recipient = recipient;}
    public UserProfile getRecipient() {return recipient;}
    public boolean getRead() {return read;}
}
