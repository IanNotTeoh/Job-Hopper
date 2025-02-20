package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;
import org.w3c.dom.Node;

@Entity
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String content;
    // todo: add other properties

    public Note(String title, String content) {
        // todo: create note
        this.title= title;
        this.content = content;
    }

    /**
     * JPA required no-args constructor
     */
    public Note() {}

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }
}
