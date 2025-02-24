package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Entity class reflecting an entry of user email and password
 */
@Entity
public class LoginInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column
    private LocalDateTime createdTimestamp;

    /**
     * JPA required no-args constructor
     */
    protected LoginInfo() {}

    /**
     * Creates a new LoginInfo object
     * @param email of user
     * @param password of user
     */
    public LoginInfo(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public LocalDateTime getCreatedTimestamp() {
        return createdTimestamp;
    }

    public void setCreatedTimestamp(LocalDateTime createdTimestamp) {
        this.createdTimestamp = createdTimestamp;
    }

    @Override
    public String toString() {
        return "FormResult{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", password='" + password + '\'' +
                ", createdTimestamp=" + createdTimestamp +
                '}';
    }
}
