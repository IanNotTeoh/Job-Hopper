package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PointsService {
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
    public void changeUserPoints(Long userId, Long pointsChange) {
        UserProfile user = userService.getUserById(userId).orElse(null);
        if (user != null) {
            Long currentPoints = user.getPoints();
            user.setPoints(currentPoints + pointsChange);
            userService.updateUser(user);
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
