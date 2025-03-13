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
    private Long id;  // Used to uniquely identify a renovation record
    private String name;
    private String description;
    @ElementCollection
    private List<String> rooms;
    private LocalDateTime createdTimestamp;
    private int userId;  // To control which records belong to a user, this is optional on record creation

    /**
     * Creates a new RenovationRecord with specified detail
     * @param name the name of the renovation project
     * @param description a details of the renovation project
     * @param userId unique identifier to keep RenovationRecord under a certain user
     */
    public RenovationRecord(String name, String description, int userId) {
        this.name = name;
        this.description = description;
        this.userId = userId;
        this.rooms = new ArrayList<>();
    }

    /**
     * JPA required no-args constructor
     */
    public RenovationRecord() {}

    // Getter methods
    public Long getId() {return id;}
    public String getName() {return name;}
    public String getDescription() {return description;}
    public List<String> getRooms() {return rooms;}
    public int getNumOfRooms() {return rooms.size();}
    public int getUserId() {return userId;}
    public LocalDateTime getCreatedTimestamp() {return createdTimestamp;}

    // Setter methods
    public void setName(String name) {this.name = name;}
    public void setDescription(String description) {this.description = description;}
    public void addRoom(String room) {this.rooms.add(room);}
    public void removeRoom(String room) {this.rooms.remove(room);}
    public void setRoomsList(List<String> rooms) {this.rooms = rooms;}
    public void setCreatedTimestamp(LocalDateTime createdTimestamp) {this.createdTimestamp = createdTimestamp;}
}