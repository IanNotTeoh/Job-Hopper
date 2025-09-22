package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


/**
 * The UserProfile class that stores information about Users.
 */
@Entity
@Table(name = "tab_user")
public class UserProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long uid;

    @Column(nullable = false)
    private String firstName;

    @Column()
    private String lastName;

    @Column(nullable = false, unique = true, length = 320)
    private String email;

    @Column(name = "image_data", length = 1024)
    private String profilePicFilePath;

    @Column()
    private UUID resetCode;

    @Column(name = "points", nullable = false, precision = 19)
    private BigDecimal points = new BigDecimal(50L);

    @Column(name = "ticket_balance", nullable = false)
    private Long ticketBalance = 0L;

    @Column(name = "last_daily_ticket_date")
    private LocalDate lastDailyTicketDate;

    @Column(nullable = false)
    private int level = 1;

    /**
     * The hashed version of the password
     */
    @Column(nullable = false)
    private String password;

    @Column
    private LocalDate createdTimestamp;

    @Column()
    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id")
    private List<Authority> userRoles;


    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id")
    private List<RenovationRecord> renovationRecords;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "location_id")
    private Location location;

    @ManyToMany(mappedBy = "jobWorkers", fetch = FetchType.LAZY)
    private List<JobPosting> jobsWorkedOn;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_theme",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "theme_id")
    )
    private List<Theme> themes = new ArrayList<>();

    /**
     * The currently active theme
     * <p>
     * If it is null, the default theme is assumed to be used
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "active_theme_id", foreignKey = @ForeignKey(name = "fk_user_active_theme"))
    private Theme activeTheme;


    /**
     * This column here is to make sure the user maintains consistent.
     * While using it, each transaction that reads user data holds the value of the version property. (when fetching)
     * Before the transaction wants to make an update, it checks the version property again. (calling .update() or .save())
     * If the value has changed in the meantime, an OptimisticLockException is thrown.
     * Otherwise, the transaction commits the update and increments a value version property.
     * <p>
     * DO NOT SET THE VALUE, SPRING JPA WILL HANDLE THE AUTOMATED SETTING
     */
    @Version
    private long version;

    /**
     * Constructor required by JPA for entity instantiation
     **/
    public UserProfile() {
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
     * @param points     the number of points a user has
     */
    public UserProfile(String firstName, String lastName, String email, String profilePic, String password,
                       BigDecimal points) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.profilePicFilePath = profilePic;
        this.password = password;
        this.renovationRecords = new ArrayList<>();
        this.points = points;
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
    public UserProfile(String firstName, String lastName, String email, String profilePic, String password) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.profilePicFilePath = profilePic;
        this.password = password;
        this.renovationRecords = new ArrayList<>();
        this.points = BigDecimal.valueOf(50L);
        this.ticketBalance = 0L;
        this.lastDailyTicketDate = LocalDate.now();
    }

    /**
     * Creates a user object without a profile picture
     *
     * @param firstName the string user first name
     * @param lastName  the string user last name
     * @param email     the string user email
     * @param password  the hashed password of the user
     * @param points    the number of points a user has
     */
    public UserProfile(String firstName, String lastName, String email, String password, LocalDate createdTimestamp,
                       BigDecimal points) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.profilePicFilePath = null;
        this.createdTimestamp = createdTimestamp;
        this.renovationRecords = new ArrayList<>();
        this.themes = new ArrayList<>();
        this.points = points;
    }

    /**
     * Creates a user object without a profile picture and timestamp
     *
     * @param firstName the string user first name
     * @param lastName  the string user last name
     * @param email     the string user email
     * @param password  the hashed password of the user
     * @param points    the number of points a user has
     */
    public UserProfile(String firstName, String lastName, String email, String password, BigDecimal points) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.profilePicFilePath = null;
        this.renovationRecords = new ArrayList<>();
        this.points = points;
    }

    /**
     * Grants the specified authority to the user by adding it to the userRoles list.
     * If the list is null, it initializes a new list before adding the authority.
     *
     * @param authority the authority to be granted to the user, represented as a String.
     */

    public void grantAuthority(String authority) {
        if (userRoles == null)
            userRoles = new ArrayList<>();
        userRoles.add(new Authority(authority));
    }

    /**
     * Retrieves a list of granted authorities for the user.
     * Converts user roles into Spring Security's "GrantedAuthority"
     * format.
     *
     * @return the user's authorities as a list of GrantedAuthority
     * which Spring Security can understand.
     */

    public List<GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();
        this.userRoles.forEach(authority -> authorities.add(new SimpleGrantedAuthority(authority.getRole())));
        return authorities;
    }

    public List<RenovationRecord> getRenovationRecords() {
        return renovationRecords;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getProfilePicFilePath() {
        return profilePicFilePath;
    }

    public void setProfilePicFilePath(String imagePath) {
        profilePicFilePath = imagePath;
    }

    public List<JobPosting> getJobsWorkedOn() {
        return jobsWorkedOn;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String hashedPassword) {
        password = hashedPassword;
    }

    public Long getUid() {
        return uid;
    }

    public LocalDate getCreatedTimestamp() {
        return createdTimestamp;
    }

    public void setCreatedTimestamp(LocalDate createdTimestamp) {
        this.createdTimestamp = createdTimestamp;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public UUID getResetPasswordCode() {
        return resetCode;
    }

    public void setResetPasswordCode(UUID resetCode) {
        this.resetCode = resetCode;
    }

    public BigDecimal getPoints() {
        return points;
    }

    public void setPoints(BigDecimal points) {
        this.points = points.setScale(4, RoundingMode.HALF_UP);
    }

    public Long getTicketBalance() {
        return ticketBalance;
    }

    public void setTicketBalance(Long ticketBalance) {
        this.ticketBalance = ticketBalance;
    }

    public LocalDate getLastDailyTicketDate() {
        return lastDailyTicketDate;
    }

    /**
     * Sets the day of when user last claimed their daily tickets.
     * MUST BE IN PAST/CURRENT DATE
     */
    public void setLastDailyTicketDate(LocalDate lastDailyTicketDate) {
        this.lastDailyTicketDate = lastDailyTicketDate;
    }

    public List<Theme> getThemes() {
        return themes;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public Theme getActiveTheme() {
        return activeTheme;
    }

    public void setActiveTheme(Theme activeTheme) {
        this.activeTheme = activeTheme;
    }
}