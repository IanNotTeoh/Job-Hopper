package nz.ac.canterbury.seng302.homehelper.dto;

import nz.ac.canterbury.seng302.homehelper.entity.JobApplication;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;

public class UserDTO {

    private Long id;
    private String userProfileImagePath;
    private String applicantName;

    public UserDTO(UserProfile user, String userProfileImagePath) {
        this.id = user.getUid();
        this.applicantName =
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
        return applicantName;
    }
}

