package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * The UserProfile class that stores information about Users.
 */
@Entity
@Table(name = "temp_user")
public class TempUser {
    @Id
    @Column()
    private Integer uniqueCode;

    @Column(nullable = false)
    private String firstName;

    @Column()
    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    /**
     * The hashed version of the password
     */
    @Column(nullable = false)
    private String password;

    @Column
    private LocalDate createdDate;

    @Column
    private LocalDateTime creationTimeStamp;

    /**
     * No cascade as to prevent the location from being deleted when temp user is removed.
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id")
    private Location location;

    /**
     * Constructor required by JPA for entity instantiation
     **/
    protected TempUser() {
        //JPA empty constructor
    }

    /**
     * Creates a user object without a profile picture
     *
     * @param firstName the string user first name
     * @param lastName  the string user last name
     * @param email     the string user email
     * @param password  the hashed password of the user
     */
    public TempUser(String firstName, String lastName, String email, String password) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public Location getLocation() {
        return location;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public LocalDateTime getCreationTimeStamp() {
        return creationTimeStamp;
    }

    public void setCreationTimeStamp(LocalDateTime creationTimeStamp) {
        this.creationTimeStamp = creationTimeStamp;
    }

    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }

    /**
     * Sets the user's password.
     *
     * @param hashedPassword the hashed password to be stored.
     */
    public void setPassword(String hashedPassword) {
        password = hashedPassword;
    }

    /**
     * This method sets the unique code when a user registers.
     * It should only be used during the registration process and not elsewhere.
     *
     * @param code the unique UUID to set for the user
     */
    public void setUniqueCode(Integer code) {
        this.uniqueCode = code;
    }

    public Integer getUniqueCode() {
        return uniqueCode;
    }

    public void setLocation(Location location) {
        this.location = location;
    }
}