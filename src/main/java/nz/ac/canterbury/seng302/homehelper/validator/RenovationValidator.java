package nz.ac.canterbury.seng302.homehelper.validator;

import nz.ac.canterbury.seng302.homehelper.controller.RenovationRecordController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.BreakIterator;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class RenovationValidator {

    private final RenovationService recordService;
    private final RenovationRepository renovationRepository;
    Logger logger = LoggerFactory.getLogger(RenovationRecordController.class);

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
     * Validates that the provided renovation record description does not exceed
     * 512 user-visible characters (grapheme clusters).
     * <p>
     * This method normalizes the input to Unicode NFC form to ensure that composed
     * characters (e.g., 'é') and emojis are counted correctly as a single character.
     * It uses a {@link BreakIterator} with the default locale to accurately count
     * grapheme clusters according to language-specific text boundaries.
     * </p>
     *
     * @param renovationRecordDescription the text description to validate
     * @param errors the list to which a validation message will be added if the limit is exceeded
     */
    public void checkDescriptionNotLong(String renovationRecordDescription, List<String> errors) {
        String normalized = Normalizer.normalize(renovationRecordDescription,
                Normalizer.Form.NFC); // this normalizes unicode canonical
        // composition (NFC) so characters like é are not stored as e + ´ ;
        // this ensures those characters are count as one
        BreakIterator charIterator =
                BreakIterator.getCharacterInstance(Locale.getDefault());//
        // This is a character base iterator that knows how to break a
        // string into user visible characters, so we can iterate through the
        // normalized string and count the characters as one when need to.
        // Locale.getDefault() is used to determine the boundaries base on
        // the language-specific rules.
        charIterator.setText(normalized);
        // here we assign the normalized text to the breakIterator so it
        // knows what string to operate on, and starts calculating visible
        // character boundaries
        int count = 0;
        for (int pos = charIterator.first(); pos != BreakIterator.DONE; pos = charIterator.next()) {
            count++;
        }
        count--; // remove one as it counting the end position
        logger.info(String.valueOf(count));
        if (count > 512) {
            errors.add("Renovation record description must be 512 characters or less");
        }
    }

}