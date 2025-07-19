package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;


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

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;

    /**
     * Creates a new job posting with the provided attributes
     */
    public JobPosting(Job job, int people, int value, Location location) {
        this.associatedJob = job;
        this.requestedPeople = people;
        this.pointValue = value;
        this.location = location;
    }

    /**
     * JPA required no-args constructor
     */
    public JobPosting() {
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

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }
}
