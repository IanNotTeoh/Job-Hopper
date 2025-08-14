package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


/**
 * Entity class reflecting an entry of a job containing name, description,
 * due date and rooms
 */
@Entity
public class Job {
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "job_images", joinColumns = @JoinColumn(name =
            "job_id"))
    @Column(name = "image_filename")
    private List<String> imageFilenames = new ArrayList<>();

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "renovation_id")
    private RenovationRecord renovationRecord;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "job_id", nullable = false)
    private Long jobId;  // Used to uniquely identify a job

    @Column(nullable = false)
    private String name;

    @Column(length = 1024)
    private String description;

    @Column
    private String iconClass;

    @Column
    private LocalDate dueDate;

    @Column(nullable = false)
    private boolean isCompleted = false;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "job_room",
            joinColumns = @JoinColumn(name = "job_id"),
            inverseJoinColumns = @JoinColumn(name = "room_id")
    )
    private List<Room> rooms = new ArrayList<>();

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch =
            FetchType.EAGER)
    @JoinColumn(name = "location_id")
    private Location location;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "job_tag", joinColumns = @JoinColumn(name = "job_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private List<Tag> tags;

    @OneToOne(mappedBy = "associatedJob", cascade = CascadeType.ALL,
            orphanRemoval = true)
    private JobPosting jobPosting;

    /**
     * Creates a new job
     *
     * @param name             the name of the job
     * @param description      a details of the job
     * @param dueDate          the date the job is due
     * @param renovationRecord unique renovation record to keep job belonging
     *                         to it
     */
    public Job(String name, String description, LocalDate dueDate,
               RenovationRecord renovationRecord) {
        this.name = name;
        this.description = description;
        this.renovationRecord = renovationRecord;
        this.dueDate = dueDate;
        this.rooms = new ArrayList<>();
        this.tags = new ArrayList<>();
        this.isCompleted = false;
    }

    /**
     * JPA required no-args constructor
     */
    public Job() {
    }

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public void setRoomsList(List<Room> rooms) {
        this.rooms = rooms;
    }

    public void setIcon(String iconClass) {
        this.iconClass = iconClass;
    }

    public String getIconClass() {
        return this.iconClass;
    }

    public RenovationRecord getRenovationRecord() {
        return renovationRecord;
    }

    public void setDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public List<String> getImageFilenames() {
        return imageFilenames;
    }

    public void setImageFilenames(List<String> imageFilenames) {
        this.imageFilenames = imageFilenames;
    }

    public void addImageFilename(String filename) {
        this.imageFilenames.add(filename);
    }

    public void removeImageFilename(String filename) {
        this.imageFilenames.remove(filename);
    }

    public JobPosting getJobPosting() {
        return this.jobPosting;
    }

    public void setJobPosting(JobPosting jobPosting) {
        this.jobPosting = jobPosting;
    }

    public List<Tag> getTags() {
        return tags;
    }

    public void setTags(List<Tag> tags) {
        this.tags = tags;
    }

    /**
     * Adds the specified tag to this renovation record if it is not already
     * associated.
     *
     * @param tag the tag entity to add
     */
    public void addTag(Tag tag) {
        if (tag != null && !this.tags.contains(tag)) {
            this.tags.add(tag);
        }
    }

    public boolean getCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }
}
