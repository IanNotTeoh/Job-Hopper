package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.JobApplication;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.JobApplicationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobApplicationService {
    private final JobApplicationRepository jobApplicationRepository;
    private final JobPostingRepository jobPostingRepository;
    private final UserRepository userRepository;


    @Autowired
    public JobApplicationService(JobApplicationRepository jobApplicationRepository, JobPostingRepository jobPostingRepository, UserRepository userRepository) {
        this.jobApplicationRepository = jobApplicationRepository;
        this.jobPostingRepository= jobPostingRepository;
        this.userRepository =userRepository;
    }


     public Long createApplication(long idJobPosting, String message,
                                   long userId) {
        UserProfile userProfile =
                userRepository.findById(userId).orElseThrow(()-> new RuntimeException("User not found"));
        JobPosting jobPosting =
                jobPostingRepository.findById(idJobPosting).orElseThrow(()-> new RuntimeException("JobPosting not found"));
        JobApplication jobApplication = new JobApplication(userProfile,message);
        jobApplicationRepository.save(jobApplication);
        jobPosting.addJobApplication(jobApplication);
        jobPostingRepository.save(jobPosting);
         return jobApplication.getJobPostingId();
     }




}
