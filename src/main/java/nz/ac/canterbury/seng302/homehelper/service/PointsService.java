package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.persistence.OptimisticLockException;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PointsService {
    private static final int MAX_RETRIES = 5;
    private final UserService userService;
    Logger logger = LoggerFactory.getLogger(JobApplicationService.class);

    public PointsService(UserService userService) {
        this.userService = userService;
    }

    /**
     * Simple service method to change a set user's points by the requested amount, which can be positive or negative.
     * This is essentially a simple arithmetic operation; however, the method is named in such a way to prevent confusion
     * as to whether it can accept negative inputs for the point value.
     *
     * @param userId       The if of the user that we are changing the points total of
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
}
