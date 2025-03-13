package nz.ac.canterbury.seng302.homehelper.utility;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.RecordRepository;
import nz.ac.canterbury.seng302.homehelper.service.RecordService;

import java.util.List;

public class Validation {

    private RecordService recordService;

    public Validation(RecordService recordService) {
        this.recordService = recordService;
    }

    /**
     * validates a given string for empty white space, and non--alphanumeric characters
     * @param string the given string to run validation on
     * @return true if validation passes, else false
     */
    public boolean checkString(String string){
        // Check for blanks
        if (string.trim().isEmpty()) return false;

        // Match valid characters
        return string.matches("[a-zA-Z0-9 .,'-]+");  // Used Chat-gpt to help create regular expression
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
        int DescriptionLimit = 512; // Avoiding 'magic numbers' in the code as best I can
        return renovationRecordDescription.length() <= DescriptionLimit;
    }
}