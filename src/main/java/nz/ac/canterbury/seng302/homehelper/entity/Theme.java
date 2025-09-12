package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tab_theme")
public class Theme {

    @ManyToMany(mappedBy = "themes")
    private final List<UserProfile> users = new ArrayList<>();
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "theme_id")
    private Long id;
    @Column(nullable = false)
    private String name;
    @Column(name = "cost", nullable = false)
    private int cost;
    @Column(name = "image_path")
    private String imagePath;

    public Theme() {
    }

    public Theme(String name, int cost, String imagePath) {
        this.name = name;
        this.cost = cost;
        this.imagePath = imagePath;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCost() {
        return cost;
    }

    public void setCost(int cost) {
        this.cost = cost;
    }

    public String getImagePath() {
        return imagePath != null ? imagePath : "/images/default_theme.png";
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
}
