package nz.ac.canterbury.seng302.homehelper.unit.utility;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.service.RecordService;
import nz.ac.canterbury.seng302.homehelper.utility.Validation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;


import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ValidationTest {

    private Validation validation;
    private RecordService recordService;

    @BeforeEach
    public void setUp() {
        recordService = mock(RecordService.class);
        validation = new Validation(recordService);
    }

    @Test
    void testValidStrings() {
        // Should pass for [a-zA-Z0-9 .,'-]
        assertTrue(validation.checkString("hello"));
        assertTrue(validation.checkString("HELLO"));
        assertTrue(validation.checkString("123"));
        assertTrue(validation.checkString("commaTest,"));
        assertTrue(validation.checkString("apostropheTest'"));
        assertTrue(validation.checkString("dotTest."));
        assertTrue(validation.checkString("hyphensTest-"));
        assertTrue(validation.checkString("aZ 0 . , ' -"));
    }

    @Test
    void testInvalidStrings() {
        assertFalse(validation.checkString(""));
        assertFalse(validation.checkString("   "));
        assertFalse(validation.checkString("Hello@World"));
        assertFalse(validation.checkString("Test#String"));
        assertFalse(validation.checkString("\nNewline"));
    }

    @Test
    void testCheckDuplicate_NoDuplicates() {
        String renovationName = "Garage";
        // GPT used below to assist building this test
        when(recordService.getRenovationRecords(renovationName)).thenReturn(Collections.emptyList());
        assertTrue(validation.checkDuplicate(renovationName)); // Should allow creation
        verify(recordService, times(1)).getRenovationRecords(renovationName);
    }

    @Test
    void testCheckDuplicate_WithDuplicates() {
        String renovationName = "Garage";
        RenovationRecord existingRecord = new RenovationRecord();
        existingRecord.setName("Garage");
        // GPT used below to assist building this test
        when(recordService.getRenovationRecords(renovationName)).thenReturn(List.of(existingRecord));
        assertFalse(validation.checkDuplicate(renovationName));
        verify(recordService, times(1)).getRenovationRecords(renovationName);
    }

    @Test
    void testCheckDescriptionNotValid() {
        String shortDescription = "This is a short renovation record description.";
        assertTrue(validation.checkDescriptionNotLong(shortDescription));
    }

    @Test
    void testCheckDescriptionInvalid() {
        String longDescription = "a".repeat(513);
        assertFalse(validation.checkDescriptionNotLong(longDescription));
    }
}