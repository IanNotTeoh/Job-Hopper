package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

/**
 * Entity class which is a tag that can be appended to a renovation for search filtering and labeling
 */
@Entity
public class Tag {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "renovation_id")
    private RenovationRecord renovationRecord;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tag_id", nullable = false)
    private Long tagId;

    @Column
    private String name;


    public Tag(String name, RenovationRecord renovationRecord) {
        this.name = name;
        this.renovationRecord = renovationRecord;
    }

    /**
     * JPA required no-args constructor
     */
    public Tag () {}


    public String getName() {return this.name;}

    public void setName(String name) {this.name = name;}

    public Long getTagId() {return this.tagId;}

}
