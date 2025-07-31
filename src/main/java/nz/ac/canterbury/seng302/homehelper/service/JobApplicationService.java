package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.JobApplication;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.repository.JobApplicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobApplicationService {
    private final JobApplicationRepository jobApplicationRepository;


    @Autowired
    public JobApplicationService(JobApplicationRepository jobApplicationRepository) {
        this.jobApplicationRepository = jobApplicationRepository;
    }
     public JobApplication getJobApplication( long jobApplicationId) {
        return jobApplicationRepository.findById(jobApplicationId).orElse(null);
     }
     public List<JobApplication> getJobApplications() {
        return jobApplicationRepository.findAll();
     }


     public JobApplication saveJobApplication(JobApplication jobApplication, JobPosting jobPosting) {
       return jobApplicationRepository.save(jobApplication);
     }





}
