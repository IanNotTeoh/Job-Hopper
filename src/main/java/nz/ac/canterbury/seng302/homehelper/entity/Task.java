package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


/**
 * Entity class reflecting an entry of a task containing name, description, due date and rooms
 */
@Entity
public class Task {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "renovation_id")
    private RenovationRecord renovationRecord;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "task_id", nullable = false)
    private Long taskId;  // Used to uniquely identify a task
    @Column(nullable = false)
    private String name;
    @Column(length = 1024)
    private String description;
    @Column
    private Date dueDate;
    @ManyToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinTable(
            name = "task_room",
            joinColumns = @JoinColumn(name = "task_id"),
            inverseJoinColumns = @JoinColumn(name = "room_id")
    )
    private List<Room> rooms = new ArrayList<>();


    /**
     * Creates a new Task
     *
     * @param name             the name of the task
     * @param description      a details of the task
     * @param dueDate          the date the task is due
     * @param renovationRecord unique renovation record to keep task belonging to it
     */
    public Task(String name, String description, Date dueDate, RenovationRecord renovationRecord) {
        this.name = name;
        this.description = description;
        this.renovationRecord = renovationRecord;
        this.dueDate = dueDate;
        this.rooms = new ArrayList<>();
    }

    /**
     * JPA required no-args constructor
     */
    public Task() {
    }

    public Long getTaskId() {
        return taskId;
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

    public Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public int getNumOfRooms() {
        return rooms.size();
    }

    public RenovationRecord getRenovationRecord() {
        return renovationRecord;
    }

    public void setRoomsList(List<Room> rooms) {
        this.rooms = rooms;
    }

    public void setCreatedTimestamp(LocalDate createdTimestamp) {
    }

}
