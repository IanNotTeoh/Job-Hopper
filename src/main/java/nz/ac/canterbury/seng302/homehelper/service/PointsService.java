package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PointsService {
    private final UserService userService;
    private final JobPostingService jobPostingService;
    Logger logger = LoggerFactory.getLogger(PointsService.class);

    public PointsService(UserService userService, JobPostingService jobPostingService) {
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
    public void changeUserPoints(UserProfile user, int pointsChange) {
        Long currentPoints = user.getPoints();
        user.setPoints(currentPoints + pointsChange);
        userService.updateUser(user);
    }

    public void distributeFromJobCompletion(JobPosting jobPosting) {
        if (jobPosting != null) {
            List<UserProfile> workerList = jobPosting.getJobWorkers();
            int pointsPerWorker = jobPosting.getPointValue();
            int totalPoints = jobPosting.getTotalStoredPoints();

            if (jobPosting.getRequestedPeople() * pointsPerWorker == totalPoints
                    && jobPosting.getAssociatedJob().getCompleted()) {
                workerList.forEach(worker -> changeUserPoints(worker, pointsPerWorker));
                UserProfile jobOwner = jobPostingService.getOwnerOfPostedJob(jobPosting.getJobPostingId());

                if (jobOwner != null) {
                    int remainingPoints = totalPoints - (pointsPerWorker * workerList.size());
                    changeUserPoints(jobOwner, remainingPoints);
                    jobPosting.setTotalStoredPoints(0);
                    jobPostingService.updateJobPosting(jobPosting);
                }
            } else {
                logger.info("Points failed to distribute!");
            }
        }
    }
}
