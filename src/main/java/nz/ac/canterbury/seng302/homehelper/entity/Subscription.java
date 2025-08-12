package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;


@Entity
public class Subscription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    public Long subscriptionId;

    @Column(nullable = false)
    public String type;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "job_posting_id")
    private JobPosting jobPosting;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private UserProfile userProfile;


    public Subscription(String type, JobPosting jobPosting, UserProfile userProfile) {
        this.type = type;
        this.jobPosting = jobPosting;
        this.userProfile = userProfile;
    }

    /**
     * JPA required no-args constructor
     */
    public Subscription() {}

    public void setType(String type) {this.type = type;}
    public String getType() {return type;}
    public void setSubscriptionId(Long notificationId) {this.subscriptionId = notificationId;}
    public Long getSubscriptionId() {return subscriptionId;}
    public void setJobPosting(JobPosting jobPosting) {this.jobPosting = jobPosting;}
    public JobPosting getJobPosting() {return jobPosting;}
    public void setUserProfile(UserProfile userProfile) {this.userProfile = userProfile;}
    public UserProfile getUserProfile() {return userProfile;}
}
