package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;
import org.h2.engine.User;

import java.util.ArrayList;
import java.util.List;


/**
 * Entity class reflecting an entry of a job containing name, description, due date and rooms
 */
@Entity
public class JobPosting {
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

    @OneToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "job_workers",
            joinColumns = @JoinColumn(name = "job_posting_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<UserProfile> jobWorkers = new ArrayList<>();

    @OneToMany(fetch = FetchType.EAGER, orphanRemoval = true, cascade = CascadeType.ALL)
    @JoinTable(name="jobs_and_applications", joinColumns = @JoinColumn(name = "job_posting_id"),inverseJoinColumns = @JoinColumn(name = "job_application_id") )
    private List<JobApplication> jobApplications = new ArrayList<>();

    @OneToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "job_rejected_applicants", joinColumns = @JoinColumn(name = "job_posting_id"), inverseJoinColumns = @JoinColumn(name = "user_id"))
    private List<UserProfile> rejectedApplicants = new ArrayList<>();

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
     * @param rejectedApplicants keeps track of rejected applicants
     */
    public JobPosting(Job job, int people, int points, List<UserProfile> rejectedApplicants) {
        this.associatedJob = job;
        this.requestedPeople = people;
        this.pointValue = points;
        this.rejectedApplicants = rejectedApplicants;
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

    public void setJobApplications(List<JobApplication> jobApplications) {this.jobApplications = jobApplications;}

    public void setJobWorkers(List<UserProfile> jobWorkers) {
        this.jobWorkers = jobWorkers;
    }

    public List<UserProfile> getJobWorkers() {
        return jobWorkers;
    }

    public void addJobApplication(JobApplication jobApplication) {this.jobApplications.add(jobApplication);}

    public List<UserProfile> getRejectedApplicants() {
        return rejectedApplicants;
    }

    public void addRejectedApplicant(UserProfile rejectedApplicant) {
        this.rejectedApplicants.add(rejectedApplicant);
    }

}
