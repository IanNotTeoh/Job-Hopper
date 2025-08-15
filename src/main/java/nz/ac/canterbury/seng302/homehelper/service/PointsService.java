package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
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
     * @param user The user that we are changing the points total of
     * @param pointsChange The Long amount that we are changing the points by, which may be negative.
     */
    public void changeUserPoints(UserProfile user, Long pointsChange) {
        Long currentPoints = user.getPoints();
        user.setPoints(currentPoints + pointsChange);
        userService.updateUser(user);
    }
}
