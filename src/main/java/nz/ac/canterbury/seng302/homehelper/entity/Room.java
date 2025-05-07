package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;


@Entity
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "room_id", nullable = false)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "renovation_id", nullable = false)
    private RenovationRecord renovationRecord;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "task_id")
    private Task task;

    /**
     * Creates a new Room
     *
     * @param name the name of the room
     */
    public Room(String name,RenovationRecord renovationRecord) {
        this.name = name;
        this.renovationRecord = renovationRecord;
    }

    /**
     * JPA required no-args constructor
     */
    public Room() {
    }
    public Long getId() {
        return id;
    }
    public String getName() {
        return name;
    }


    public RenovationRecord getRenovationRecord() {
        return renovationRecord;
    }

    public void setRenovationRecord(RenovationRecord renovationRecord) {
        this.renovationRecord = renovationRecord;
    }

}
