package nz.ac.canterbury.seng302.homehelper.validator;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.regex.Pattern;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;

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
     * Checks the input country to see that it contains no special characters except
     * letters, hyphen, apostrophe and a single space
     * <br><br>
     * Note: This regex expression was obtained from regex101 and modified with Gemini
     *
     * @param country the input string country
     * @return true if country matches the regex
     */

    private boolean isValidCountryFormat(String country) {
        String regexPatternCountry = "^[\\p{L}\\p{M}\\p{Lo}'\\-་]*(?:\\s[\\p{L}\\p{M}\\p{Lo}'\\-་]*)?$";
        return Pattern.compile(regexPatternCountry).matcher(country).matches();
    }

    /**
     * Checks the input postcode to see that it contains no special characters except
     * letters, number and a single space
     * <br><br>
     * Note: This regex expression was obtained from regex101 and modified with Gemini
     *
     * @param postcode the input string postcode
     * @return true if postcode matches the regex
     */

    private boolean isValidPostcodeFormat(String postcode) {
        String regexPatternPostcode = "^(?!.* .* .*)[\\p{L}\\p{N} ]*$";
        return Pattern.compile(regexPatternPostcode).matcher(postcode).matches();
    }

    /**
     * Checks the input suburb to see that it contains no special characters except
     * letters, hyphen, apostrophe, number and space
     * <br><br>
     * Note: This regex expression was obtained from regex101 and modified with Gemini
     *
     * @param suburb the input string suburb
     * @return true if suburb matches the regex
     */

    private boolean isValidSuburbFormat(String suburb) {
        String regexPatternSuburb = "^[\\p{L}\\p{M}\\p{Lo}\\s'\\-་\\p{N}]+$";
        return Pattern.compile(regexPatternSuburb).matcher(suburb).matches();
    }

    /**
     * Checks the input city to see that it contains no special characters except
     * letters, hyphen, apostrophe and space
     * <br><br>
     * Note: This regex expression was obtained from regex101 and modified with Gemini
     *
     * @param city the input string city
     * @return true if city matches the regex
     */

    private boolean isValidCityFormat(String city) {
        String regexPatternCity = "^[\\p{L}\\s'-]+$";
        return Pattern.compile(regexPatternCity).matcher(city).matches();
    }


    /**
     * Checks the input street address to see that it contains no special characters except
     * letters, hyphen, apostrophe, number, space and dot
     * <br><br>
     * Note: This regex expression was obtained from regex101 and modified with Gemini
     *
     * @param streetAddress the input string street address
     * @return true if street address matches the regex
     */

    private boolean isValidStreetAddressFormat(String streetAddress) {
        String regexPatternStreetAddress = "^[\\p{L}\\p{M}\\p{Lo}\\s'\\-་\\p{N}.]+$";
        return Pattern.compile(regexPatternStreetAddress).matcher(streetAddress).matches();
    }

    // Shouldnt produce errors as may not be an error
    public boolean userLocationNotNull(String streetAddress, String suburb, String city, String postcode, String country, Map<String, String> errors) {
        if (streetAddress == null) {
            addErrorsToMap(errors, STREET_ADDRESS_ERROR_ATTRIBUTE, INVALID_STREET_ADDRESS_NAME);
            return false;
        } else if (city == null) {
            addErrorsToMap(errors, CITY_ERROR_ATTRIBUTE, INVALID_CITY_NAME);
            return false;
        } else if (postcode == null) {
            addErrorsToMap(errors, POSTCODE_ERROR_ATTRIBUTE, INVALID_POSTCODE_NUMBER);
            return false;
        } else if (country == null) {
            addErrorsToMap(errors, COUNTRY_ERROR_ATTRIBUTE, INVALID_COUNTRY_NAME);
            return false;
        }
        return true;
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
        } else if (!isValidCityFormat(city)) {
            addErrorsToMap(errors, CITY_ERROR_ATTRIBUTE, INVALID_CITY_NAME);
            return false;
        } else if (!isValidPostcodeFormat(postcode)) {
            addErrorsToMap(errors, POSTCODE_ERROR_ATTRIBUTE, INVALID_POSTCODE_NUMBER);
            return false;
        } else if (!isValidCountryFormat(country)) {
            addErrorsToMap(errors, COUNTRY_ERROR_ATTRIBUTE, INVALID_COUNTRY_NAME);
            return false;
        } else if (suburb != null) {
            if (!isValidSuburbFormat(suburb)) {
                addErrorsToMap(errors, SUBURB_ERROR_ATTRIBUTE, INVALID_SUBURB_NAME);
                return false;
            }
        }
        return true;
    }
}
