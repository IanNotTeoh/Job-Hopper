package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity class which is a tag that can be appended to a renovation for search filtering and labeling
 */
@Entity
public class Tag {

    @ManyToMany(mappedBy = "tags", fetch = FetchType.EAGER)
    private List<RenovationRecord> renovationRecords = new ArrayList<>();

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
     * @param renovationRecords unique renovation record to keep track of tag belonging to it
     */
    public Tag(String name, List<RenovationRecord> renovationRecords) {
        this.name = name;
        this.renovationRecords = renovationRecords;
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
     * Adds the given renovation record to this tag if not already present,
     * and ensures the bidirectional link is maintained.
     *
     * @param renovationRecord the renovation record to associate with this tag
     */
    public void addRenovationRecord(RenovationRecord renovationRecord) {
        if (renovationRecord != null && !renovationRecords.contains(renovationRecord)) {
            renovationRecords.add(renovationRecord);
            renovationRecord.getTags().add(this);
        }
    }

    public List<RenovationRecord> getRenovationRecords() {
        return renovationRecords;
    }

    /**
     * Checks if this tag is already assigned to the given renovation record.
     *
     * @param renovationRecord the renovation record to check
     * @return true if the tag is already assigned to the renovation record, false otherwise
     */
    public boolean isAlreadyAssignedTo(RenovationRecord renovationRecord) {
        return this.renovationRecords.contains(renovationRecord);
    }
}
