package nz.ac.canterbury.seng302.homehelper.notifications;

import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;

/**
 * Event class for when user applies to a job
 * Contains the job posting details and the profile of the applicant.
 */
public class JobApplicationEvent {
    private final JobPosting jobPosting;
    private final UserProfile applicant;

    public JobApplicationEvent(JobPosting jobPosting, UserProfile applicant) {
        this.jobPosting = jobPosting;
        this.applicant = applicant;
    }

    public JobPosting getJobPosting() {
        return jobPosting;
    }

    public UserProfile getApplicant() {
        return applicant;
    }
}
