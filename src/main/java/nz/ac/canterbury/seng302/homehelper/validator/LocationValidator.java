package nz.ac.canterbury.seng302.homehelper.validator;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.regex.Pattern;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;
import static org.apache.commons.lang3.ObjectUtils.allNotNull;

@Service
public class LocationValidator {
    /**
     * adds errorAttribute: errorMessage entries to the map of errors
     * if an entry for an errorAttribute already exist, add the new error message as a newline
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
     * Checks the input location to see that it contains no special characters except
     * for spaces, hyphens and apostrophes.
     * <br><br>
     * Note: This regex expression was obtained from regex101 and modified with Chatgpt
     *
     * @param location the input string location
     * @return true if location matches the regex
     */
    private boolean isValidLocationFormat(String location) {
        String regexPatternLocation = "^[\\p{L}\\p{M}\\p{Lo}\\s'\\-་]+$";
        return Pattern.compile(regexPatternLocation).matcher(location).matches();
    }

    /**
     * Checks the input location to see that it contains no special characters except
     * for a single space, hyphens and apostrophes.
     * <br><br>
     * Note: This regex expression was obtained from regex101 and modified with Gemini
     *
     * @param location the input string location
     * @return true if location matches the regex
     */

    private boolean isValidLocationFormatSingleSpace(String location) {
        String regexPatternLocationSingleSpace = "^[\\p{L}\\p{M}\\p{Lo}'\\-་]*(?:\\s[\\p{L}\\p{M}\\p{Lo}'\\-་]*)?$";
        return Pattern.compile(regexPatternLocationSingleSpace).matcher(location).matches();
    }

    /**
     * Checks the input location to see that it contains no special characters except
     * for spaces, hyphens, apostrophes and dots.
     * <br><br>
     * Note: This regex expression was obtained from regex101 and modified with Gemini
     *
     * @param location the input string location
     * @return true if location matches the regex
     */

    private boolean isValidStreetAddressFormat(String location) {
        String regexPatternStreetAddress = "^[\\p{L}\\p{M}\\p{Lo}\\s'\\-་\\p{N}.]+$";
        return Pattern.compile(regexPatternStreetAddress).matcher(location).matches();
    }

    public boolean userLocationNotNull(String streetAddress, String suburb, String city, String postcode, String country, Map<String, String> errors) {
        if (allNotNull(streetAddress, suburb, city, postcode, country)) {
            return true;
        } else return allNotNull(streetAddress, city, postcode, country) && suburb == null;
    }

    /**
     * Checks the location inputs to make sure all of their formatting is correct
     *
     * @param streetAddress user entered street address
     * @param city          user entered city
     * @param postcode      user entered postcode
     * @param country       user entered country
     * @param errors        map of errorAttribute : errorMessage. Empty if no errors
     * @return returns true if each location attribute format (besides suburb) is valid false if not
     */

    public boolean validFormatUserLocation(String streetAddress, String suburb, String city, String postcode, String country, Map<String, String> errors) {
        if (!isValidStreetAddressFormat(streetAddress)) {
            addErrorsToMap(errors, STREET_ADDRESS_ERROR_ATTRIBUTE, INVALID_STREET_ADDRESS_NAME);
            return false;
        } else if (!isValidLocationFormat(city)) {
            addErrorsToMap(errors, CITY_ERROR_ATTRIBUTE, INVALID_CITY_NAME);
            return false;
        } else if (!isValidLocationFormatSingleSpace(postcode)) {
            addErrorsToMap(errors, POSTCODE_ERROR_ATTRIBUTE, INVALID_POSTCODE_NUMBER);
            return false;
        } else if (!isValidLocationFormatSingleSpace(country)) {
            addErrorsToMap(errors, COUNTRY_ERROR_ATTRIBUTE, INVALID_COUNTRY_NAME);
            return false;
        }
        if (!isValidLocationFormat(suburb)) {
            if (suburb != null) {
                addErrorsToMap(errors, SUBURB_ERROR_ATTRIBUTE, INVALID_SUBURB_NAME);
                return false;
            }
        }
        return true;
    }
}
