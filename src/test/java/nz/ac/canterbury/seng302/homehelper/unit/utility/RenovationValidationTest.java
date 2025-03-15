package nz.ac.canterbury.seng302.homehelper.unit.utility;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.utility.RenovationValidation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class RenovationValidationTest {

    private RenovationValidation renovationValidation;
    private RenovationService recordService;

    @BeforeEach
    public void setUp() {
        recordService = mock(RenovationService.class);
        renovationValidation = new RenovationValidation(recordService);
    }

    @Test
    void testValidStrings() {
        // Should pass for [a-zA-Z0-9 .,'-]
        assertTrue(renovationValidation.checkString("hello"));
        assertTrue(renovationValidation.checkString("HELLO"));
        assertTrue(renovationValidation.checkString("123"));
        assertTrue(renovationValidation.checkString("commaTest,"));
        assertTrue(renovationValidation.checkString("apostropheTest'"));
        assertTrue(renovationValidation.checkString("dotTest."));
        assertTrue(renovationValidation.checkString("hyphensTest-"));
        assertTrue(renovationValidation.checkString("aZ 0 . , ' -"));
    }

    @Test
    void testInvalidStrings() {
        assertFalse(renovationValidation.checkString(""));
        assertFalse(renovationValidation.checkString("   "));
        assertFalse(renovationValidation.checkString("Hello@World"));
        assertFalse(renovationValidation.checkString("Test#String"));
        assertFalse(renovationValidation.checkString("\nNewline"));
    }

    @Test
    void testCheckDuplicate_NoDuplicates() {
        String renovationName = "Garage";
        // GPT used below to assist building this test
        when(recordService.getRenovationRecords(renovationName)).thenReturn(Collections.emptyList());
        assertTrue(renovationValidation.checkDuplicate(renovationName)); // Should allow creation
        verify(recordService, times(1)).getRenovationRecords(renovationName);
    }

    @Test
    void testCheckDuplicate_WithDuplicates() {
        String renovationName = "Garage";
        RenovationRecord existingRecord = new RenovationRecord();
        existingRecord.setName("Garage");
        // GPT used below to assist building this test
        when(recordService.getRenovationRecords(renovationName)).thenReturn(List.of(existingRecord));
        assertFalse(renovationValidation.checkDuplicate(renovationName));
        verify(recordService, times(1)).getRenovationRecords(renovationName);
    }

    @Test
    void testCheckDescriptionValid() {
        String shortDescription = "This is a short renovation record description.";
        assertTrue(renovationValidation.checkDescriptionNotLong(shortDescription));
    }

    @Test
    void testCheckDescriptionInvalid() {
        String longDescription = "a".repeat(513);
        assertFalse(renovationValidation.checkDescriptionNotLong(longDescription));
    }
}