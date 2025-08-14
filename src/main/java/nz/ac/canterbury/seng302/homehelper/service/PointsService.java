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
        if (user != null) {
            Long currentPoints = user.getPoints();
            user.setPoints(currentPoints + pointsChange);
            userService.updateUser(user);
        } else {
            logger.info("User not found, cannot update points");
        }
    }

    /**
     * Service method to perform the point distribution for all workers of a selected posted job.
     *
     * This method first verifies that the stored points on the job are as expected to ensure that
     *  the correct amounts of points are distributed according to what the job has.
     * It also ensures that the job is marked as completed, which happens directly before this method
     *  is called in the job completion POST request.
     *
     * The list of the job's workers, as per the moment of the job's completion, is fetched and iterated through
     *  to assign the appropriate amount of points to each worker. If this function is called again due to an exploit,
     *  then no point benefit is gained by any user due to the stored points of the job being set to 0.
     *
     * @param jobPosting The posted job that we are distributing the points from.
     */
    public void distributeFromJobCompletion(JobPosting jobPosting) {
        if (jobPosting != null) {
            List<UserProfile> workerList = jobPosting.getJobWorkers();
            int pointsPerWorker = jobPosting.getPointValue();
            int totalPoints = jobPosting.getTotalStoredPoints();

            if (jobPosting.getRequestedPeople() * pointsPerWorker == totalPoints
                    && jobPosting.getAssociatedJob().getCompleted()) {
                workerList.forEach(worker -> changeUserPoints(worker, pointsPerWorker));

                jobPosting.setTotalStoredPoints(0);
                jobPostingService.updateJobPosting(jobPosting);
            } else {
                logger.info("Points failed to distribute!");
            }
        }
    }
}
