package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity class reflecting an entry of a RenovationRecord containing name, description and rooms
 */
@Entity
public class RenovationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "renovation_id", nullable = false)
    private Long renovationId;  // Used to uniquely identify a renovation record

    @Column(nullable = false)
    private String name;

    @Column(length = 1024)
    private String description;

    @Column
    private LocalDateTime createdTimeStamp;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private UserProfile userProfile;

    @ManyToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinTable(name = "tags", joinColumns = @JoinColumn(name = "renovation_id"), inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private List<Tag> tags;
    @OneToMany(mappedBy = "renovationRecord", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private List<Task> tasks;
    @OneToMany(mappedBy = "renovationRecord", fetch = FetchType.EAGER,
            cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Room> rooms;

    @Column
    private boolean isPublic;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "location_id")
    private Location location;


    /**
     * Creates a new RenovationRecord with specified detail
     *
     * @param name        the name of the renovation project
     * @param description a details of the renovation project
     * @param userProfile unique user to keep RenovationRecord belonging to it
     */
    public RenovationRecord(String name, String description, UserProfile userProfile) {
        this.name = name;
        this.description = description;
        this.userProfile = userProfile;
        this.rooms = new ArrayList<>();
        this.tasks = new ArrayList<>();
        this.isPublic = false;
        this.tags = new ArrayList<>();
    }

    /**
     * JPA required no-args constructor
     */
    public RenovationRecord() {
    }

    public Long getRenovationId() {
        return renovationId;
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

    public int getNumOfRooms() {
        return rooms.size();
    }

    public UserProfile getUserProfile() {
        return userProfile;
    }

    public void addTask(Task task) {
        this.tasks.add(task);
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public List<Tag> getTags() {
        return tags;
    }

    public void addTag(Tag tag) {
        this.tags.add(tag);
    }


    public void addRoom(Room room) {
        this.rooms.add(room);
    }

    public void setCreatedTimestamp(LocalDateTime createdTimestamp) {
        this.createdTimeStamp = createdTimestamp;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    /**
     * Sets the list of rooms for this entity by replacing any existing entries.
     * This method clears the current list of rooms and adds all rooms from the provided list.
     * If the provided list is {@code null}, no action is taken after clearing.
     *
     * @param rooms the new list of {@link Room} objects to associate with this entity;
     *              if null, the current list will be cleared with no additions
     */

    public void setRoomsList(List<Room> rooms) {
        this.rooms.clear();
        if (rooms != null) {
            this.rooms.addAll(rooms);
        }
    }
    /**
     * Adds the specified tag to this renovation record if it is not already associated.
     *
     * @param tag the tag entity to add
     */
    public void addTag(Tag tag) {
        if (tag != null && !this.tags.contains(tag)) {
            this.tags.add(tag);
            tag.getRenovationRecords().add(this); // maintain bidirectional consistency
        }
    }

    public boolean getPublicity() {
        return this.isPublic;
    }

    public void setPublicity(boolean isPublic) {
        this.isPublic = isPublic;
    }
}