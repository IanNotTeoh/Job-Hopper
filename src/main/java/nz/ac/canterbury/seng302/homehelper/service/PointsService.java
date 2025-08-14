package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PointsService {
    private final JobPostingRepository jobPostingRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final JobPostingService jobPostingService;
    Logger logger = LoggerFactory.getLogger(JobApplicationService.class);

    public PointsService(JobPostingRepository jobPostingRepository, UserRepository userRepository, UserService userService, JobPostingService jobPostingService) {
        this.jobPostingRepository = jobPostingRepository;
        this.userRepository = userRepository;
        this.userService = userService;
        this.jobPostingService = jobPostingService;
    }

    /**
     * Simple service method to change a set user's points by the requested amount, which can be positive or negative.
     * This is essentially a simple arithmetic operation; however, the method is named in such a way to prevent confusion
     * as to whether it can accept negative inputs for the point value.
     *
     * @param user The user that we are changing the points total of
     * @param pointsChange The Long amount that we are changing the points by, which may be negative.
     */
    public void changeUserPoints(UserProfile user, Long pointsChange) {
        Long currentPoints = user.getPoints();
        user.setPoints(currentPoints + pointsChange);
        userService.updateUser(user);
    }

    public void distributeFromJobCompletion(JobPosting jobPosting) {
        List<UserProfile> workerList = jobPosting.getJobWorkers();
        Long pointsPerWorker = (long) jobPosting.getPointValue();
        //TODO: replace '1' placeholder with the job posting's total stored points and abstract this, plus other checks, to a helper function
        if (jobPosting.getRequestedPeople() * pointsPerWorker == 1) {
            workerList.forEach(worker -> changeUserPoints(worker, pointsPerWorker));
            //TODO: set job posting's stored points to 0
            UserProfile jobOwner = jobPostingService.getOwnerOfPostedJob(jobPosting.getJobPostingId());
            if (jobOwner != null) {
                //TODO: replace placeholder as above
                Long remainingPoints = 1 - (pointsPerWorker * workerList.size());
                changeUserPoints(jobOwner, remainingPoints);
            }
        }
    }
}
