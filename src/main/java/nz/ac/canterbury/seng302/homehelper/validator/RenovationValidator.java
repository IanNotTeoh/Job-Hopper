package nz.ac.canterbury.seng302.homehelper.validator;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.exceptions.RateLimitExceededException;
import nz.ac.canterbury.seng302.homehelper.service.ProfanityService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.utility.InputNormalisation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
     * Regex for task name, reno name and room name
     */
    private static final String REGEX_PATTERN_FOR_NAME = "^[\\p{L}\\p{M}\\p{Lo}\\p{N}\\s'’་།\\-–་,.]+$";
    /**
     * Defines the max number of tags a renovation can have
     */
    private static final int MAX_TAG_PER_RENOVATION_RECORD = 5;
    /**
     * Defines the max length of tag name character limit
     */
    private static final int MAX_TAG_NAME_LENGTH = 35;

    private final RenovationService recordService;
    private final ProfanityService profanityService;
    Logger logger = LoggerFactory.getLogger(RenovationValidator.class);


    @Autowired
    public RenovationValidator(RenovationService recordService, ProfanityService profanityService) {
        this.recordService = recordService;
        this.profanityService = profanityService;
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

    /**
     * Validates the task input fields: name, description, rooms, and date.
     * Adds appropriate error messages to the returned HashMap if any validation fails.
     *
     * @param taskName        the renovation task name to validate
     * @param taskDescription the renovation description to validate
     * @param date            the task date to validate; must be in the future and correctly formatted
     * @return HashMap<String, String> of errors; if there are no errors, returns an empty HashMap
     */
    public HashMap<String, String> validateTask(String taskName, String taskDescription, String date) {
        HashMap<String, String> errors = new HashMap<>();
        validateTaskName(taskName, errors);

        checkTaskDescription(taskDescription, errors);
        if (!Objects.equals(date, "")) {
            validateDate(date, errors);
        }
        return errors;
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
     * Checks that the input date is valid, in the correct format, and in the future
     *
     * @param dateInput the date input from the user on the task add or edit form
     * @param errors    Map<String, String> of errors
     */
    public void validateDate(String dateInput, Map<String, String> errors) {
        LocalDate validatedLocalDate = recordService.returnFormattedLocalDate(dateInput);
        if (validatedLocalDate == null) {
            addErrorsToMap(errors, RENOVATION_TASK_DATE_ERROR_ATTRIBUTE, INVALID_DATE_FORMAT);
        } else if (validatedLocalDate.isBefore(LocalDate.now())) {
            addErrorsToMap(errors, RENOVATION_TASK_DATE_ERROR_ATTRIBUTE, DATE_IN_PAST_ERROR);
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


    /**
     * Validates that the provided renovation task description does not exceed the length limit of 512 characters.
     * This method delegates the actual validation to a helper method that checks the character count using grapheme clusters
     * and adds an error to the map if the description is too long.
     *
     * @param renovationTaskDescription the text description of the renovation task to validate
     * @param errors                    the map to which a validation message will be added if the description exceeds the length limit
     */
    public void checkTaskDescription(String renovationTaskDescription, Map<String, String> errors) {
        validateTaskDescription(renovationTaskDescription, errors);
        InputNormalisation.checkTextLengthLimit(renovationTaskDescription, errors, TASK_DESCRIPTION_ERROR_ATTRIBUTE, INVALID_TASK_DESCRIPTION_LENGTH, 512);
    }

    /**
     * validates task name string to make sure no empty white space, and no non--alphanumeric characters
     *
     * @param taskName the given string to run validation on
     * @param errors   Map<String, String> of errors
     */
    public void validateTaskName(String taskName, Map<String, String> errors) {
        if (!Pattern.compile(REGEX_PATTERN_FOR_NAME).matcher(taskName).matches() || taskName.trim().isEmpty()) {
            addErrorsToMap(errors, TASK_NAME_ERROR_ATTRIBUTE, INVALID_TASK_NAME_FORMAT);
        }
        InputNormalisation.checkTextLengthLimit(taskName, errors, TASK_NAME_ERROR_ATTRIBUTE, INVALID_TASK_NAME_LENGTH, 55);
    }

    /**
     * Validates task description to make sure it isn't empty
     *
     * @param taskDescription the given string to run validation on
     * @param errors          Map<String, String> of errors
     */
    public void validateTaskDescription(String taskDescription, Map<String, String> errors) {
        if (taskDescription.trim().isEmpty()) {
            addErrorsToMap(errors, TASK_DESCRIPTION_ERROR_ATTRIBUTE, TASK_DESCRIPTION_EMPTY);
        }
    }

    /**
     * Validates tag name by making sure it contains a letter
     * and validates if exceeding 5 tags per record
     * and validates length of tag name <= 35 characters
     *
     * @param tag              the tag being validated
     * @param renovationRecord the renovation record of the tag to validate
     */
    public Map<String, String> validateTag(Tag tag, RenovationRecord renovationRecord) {
        Map<String, String> errors = new HashMap<>();
        if (!tag.getName().matches(".*\\p{L}.*")) {
            addErrorsToMap(errors, TAG_ERROR_ATTRIBUTE, NO_CHARACTERS_ERROR);
        }
        if (renovationRecord.getTags().size() >= MAX_TAG_PER_RENOVATION_RECORD) {
            addErrorsToMap(errors, TAG_ERROR_ATTRIBUTE, MAX_ASSIGNED_RECORDS_EXCEEDED);
        }
        InputNormalisation.checkTextLengthLimit(tag.getName(), errors, TAG_ERROR_ATTRIBUTE, INVALID_TAG_NAME_LENGTH, MAX_TAG_NAME_LENGTH);

        if (errors.isEmpty()) {
            try {
                if (profanityService.containsProfanity(tag.getName())) {
                    addErrorsToMap(errors, TAG_ERROR_ATTRIBUTE, "Tag name contains profanity.");
                }
            } catch (RateLimitExceededException e) {
                //TODO: temporary WIP to indicate rate limit exceeded
                addErrorsToMap(errors,
                        TAG_ERROR_ATTRIBUTE,
                        "WIP: Profanity-check rate limit reached; please try again in a moment.");
            }
        }

        return errors;
    }
}