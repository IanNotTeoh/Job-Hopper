package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

/**
 * Object Authority stores UserProfile roles , it holds the string
 * representation of the user's role
 */
@Entity
public class Authority {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "authority_id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private UserProfile user;

    @Column()
    private String role;

    /**
     * Constructor required by JPA for entity instantiation
     **/
    protected Authority() {
    }

    /**
     * Creates an Authority object
     *
     * @param role the string Authority role.
     */
    public Authority(String role) {
        this.role = role;
    }

    /**
     * Retrieves the role of Authority object
     *
     * @return role String of the Authority
     */
    public String getRole() {
        return role;
    }
}