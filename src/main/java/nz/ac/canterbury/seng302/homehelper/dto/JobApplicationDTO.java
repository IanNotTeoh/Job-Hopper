package nz.ac.canterbury.seng302.homehelper.dto;

import nz.ac.canterbury.seng302.homehelper.entity.JobApplication;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;

/**
 * A Data Transfer Object to hold all information needed to display a job application
 */
public class JobApplicationDTO {
    private Long id;
    private String applicationMessage;
    private UserProfile applicant;
    private String userProfleImagePath;
    private String applicantName;

    public JobApplicationDTO(JobApplication jobApplication, String userProfleImagePath) {
        this.id = jobApplication.getJobApplicationId();
        this.applicationMessage = jobApplication.getApplicationMessage();
        this.applicant = jobApplication.getUser();
        this.applicantName = jobApplication.getUser().getFirstName() + " " + jobApplication.getUser().getLastName();
        this.userProfleImagePath = userProfleImagePath;
    }

    public Long getId() {
        return id;
    }

    public String getApplicationMessage() {
        return applicationMessage;
    }

    public UserProfile getApplicant() {
        return applicant;
    }

    public String getUserProfleImagePath() {
        return userProfleImagePath;
    }

    public String getApplicantName() {
        return applicantName;
    }
}
