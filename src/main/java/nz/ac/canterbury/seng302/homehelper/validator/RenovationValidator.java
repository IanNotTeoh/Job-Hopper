package nz.ac.canterbury.seng302.homehelper.validator;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.utility.InputNormalisation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;

@Service
public class RenovationValidator {

    /**
     * Regex for making sure the date string has the right amount of digits for DD/MM/YYYY
     */
    public static final Pattern dateRegexWithSlash = Pattern.compile("^(\\d{1,2})/(\\d{1,2})/(\\d{2,4})$");
    /**
     * Regex for making sure the date string has the right amount of digits for DD-MM-YYYY
     */
    public static final Pattern dateRegexWithDash = Pattern.compile("^(\\d{1,2})-(\\d{1,2})-(\\d{2,4})$");
    /**
     * Regex for making sure the date string has the right amount of digits for DD-MM-YYYY
     */
    public static final Pattern dateRegexWithDot = Pattern.compile("^(\\d{1,2})\\.(\\d{1,2})\\.(\\d{2,4})$");
    /**
     * Regex for job name, reno name and room name
     */
    private static final String REGEX_PATTERN_FOR_NAME = "^[\\p{L}\\p{M}\\p{Lo}\\p{N}\\s'’་།\\-–་,.]+$";

    private final RenovationService recordService;
    private final LocationValidator locationValidator;
    Logger logger = LoggerFactory.getLogger(RenovationValidator.class);

    @Autowired
    public RenovationValidator(RenovationService recordService) {
        this.recordService = recordService;
        this.locationValidator = new LocationValidator();
    }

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
     * Validates the input fields for a renovation record and returns a map of error messages for any validation failures.
     *
     * @param name          The name of the renovation record to validate.
     * @param description   The description of the renovation record to validate.
     * @param uid           The ID of the user associated with the renovation.
     * @param rooms         A list of either Strings or Room entities. This accounts for cases where, during editing,
     *                      some Room objects may be removed and replaced with new room names as Strings.
     * @param newRenovation A boolean indicating whether this is a new renovation (true) or an update to an existing one (false).
     * @return A map of validation errors, where the key is the field name and the value is the corresponding error message.
     * If there are no validation issues, the map will be empty.
     */

    public Map<String, String> validateRecord(String name, String description
            , int uid, List<Object> rooms, boolean newRenovation) {
        Map<String, String> errors = new HashMap<>();
        validateRenovationName(name, errors);
        if (newRenovation) {  // Only check duplicate name on renovation creation, not when editing
            duplicateRenovationName(name, uid, errors);
        }
        if (rooms != null && !rooms.isEmpty()) {
            validateRoomName(rooms, errors);
        }
        InputNormalisation.checkTextLengthLimit(description, errors, RENOVATION_DESC_ERROR_ATTRIBUTE, INVALID_RENOVATION_DESCRIPTION_LENGTH, 512);

        return errors;
    }

    public Map<String, String> validateJobPost(String jobPoints, String numWorkers, String suburb, String city) {
        HashMap<String, String> errors = new HashMap<>();
        locationValidator.validFormatJobLocation(suburb, city, errors);
        validateJobPoints(jobPoints, errors);
        validateNumWorkers(numWorkers, errors);
        return errors;
    }

    private void validateJobPoints(String pointsStr, Map<String, String> errors) {
        if (pointsStr == null || pointsStr.isEmpty()) {
            addErrorsToMap(errors, JOB_POINTS_ERROR_ATTRIBUTE, POINTS_EMPTY_ERROR);
            return;
        }

        if (!pointsStr.matches("\\d+")) {
            addErrorsToMap(errors, JOB_POINTS_ERROR_ATTRIBUTE, INVALID_POINTS_FORMAT);
            return;
        }

        int points = Integer.parseInt(pointsStr);
        if (points < 1 || points > 100) {
            addErrorsToMap(errors, JOB_POINTS_ERROR_ATTRIBUTE, POINTS_OUT_OF_BOUNDS);
        }
    }

    private void validateNumWorkers(String numWorkersStr, Map<String, String> errors) {
        if (numWorkersStr == null || numWorkersStr.isEmpty()) {
            addErrorsToMap(errors, JOB_NUM_WORKERS_ERROR_ATTRIBUTE, NUM_WORKERS_EMPTY_ERROR);
            return;
        }

        if (!numWorkersStr.matches("\\d+")) {
            addErrorsToMap(errors, JOB_NUM_WORKERS_ERROR_ATTRIBUTE, INVALID_NUM_PEOPLE_FORMAT);
            return;
        }

        if (Integer.parseInt(numWorkersStr) < 1 || Integer.parseInt(numWorkersStr) > 100) {
            addErrorsToMap(errors, JOB_NUM_WORKERS_ERROR_ATTRIBUTE, NUM_WORKERS_OUT_OF_BOUNDS);
        }
    }

    private boolean containsEmoji(String input) {
        return input.codePoints().anyMatch(codePoint -> codePoint > 0xFFFF);
    }

    /**
     * validates a given string for empty white space, and non--alphanumeric characters
     *
     * @param renovationName the given string to run validation on
     * @param errors         Map<String, String> of errors
     */
    public void validateRenovationName(String renovationName, Map<String, String> errors) {
        if (renovationName.trim().isEmpty()) {
            addErrorsToMap(errors, RENOVATION_NAME_ERROR_ATTRIBUTE, RENOVATION_NAME_EMPTY);
        }
        if (!Pattern.compile(REGEX_PATTERN_FOR_NAME).matcher(renovationName).matches() || containsEmoji(renovationName)) {
            logger.info("ContainsEmoji = {}", containsEmoji(renovationName));
            addErrorsToMap(errors, RENOVATION_NAME_ERROR_ATTRIBUTE, INVALID_RENOVATION_NAME_FORMAT);
        }

        InputNormalisation.checkTextLengthLimit(renovationName, errors, RENOVATION_NAME_ERROR_ATTRIBUTE, INVALID_RENOVATION_NAME_LENGTH, 55);
    }

    /**
     * Validates room names that are provided as Strings, checking for empty whitespace and non-alphanumeric characters.
     * <p>
     * This method is used during both the creation and editing of renovation records. In these cases,
     * the list may contain a mix of Room objects and Strings (e.g., new room names entered by the user).
     * Only the String entries are validated by this method.
     *
     * @param rooms  A list containing a mix of Room entities and String values representing room names.
     * @param errors A map to which any validation errors will be added, where the key is the error attribute and the value is the message.
     */
    public void validateRoomName(List<Object> rooms, Map<String, String> errors) {
        for (Object room : rooms) {
            if (room instanceof String name) {
                if (!Pattern.compile(REGEX_PATTERN_FOR_NAME).matcher(name).matches()) {
                    addErrorsToMap(errors, RENOVATION_ROOM_ERROR_ATTRIBUTE, INVALID_ROOM_NAME_FORMAT);
                }
                InputNormalisation.checkTextLengthLimit(name, errors, RENOVATION_ROOM_ERROR_ATTRIBUTE, INVALID_ROOM_NAME_LENGTH, 55);
                if (!errors.isEmpty()) {
                    break;
                }
            }
        }
    }

    /**
     * checks the user inputted record name to renovation records to see if there is already a record with that name
     *
     * @param renovationRecordName the name the user is wanting to call their renovation record
     * @param uid                  the user uid
     * @param errors               Map<String, String> of errors
     */
    public void duplicateRenovationName(String renovationRecordName, int uid, Map<String, String> errors) {
        RenovationRecord renovationRecord = recordService.getRenovationRecord(renovationRecordName, uid);
        if (renovationRecord != null) {
            addErrorsToMap(errors, RENOVATION_NAME_ERROR_ATTRIBUTE, PREEXISTING_RENOVATION_NAME);
        }
    }
}