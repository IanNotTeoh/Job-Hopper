package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.persistence.OptimisticLockException;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * This is a dedicated class for any transactional functions relating to points
 * <p>
 * The reason why this cannot be placed in {@link PointsService} is because self-invoked @Transactional
 * methods are ineffective, hence they must be in a different class.
 */
@Service
public class PointsTransactionService {

    private static final int MAX_RETRIES = 5;
    private final UserService userService;

    public PointsTransactionService(UserService userService) {
        this.userService = userService;
    }

    /**
     * Simple service method to change a set user's points by the requested amount, which can be positive or negative.
     * This is essentially a simple arithmetic operation; however, the method is named in such a way to prevent confusion
     * whether it can accept negative inputs for the point value.
     * Also checks to make sure points don't overflow or go below 0
     *
     * @param userId       The ID of the user that we are changing the points total of
     * @param pointsChange The Long amount that we are changing the points by, which may be negative.
     */
    @Transactional
    public void changeUserPoints(Long userId, BigDecimal pointsChange) {
        int attempt = 0;
        while (true) {
            try {
                UserProfile user = userService.getUserById(userId).orElse(null);
                if (user != null) {
                    BigDecimal currentPoints = user.getPoints();
                    try {
                        BigDecimal newPoints = currentPoints.add(pointsChange);
                        if(newPoints.compareTo(BigDecimal.ZERO) < 0) {
                            user.setPoints(BigDecimal.ZERO);
                        }  else{
                            user.setPoints(newPoints);
                        }
                    } catch (ArithmeticException e) {
                        // TODO: We need a maximum number value to put here! Currently leaving points untouched for such operations
                        //user.setPoints(Long.MAX_VALUE);
                    }
                    userService.updateUser(user);
                }
                return;
            } catch (OptimisticLockException e) {
                if (++attempt >= MAX_RETRIES) throw e;
            }
        }
    }
}
