package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


/**
 * Entity class reflecting an entry of a job containing name, description, due date and rooms
 */
@Entity
public class JobPosting {
    @OneToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "job_rejected_applicants", joinColumns = @JoinColumn(name = "job_posting_id"), inverseJoinColumns = @JoinColumn(name = "user_id"))
    private final Set<UserProfile> rejectedApplicants = new HashSet<>();
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "job_posting_id", nullable = false)
    private Long jobPostingId;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "job_id", nullable = false)
    private Job associatedJob;

    @Column(nullable = false)
    private int requestedPeople;

    @Column(nullable = false)
    private int pointValue;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "job_workers",
            joinColumns = @JoinColumn(name = "job_posting_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<UserProfile> jobWorkers = new ArrayList<>();

    @OneToMany(fetch = FetchType.EAGER, orphanRemoval = true, cascade = CascadeType.ALL)
    @JoinTable(name = "jobs_and_applications", joinColumns = @JoinColumn(name = "job_posting_id"), inverseJoinColumns = @JoinColumn(name = "job_application_id"))
    private List<JobApplication> jobApplications = new ArrayList<>();

    @OneToMany(
            mappedBy = "jobPosting",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<Subscription> subscriptions = new ArrayList<>();
    @OneToMany(
            mappedBy = "jobPosting",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<Notification> notifications = new ArrayList<>();

    /**
     * JPA required no-args constructor
     */
    public JobPosting() {
    }

    /**
     * Creates a new job posting with the provided attributes
     *
     * @param job    Associated job to be posted
     * @param people Requested number of people
     * @param points Assigned number of points
     */
    public JobPosting(Job job, int people, int points) {
        this.associatedJob = job;
        this.requestedPeople = people;
        this.pointValue = points;
    }

    public List<Notification> getNotifications() {
        return notifications;
    }

    public void setNotifications(List<Notification> notifications) {
        this.notifications = notifications;
    }

    public Long getJobPostingId() {
        return jobPostingId;
    }

    public void setJobPostingId(Long jobPostingId) {
        this.jobPostingId = jobPostingId;
    }

    public Job getAssociatedJob() {
        return associatedJob;
    }

    public void setAssociatedJob(Job job) {
        this.associatedJob = job;
    }

    public int getRequestedPeople() {
        return requestedPeople;
    }

    public void setRequestedPeople(int people) {
        this.requestedPeople = people;
    }

    public int getPointValue() {
        return pointValue;
    }

    public void setPointValue(int points) {
        this.pointValue = points;
    }

    public List<JobApplication> getJobApplications() {
        return jobApplications;
    }

    public void setJobApplications(List<JobApplication> jobApplications) {
        this.jobApplications = jobApplications;
    }

    public List<UserProfile> getJobWorkers() {
        return jobWorkers;
    }

    public void setJobWorkers(List<UserProfile> jobWorkers) {
        this.jobWorkers = jobWorkers;

    public void addJobApplication(JobApplication jobApplication) {
        this.jobApplications.add(jobApplication);
    }

    public void setJobWorkers(List<UserProfile> jobWorkers) {
        this.jobWorkers = jobWorkers;
    }

    public void addJobApplication(JobApplication jobApplication) {
        this.jobApplications.add(jobApplication);
    }

    public List<Subscription> getSubscriptions() {
        return subscriptions;
    }

    public void setSubscriptions(List<Subscription> subscriptions) {
        this.subscriptions = subscriptions;
    }

    public void addSubscription(Subscription subscription) {
        subscriptions.add(subscription);
        subscription.setJobPosting(this);
    }

    public void removeSubscription(Subscription subscription) {
        subscriptions.remove(subscription);
        subscription.setJobPosting(null);
    }

    public void addRejectedApplicant(UserProfile rejectedApplicant) {
        this.rejectedApplicants.add(rejectedApplicant);
    }

    public Set<UserProfile> getRejectedApplicants() {
        return rejectedApplicants;
    }

}
