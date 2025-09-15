package nz.ac.canterbury.seng302.homehelper.validator;

import nz.ac.canterbury.seng302.homehelper.entity.Theme;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;

@Service
public class PurchaseValidator {
    /**
     * adds errorAttribute: errorMessage entries to the map of errors
     * if an entry for an errorAttribute already exists, add the new error message as a newline
     * to the entry
     *
     * @param errors         map of errors
     * @param errorAttribute the errorAttribute
     * @param errorMessage   the errorMessage to be added
     */
    private static void addErrorsToMap(Map<String, String> errors, String errorAttribute, String errorMessage) {
        if (errors.containsKey(errorAttribute)) {
            errors.put(errorAttribute, errors.get(errorAttribute) + "<br>" + errorMessage);
        } else {
            errors.put(errorAttribute, errorMessage);
        }
    }

    /**
     * Validates a purchase by checking whether the provided user points are sufficient
     * to cover the specified price. If the validation fails, error messages are added
     * to the given error map.
     *
     * @param price      the price of the item to be purchased
     * @param userPoints the available points the user has for making the purchase
     * @param errors     the map to which validation errors will be added
     * @return the updated map of errors containing any validation messages
     */
    public Map<String, String> validateFunds(Integer price, BigDecimal userPoints, Map<String, String> errors) {
        if (price == null || userPoints.compareTo(BigDecimal.valueOf(price)) < 0) {
            addErrorsToMap(errors, INVALID_PURCHASE_ATTRIBUTE, INVALID_POINT_AMOUNT);
        }
        return errors;
    }

    /**
     * Validates whether the specified theme is already associated with the user's profile.
     * If the theme is found to be a duplicate, an error message is added to the provided error map.
     *
     * @param user   the user profile to check for duplicate themes
     * @param theme  the theme to verify for duplication in the user's profile
     * @param errors the map to which validation errors will be added
     * @return the updated map of errors containing any validation messages
     */
    public Map<String, String> validateNoDuplicateTheme(UserProfile user, Theme theme, Map<String, String> errors) {
        if (user.getThemes().contains(theme)) {
            addErrorsToMap(errors, INVALID_PURCHASE_ATTRIBUTE, INVALID_DUPLICATE_PURCHASE);
        }
        return errors;
    }
}
