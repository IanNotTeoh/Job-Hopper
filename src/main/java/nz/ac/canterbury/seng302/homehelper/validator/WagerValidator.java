package nz.ac.canterbury.seng302.homehelper.validator;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;

@Service
public class WagerValidator {
    private final UserRepository userRepository;

    public WagerValidator(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Takes the original error message and adds the new error message as a newline
     *
     * @param originalErrorMessage the original string message
     * @param newErrorMessage      the new message to append to it
     * @return the conjoined error message
     */
    private static String conjoinErrorMessage(String originalErrorMessage, String newErrorMessage) {
        if (originalErrorMessage.isEmpty()) {
            return newErrorMessage;
        } else {
            return originalErrorMessage + "\n" + newErrorMessage;
        }
    }

    /**
     * Validates that the user does have enough tickets to wager, and that the wagered amount does not exceed the
     * user's current balance. The validation for the wager amount being a Long type is already done by the controller
     * endpoint by default and the front end, so we only need to check for negativity and 0.
     * <p>
     * If the user is not found, we return an "Invalid Wager Request" as to not give away that the user does not exist
     * due to people being able to potentially curl to the controller endpoint and find out which users exist.
     *
     * @param userId      the user id
     * @param wagerAmount the wager amount
     * @return a string of error messages joined via \n newline characters
     */
    public String validateWagerRequest(Long userId, BigDecimal wagerAmount) {
        String errorMessage = "";
        UserProfile userProfile = userRepository.findById(userId).orElse(null);
        if (userProfile == null) {
            return INVALID_WAGER_REQUEST;
        }
        if (wagerAmount == null || wagerAmount.compareTo(BigDecimal.ONE) < 0 || wagerAmount.scale() > 2) {
            errorMessage = INVALID_WAGER_TYPE;
        }
        if (wagerAmount != null && wagerAmount.compareTo(userProfile.getPoints()) > 0) {
            errorMessage = conjoinErrorMessage(errorMessage, WAGER_TOO_LARGE_ERROR);
        }
        if (userProfile.getTicketBalance() < 1) {
            errorMessage = conjoinErrorMessage(errorMessage, NEED_AT_LEAST_ONE_TICKET_ERROR);
        }
        return errorMessage;
    }

    public String validateTileIndex(int tilePressIndex) {
        String errorMessage = "";
        if (tilePressIndex < 1 || tilePressIndex >= 25) {
            errorMessage =INVALID_TILE_INDEX;
        }
        return errorMessage;
    }
}
