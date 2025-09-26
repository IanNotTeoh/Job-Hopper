package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;
import org.hibernate.Hibernate;

import java.util.Objects;

@Entity
@Table(name = "tab_theme")
public class Theme {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "theme_id")
    private Long id;
    @Column(nullable = false, unique = true)
    private String name;
    @Column(name = "cost", nullable = false)
    private int cost;
    @Column(name = "image_path")
    private String imagePath;
    @Column(name = "preview_image_path")
    private String previewPath;
    @Column
    private String stylePath;

    public Theme() {
    }

    public Theme(String name, int cost, String imagePath, String stylePath,String previewPath) {
        this.name = name;
        this.cost = cost;
        this.imagePath = imagePath;
        this.stylePath = stylePath;
        this.previewPath = previewPath;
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
    public String getPreviewPath() {
        return previewPath;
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

    public String getStylePath() {
        return stylePath;
    }

    public void setStylePath(String stylePath) {
        this.stylePath = stylePath;
    }

    @Override
    public boolean equals(Object otherTheme) {
        if (this == otherTheme) return true;
        if (otherTheme == null) return false;

        if (Hibernate.getClass(this) != Hibernate.getClass(otherTheme)) return false;

        Theme other = (Theme) otherTheme;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        // Good practice: use the class’s hashCode if ID is not yet assigned
        return getClass().hashCode();
    }
}
