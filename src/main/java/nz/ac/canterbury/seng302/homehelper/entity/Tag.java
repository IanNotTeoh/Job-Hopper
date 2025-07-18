package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity class which is a tag that can be appended to a job for search filtering and labeling
 */
@Entity
public class Tag {

    @ManyToMany(mappedBy = "tags", fetch = FetchType.EAGER)
    private List<Job> jobs = new ArrayList<>();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tag_id", nullable = false)
    private Long tagId;

    @Column
    private String name;

    /**
     * Creates a new Tag
     *
     * @param name              the name of the tag
     * @param jobs              unique job to keep track of tag belonging to it
     */
    public Tag(String name, List<Job> jobs) {
        this.name = name;
        this.jobs = jobs;
    }

    /**
     * JPA required no-args constructor
     */
    public Tag() {
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getTagId() {
        return this.tagId;
    }

    /**
     * Adds the given job to this tag if not already present,
     * and ensures the bidirectional link is maintained.
     * Code adapted from old reno record tags
     * @param job the job to associate with this tag
     */
    public void addJob(Job job) {
        if (job != null && !jobs.contains(job)) {
            jobs.add(job);
            job.getTags().add(this);
        }
    }

    public List<Job> getJobs() {
        return jobs;
    }

    /**
     * Checks if this tag is already assigned to the given job.
     * Code adapted from old reno record tags
     * @param job the job to check
     * @return true if the tag is already assigned to the job, false otherwise
     */
    public boolean isAlreadyAssignedTo(Job job) {
        return this.jobs.contains(job);
    }
}
