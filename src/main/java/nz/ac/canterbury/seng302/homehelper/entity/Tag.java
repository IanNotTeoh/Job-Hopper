package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.util.List;

/**
 * Entity class which is a tag that can be appended to a renovation for search filtering and labeling
 */
@Entity
public class Tag {

    @ManyToMany(mappedBy = "tags", fetch = FetchType.EAGER)
    private List<RenovationRecord> renovationRecords;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tag_id", nullable = false)
    private Long tagId;

    @Column
    private String name;


    /**
     * Creates a new Tag
     *
     * @param name             the name of the tag
     * @param renovationRecords unique renovation record to keep track of tag belonging to it
     */
    public Tag(String name, List<RenovationRecord> renovationRecords) {
        this.name = name;
        this.renovationRecords = renovationRecords;
    }

    /**
     * JPA required no-args constructor
     */
    public Tag () {}


    public String getName() {return this.name;}

    public void setName(String name) {this.name = name;}

    public Long getTagId() {return this.tagId;}

}
