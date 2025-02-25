package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;



@Entity
@Table(name = "tab_user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long uid;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = true)
    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = true)
    private String profilePic;

    @Column(nullable = false)
    private String password;

    @Column
    private LocalDateTime createdTimestamp;

    @Column()
    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id")
    private List<Authority> userRoles;

    protected User() {
        //JPA empty constructor
    }

    /**
     * Creates a user object
     *
     * @param firstName  the string user first name
     * @param lastName   the string user last name
     * @param email      the string user email
     * @param profilePic the string file name of the profile picture
     * @param password   the hashed password of the user
     */
    public User(String firstName, String lastName, String email, String profilePic, String password) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.profilePic = profilePic;
        this.password = password;
    }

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
    public void grantAuthority(String authority) {
        if (userRoles == null)
            userRoles = new ArrayList<>();
        userRoles.add(new Authority(authority));
    }

    public List<GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();
        this.userRoles.forEach(authority -> authorities.add(new SimpleGrantedAuthority(authority.getRole())));
        return authorities;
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

    public String getProfilePic() {
        return profilePic;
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

    public void setPassword(String hashedPassword) {
        password = hashedPassword;
    }
}



