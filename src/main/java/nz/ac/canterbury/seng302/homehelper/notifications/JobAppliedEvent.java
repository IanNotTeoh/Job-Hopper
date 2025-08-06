package nz.ac.canterbury.seng302.homehelper.notifications;

import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;


public class JobAppliedEvent {
    private final JobPosting job;
    private final UserProfile applicant;

    public JobAppliedEvent(JobPosting job, UserProfile applicant) {
        this.job       = job;
        this.applicant = applicant;
    }
    public JobPosting getJob()          { return job; }
    public UserProfile getApplicant()   { return applicant; }
}
