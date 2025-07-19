package nz.ac.canterbury.seng302.homehelper.validator;

import nz.ac.canterbury.seng302.homehelper.utility.InputNormalisation;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Pattern;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;

@Service
public class LocationValidator {

    /**
     * Defines the max character limits for the specified fields
     */
    private static final int STREET_ADDRESS_MAX_CHAR_LIMIT = 94;
    private static final int SUBURB_MAX_CHAR_LIMIT = 50;
    private static final int CITY_MAX_CHAR_LIMIT = 50;
    private static final int POSTCODE_MAX_CHAR_LIMIT = 16;
    private static final int COUNTRY_MAX_CHAR_LIMIT = 57;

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
     * Checks to see that all required fields for location are provided
     *
     * @param streetAddress user entered street address
     * @param city          user entered city
     * @param postcode      user entered postcode
     * @param country       user entered country
     * @param errors        map of errorAttribute : errorMessage. Empty if no errors
     * @return true if all required fields are not null
     */
    public boolean checkRequiredFieldsNotNull(String streetAddress, String city, String postcode, String country, Map<String, String> errors) {
        boolean isValid = true;
        if (streetAddress == null || streetAddress.trim().isEmpty()) {
            addErrorsToMap(errors, STREET_ADDRESS_ERROR_ATTRIBUTE, STREET_ADDRESS_EMPTY);
            isValid = false;
        }
        if (city == null || city.trim().isEmpty()) {
            addErrorsToMap(errors, CITY_ERROR_ATTRIBUTE, CITY_EMPTY);
            isValid = false;
        }
        if (postcode == null || postcode.trim().isEmpty()) {
            addErrorsToMap(errors, POSTCODE_ERROR_ATTRIBUTE, POSTCODE_EMPTY);
            isValid = false;
        }
        if (country == null || country.trim().isEmpty()) {
            addErrorsToMap(errors, COUNTRY_ERROR_ATTRIBUTE, COUNTRY_EMPTY);
            isValid = false;
        }
        return isValid;
    }

    /**
     * Checks to see that all required fields for location are provided
     *
     * @param city   user entered city
     * @param errors map of errorAttribute : errorMessage. Empty if no errors
     * @return true if all required fields are not null
     */
    public boolean checkRequiredJobFieldsNotNull(String city, Map<String, String> errors) {
        boolean isValid = true;
        if (city == null || city.trim().isEmpty()) {
            addErrorsToMap(errors, CITY_ERROR_ATTRIBUTE, CITY_EMPTY);
            isValid = false;
        }
        return isValid;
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
     * Checks the input city to see that it contains no special characters except
     * letters, hyphen, apostrophe, number, space and dot
     * <p>
     * This is identical to the Street Address format, and will be used for the city inputs for the Job locations.
     * In future, this style of regex checking will be applied to all city inputs.
     *
     * @param city the input string city
     * @return true if city matches the regex
     */
    private boolean isValidCityFormatWithNumbers(String city) {
        String regexPatternCity = "^[\\p{L}\\p{M}\\p{Lo}\\s'\\-་\\p{N}.]+$";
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

    /**
     * Checks to see if even one of the location field is provided. If so, it is assumed the user
     * wants to submit a location and validation should occur
     *
     * @param streetAddress street address string
     * @param suburb        suburb string
     * @param city          city string
     * @param postcode      postcode string
     * @param country       country string
     * @return true if at least one field is present
     */
    public boolean shouldCheckLocation(String streetAddress, String suburb, String city, String postcode, String country) {
        List<String> fields = Arrays.asList(streetAddress, suburb, city, postcode, country);
        return fields.stream().anyMatch(f -> f != null && !f.trim().isEmpty());
    }

    /**
     * Checks to see if even one of the location field is provided. If so, it is assumed the user
     * wants to submit a location and validation should occur
     *
     * @param suburb suburb string
     * @param city   city string
     * @return true if at least one field is present
     */
    public boolean shouldCheckJobLocation(String suburb, String city) {
        List<String> fields = Arrays.asList(suburb, city);
        return fields.stream().anyMatch(f -> f != null && !f.trim().isEmpty());
    }

    /**
     * Checks to see if there are any errors relating to location
     *
     * @param errorAttributes error attribute key set
     * @return true if there are location errors
     */
    public boolean hasLocationErrors(Set<String> errorAttributes) {
        if (errorAttributes.contains(STREET_ADDRESS_ERROR_ATTRIBUTE)) {
            return true;
        }
        if (errorAttributes.contains(SUBURB_ERROR_ATTRIBUTE)) {
            return true;
        }
        if (errorAttributes.contains(CITY_ERROR_ATTRIBUTE)) {
            return true;
        }
        if (errorAttributes.contains(COUNTRY_ERROR_ATTRIBUTE)) {
            return true;
        }
        return errorAttributes.contains(POSTCODE_ERROR_ATTRIBUTE);
    }


    /**
     * Helper method to validate a single field for format and length if its not null and empty
     * If validation fails, errors are added to the map
     *
     * @param value                    the fields value
     * @param errors                   Map to store the errors
     * @param errorAttribute           attribute key for errors
     * @param invalidFormateMessage    error message for invalid format
     * @param maxLengthExceededMessage error message for exceeding max length for field
     * @param maxLength                the maximum allowed length for a field
     * @param formatValidator          a predicate to validate the fields format
     * @return True if field is value, false if not
     */
    private boolean validateField(String value, Map<String, String> errors, String errorAttribute,
                                  String invalidFormateMessage, String maxLengthExceededMessage,
                                  int maxLength, Predicate<String> formatValidator) {
        if (value != null && !value.trim().isEmpty()) {
            if (!formatValidator.test(value)) {
                addErrorsToMap(errors, errorAttribute, invalidFormateMessage);
            }
            InputNormalisation.checkTextLengthLimit(value, errors, errorAttribute, maxLengthExceededMessage, maxLength);
        }
        return errors.isEmpty();
    }

    /**
     * Checks the location inputs to make sure all of their formatting and length is correct
     * Before method is called, checks that all fields are not empty
     * Checks only the required fields are not null
     * Then checks within each field that they are not null
     *
     * @param streetAddress user entered street address
     * @param suburb        user entered suburb
     * @param city          user entered city
     * @param postcode      user entered postcode
     * @param country       user entered country
     * @param errors        map of errorAttribute : errorMessage. Empty if no errors
     * @return returns true if each location attribute format and length is valid,  false if not
     */
    public boolean validFormatLocation(String streetAddress, String suburb, String city, String postcode, String country, Map<String, String> errors) {
        boolean isValid = true;
        isValid = checkRequiredFieldsNotNull(streetAddress, city, postcode, country, errors);

        if (!validateField(streetAddress, errors, STREET_ADDRESS_ERROR_ATTRIBUTE, INVALID_STREET_ADDRESS_NAME,
                STREET_ADDRESS_MAX_CHAR_EXCEEDED, STREET_ADDRESS_MAX_CHAR_LIMIT, this::isValidStreetAddressFormat)) {
            isValid = false;
        }

        if (!validateField(city, errors, CITY_ERROR_ATTRIBUTE, INVALID_CITY_NAME,
                CITY_MAX_CHAR_EXCEEDED, CITY_MAX_CHAR_LIMIT, this::isValidCityFormat)) {
            isValid = false;
        }

        if (!validateField(postcode, errors, POSTCODE_ERROR_ATTRIBUTE, INVALID_POSTCODE_NUMBER,
                POSTCODE_MAX_CHAR_EXCEEDED, POSTCODE_MAX_CHAR_LIMIT, this::isValidPostcodeFormat)) {
            isValid = false;
        }

        if (!validateField(country, errors, COUNTRY_ERROR_ATTRIBUTE, INVALID_COUNTRY_NAME,
                COUNTRY_MAX_CHAR_EXCEEDED, COUNTRY_MAX_CHAR_LIMIT, this::isValidCountryFormat)) {
            isValid = false;
        }

        if (!validateField(suburb, errors, SUBURB_ERROR_ATTRIBUTE, INVALID_SUBURB_NAME,
                SUBURB_MAX_CHAR_EXCEEDED, SUBURB_MAX_CHAR_LIMIT, this::isValidSuburbFormat)) {
            isValid = false;
        }
        return isValid;
    }

    /**
     * Checks the location inputs to make sure all of their formatting and length is correct
     * Before method is called, checks that all fields are not empty
     * Checks only the required fields are not null
     * Then checks within each field that they are not null
     *
     * @param suburb user entered suburb
     * @param city   user entered city
     * @param errors map of errorAttribute : errorMessage. Empty if no errors
     * @return returns true if each location attribute format and length is valid,  false if not
     */
    public boolean validFormatJobLocation(String suburb, String city, Map<String, String> errors) {
        boolean isValid = true;
        isValid = checkRequiredJobFieldsNotNull(city, errors);
        if (!validateField(city, errors, CITY_ERROR_ATTRIBUTE, INVALID_CITY_NAME,
                CITY_MAX_CHAR_EXCEEDED, CITY_MAX_CHAR_LIMIT, this::isValidCityFormatWithNumbers)) {
            isValid = false;
        }

        if (!validateField(suburb, errors, SUBURB_ERROR_ATTRIBUTE, INVALID_SUBURB_NAME,
                SUBURB_MAX_CHAR_EXCEEDED, SUBURB_MAX_CHAR_LIMIT, this::isValidSuburbFormat)) {
            isValid = false;
        }
        return isValid;
    }
}