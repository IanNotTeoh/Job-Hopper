package nz.ac.canterbury.seng302.homehelper.utility;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;

import java.util.List;

public class RenovationValidation {

    private final RenovationService recordService;

    public RenovationValidation(RenovationService recordService) {
        this.recordService = recordService;
    }

    /**
     * validates a given string for empty white space, and non--alphanumeric characters
     * @param renovationName the given string to run validation on
     * @return true if validation passes, else false
     */
    public boolean validateRenovationName(String renovationName) {
        // Check for blanks
        if (renovationName.trim().isEmpty()) return false;
        return renovationName.matches("[\\p{L}0-9 .,'-]+");
    }

    /**
     * Validates room names for empty white space and non-alphanumeric characters
     * @param rooms list of room names to be validated
     * @return true if validation passes, else false
     */
    public boolean validateRoomName(List<String> rooms) {
        if (rooms == null) {  // User can create renovation record without any rooms
            return true;
        }
        for (String room : rooms) {
            // Check for blanks
            if (room == null || room.trim().isEmpty()) {
                return false;
            }
            if (!room.matches("[\\p{L}0-9 .,'-]+")) {
                return false;
            }
        }
        return true;
    }

    /**
     * checks the user inputted record name to renovation records to see if there is already a record with that name
     * @param renovationRecordName the name the user is wanting to call their renovation record
     * @return true if user allowed to create a renovation record with given name, else false
     */
    public boolean checkDuplicate(String renovationRecordName) {
        List<RenovationRecord> records = recordService.getRenovationRecords(renovationRecordName);
        return records.stream()
                .noneMatch(record -> record.getName().equalsIgnoreCase(renovationRecordName));
    }

    /**
     * Validates the provided description to ensure that it does not go over the specified maximum length.
     * @param renovationRecordDescription The specified description
     * @return true if the length is at or below the specified amount, false otherwise
     */
    public boolean checkDescriptionNotLong(String renovationRecordDescription)
    {
        int DescriptionLimit = 512;
        return renovationRecordDescription.length() <= DescriptionLimit;
    }
}