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
    @JoinColumn(name = "recipient_id", nullable = false)
    private UserProfile recipient;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "sender_id", nullable = false)
    private UserProfile sender;

    @Column(nullable = false)
    private boolean isRead;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;


    public Notification(String message, LocalDateTime date, JobPosting jobPosting, UserProfile recipient, UserProfile sender, NotificationType type) {
        this.message = message;
        this.date = date;
        this.jobPosting = jobPosting;
        this.recipient = recipient;
        this.sender = sender;
        this.isRead = false;
        this.type = type;
    }

    /**
     * JPA required no-args constructor
     */
    public Notification() {
    }

    public NotificationType getType() {
        return type;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public Long getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(Long notificationId) {
        this.notificationId = notificationId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public JobPosting getJobPosting() {
        return jobPosting;
    }

    public void setJobPosting(JobPosting jobPosting) {
        this.jobPosting = jobPosting;
    }

    public UserProfile getRecipient() {
        return recipient;
    }

    public void setRecipient(UserProfile recipient) {
        this.recipient = recipient;
    }

    public UserProfile getSender() {
        return sender;
    }

    public void setSender(UserProfile sender) {
        this.sender = sender;
    }

    public boolean getIsRead() {
        return isRead;
    }

    public void setIsRead(boolean read) {
        this.isRead = read;
    }

    public void setNotificationToRead() {
        this.isRead = true;
    }

    /**
     * Represents the types of notifications that can be associated with the {@link Notification} entity.
     * This enumeration is used to categorize different types of notifications based on the context
     * of their associated actions or events.
     * This enum is stored as a string representation in the database.
     */
    public enum NotificationType {
        APPLIED,
        REJECTED,
        ACCEPTED,
        JOB_COMPLETE
    }
}