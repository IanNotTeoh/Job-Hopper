package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

/**
 * Entity class which is a tag that can be appended to a job for search filtering and labeling
 */
@Entity
public class Tag {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tags", nullable = false)
    private Job job;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tag_id", nullable = false)
    private Long tagId;

    @Column
    private String name;

    /**
     * Creates a new Tag
     *
     * @param name the name of the tag
     */
    public Tag(String name) {
        this.name = name;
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
}
