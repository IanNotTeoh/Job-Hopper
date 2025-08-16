package nz.ac.canterbury.seng302.homehelper.dto;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
/**
 * A Data Transfer Object to hold id, photo and full name of user
 */
public class UserDTO {

    private Long id;
    private String userProfileImagePath;
    private String userName;

    public UserDTO(UserProfile user, String userProfileImagePath) {
        this.id = user.getUid();
        this.userName =
                user.getFirstName() + " " + user.getLastName();
        this.userProfileImagePath = userProfileImagePath;
    }

    public Long getId() {
        return id;
    }

    public String getUserProfileImagePath() {
        return userProfileImagePath;
    }

    public String getUserName() {
        return userName;
    }
}

