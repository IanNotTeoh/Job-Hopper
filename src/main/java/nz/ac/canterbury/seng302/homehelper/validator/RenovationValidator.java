package nz.ac.canterbury.seng302.homehelper.validator;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class RenovationValidator {

    private final RenovationService recordService;
    private final RenovationRepository renovationRepository;

    @Autowired
    public RenovationValidator(RenovationService recordService, RenovationRepository renovationRepository) {
        this.recordService = recordService;
        this.renovationRepository = renovationRepository;
    }

    /**
     * Throws error message depending on what validation fails
     *
     * @param name        the renovation record name to validate
     * @param description the renovation description to validate
     */
    public void validateRecord(String name, String description, int uid, List<String> rooms, boolean newRenovation) {
        List<String> errors = new ArrayList<>();
        validateRenovationName(name, uid, errors);
        if (newRenovation) {  // Only check duplicate name on renovation creation, not when editing
            duplicateRenovationName(name, uid, errors);
        }
        if (rooms != null && !rooms.isEmpty()) {
            validateRoomName(rooms, errors);
        }
        checkDescriptionNotLong(description, errors);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join("<br>", errors));
        }
    }

    /**
     * validates a given string for empty white space, and non--alphanumeric characters
     *
     * @param renovationName the given string to run validation on
     * @param uid            the user uid
     * @return true if validation passes, else false
     */
    public void validateRenovationName(String renovationName, int uid, List<String> errors) {
        String regexPattern = "^[\\p{L}\\p{M}\\p{Lo}\\p{N}\\s'\\-་,.]+$";
        if (renovationName.trim().isEmpty()) {
            errors.add("Renovation name cannot be empty");
        }
        if (!Pattern.compile(regexPattern).matcher(renovationName).matches()) {
            errors.add("Renovation record name must only include letters," +
                    "numbers, spaces, dots, hyphens or apostrophes");
        }
    }

    /**
     * Validates room names for empty white space and non-alphanumeric characters
     *
     * @param rooms list of room names to be validated
     * @return true if validation passes, else false
     */
    public void validateRoomName(List<String> rooms, List<String> errors) {
        String regexPattern = "^[\\p{L}\\p{M}\\p{Lo}\\p{N}\\s'\\-་,.]+$";
        for (String room : rooms) {
            // Check for blanks
            if (!Pattern.compile(regexPattern).matcher(room).matches()) {
                errors.add("Renovation record room names must only include letters,\n" +
                        "numbers, spaces, dots, hyphens or apostrophes");
                break;
            }
        }
    }

    /**
     * checks the user inputted record name to renovation records to see if there is already a record with that name
     *
     * @param renovationRecordName the name the user is wanting to call their renovation record
     * @param uid                  the user uid
     */
    public void duplicateRenovationName(String renovationRecordName, int uid, List<String> errors) {
        RenovationRecord record = recordService.getRenovationRecord(renovationRecordName, uid);
        if (record != null) {
            errors.add("Renovation record name already in use");
        }
    }

    /**
     * Validates the provided description to ensure that it does not go over the specified maximum length.
     * The regex is provided by regex101.com
     *
     * @param renovationRecordDescription The specified description
     * @param errors
     */
    public void checkDescriptionNotLong(String renovationRecordDescription, List<String> errors) {
        String regex = "^(?:[\\s\\S]{513,})$";
        if (Pattern.compile(regex).matcher(renovationRecordDescription).matches()) {
            errors.add("Renovation record description must be 512 characters or less");
        }
    }
}