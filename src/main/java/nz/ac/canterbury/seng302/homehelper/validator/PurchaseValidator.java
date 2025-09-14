package nz.ac.canterbury.seng302.homehelper.validator;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.INVALID_POINT_AMOUNT;
import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.INVALID_PURCHASE_ATTRIBUTE;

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
    public Map<String, String> validatePurchase(Integer price, BigDecimal userPoints, Map<String, String> errors) {
        if (price == null || userPoints.compareTo(BigDecimal.valueOf(price)) < 0) {
            addErrorsToMap(errors, INVALID_PURCHASE_ATTRIBUTE, INVALID_POINT_AMOUNT);
        }
        return errors;
    }
}
