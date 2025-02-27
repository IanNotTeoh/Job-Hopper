//package nz.ac.canterbury.seng302.homehelper.entity;
//
//import jakarta.persistence.*;
//
//import java.time.LocalDateTime;
//
//@Entity
//public class User {
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long uid;
//
//    @Column(nullable = false)
//    private String firstName;
//
//    @Column(nullable = true)
//    private String lastName;
//
//    @Column(nullable = false, unique = true)
//    private String email;
//
//    @Column(nullable = true)
//    private String profilePic;
//
//    @Column(nullable = false)
//    private String password;
//
//    @Column
//    private LocalDateTime createdTimestamp;
//
//    /**
//     * Creates a user object
//     * @param firstName the string user first name
//     * @param lastName the string user last name
//     * @param email the string user email
//     * @param profilePic the string file name of the profile picture
//     * @param password the hashed password of the user
//     */
//    public User(String firstName, String lastName, String email, String profilePic, String password) {
//        this.firstName = firstName;
//        this.lastName = lastName;
//        this.email = email;
//        this.profilePic = profilePic;
//        this.password = password;
//    }
//    /**
//     * Creates a user object without a profile picture
//     * @param firstName the string user first name
//     * @param lastName the string user last name
//     * @param email the string user email
//     * @param password the hashed password of the user
//     */
//    public User(String firstName, String lastName, String email, String password) {
//        this.firstName = firstName;
//        this.lastName = lastName;
//        this.email = email;
//        this.password = password;
//    }
//    /**
//     * JPA required no-args constructor
//     */
//    public User() {
//    }
//
//    public Long getUid() {
//        return uid;
//    }
//
//    public String getFirstName() {
//        return firstName;
//    }
//
//    public String getLastName() {
//        return lastName;
//    }
//
//    public String getEmail() {
//        return email;
//    }
//
//    public String getProfilePic() {
//        return profilePic;
//    }
//
//    public String getPassword() { return password; }
//
//    public LocalDateTime getCreatedTimestamp() {
//        return createdTimestamp;
//    }
//
//    public void setCreatedTimestamp(LocalDateTime createdTimestamp) {
//        this.createdTimestamp = createdTimestamp;
//    }
//
//
//}
