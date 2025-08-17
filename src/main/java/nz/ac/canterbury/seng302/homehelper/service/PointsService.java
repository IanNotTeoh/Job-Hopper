package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import jakarta.persistence.OptimisticLockException;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PointsService {
    private static final int MAX_RETRIES = 5;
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
     * @param userId The ID of the user that we are changing the points total of
     * @param pointsChange The Long amount that we are changing the points by, which may be negative.
     */

    @Transactional
    public void changeUserPoints(Long userId, Long pointsChange) {
        int attempt = 0;
        while (true) {
            try {
                UserProfile user = userService.getUserById(userId).orElse(null);
                if (user != null) {
                    long currentPoints = user.getPoints();
                    user.setPoints(currentPoints + pointsChange);
                    userService.updateUser(user);
                }
                return;
            } catch (OptimisticLockException e) {
                if (++attempt >= MAX_RETRIES) throw e;
            }
        }
    }

    /**
     * Returns the user's points
     *
     * @param userId id of the user
     * @return the user points, null if userid is invalid
     */
    public Long getUserPoints(Long userId) {
        UserProfile user = userService.getUserById(userId).orElse(null);
        if (user != null) {
            return user.getPoints();
        } else {
            return null;
        }
    }

    /**
     * Service method to perform the point distribution for all workers of a selected posted job.
     *
     * This method first verifies that the number of workers on the job are as expected to ensure that
     *  the number of points put into the posting by the user is the same as the number of points coming out.
     * It also ensures that the job is marked as completed, which happens directly before this method
     *  is called in the job completion POST request.
     *
     * The list of the job's workers, as per the moment of the job's completion, is fetched and iterated through
     *  to assign the appropriate amount of points to each worker.
     * In addition, this method invokes a helper function to refund any unused points
     * back to the job owner when fewer workers are assigned than originally requested.
     *
     * @param jobPostingId The ID for the posted job that we are distributing the points from.
     */
    public void distributePointsOnJobCompletion(Long jobPostingId) {
        Optional<JobPosting> distributePosting =jobPostingService.getJobPostingById(jobPostingId);
        if (distributePosting.isPresent()) {
            JobPosting jobPosting = distributePosting.get();
            List<UserProfile> workerList = jobPosting.getJobWorkers();
            int pointsPerWorker = jobPosting.getPointValue();

            if (jobPosting.getRequestedPeople() >= workerList.size()
                    && jobPosting.getAssociatedJob().getCompleted()) {
                workerList.forEach(worker -> changeUserPoints(worker.getUid(), pointsPerWorker));
                refundUnusedPointsToOwner(jobPosting);
                jobPostingService.updateJobPosting(jobPosting);

            } else {
                logger.info("Points failed to distribute!");
            }
        }
    }

    /**
     * Refunds unused points to the job owner if fewer workers were assigned than originally requested.
     *
     * <p>When a job is completed, the job owner allocates points based on the requested number of workers.
     * If the actual number of assigned workers is less than requested, this method calculates the difference
     * (shortfall) and refunds the unused points back to the job owner's account.</p>
     *
     * <p>The calculation is:</p>
     * <pre>
     *   unusedPoints = (requestedWorkersCount - assignedWorkersCount) * pointsPerWorker
     * </pre>
     *
     * @param jobPosting the job posting whose owner may be eligible for a refund
     */
    public void refundUnusedPointsToOwner(JobPosting jobPosting) {
        int requestedWorkersCount = jobPosting.getRequestedPeople();
        int assignedWorkersCount = jobPosting.getJobWorkers().size();
        int pointsPerWorker = jobPosting.getPointValue();
        if (requestedWorkersCount > assignedWorkersCount) {
            int workerDeficit = requestedWorkersCount -assignedWorkersCount;
            int pointToReturn = pointsPerWorker * workerDeficit;
            UserProfile jobOwner =
                    jobPostingService.getOwnerOfPostedJob(jobPosting.getJobPostingId());
            changeUserPoints(jobOwner.getUid(), pointToReturn);
        }
    }
}
