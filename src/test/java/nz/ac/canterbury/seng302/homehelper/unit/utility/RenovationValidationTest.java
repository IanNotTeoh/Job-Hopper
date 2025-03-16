package nz.ac.canterbury.seng302.homehelper.unit.utility;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.utility.RenovationValidation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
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
    void testValidRenovationName() {
        // Should pass for [\\p{L} .,'-]+
        assertTrue(renovationValidation.validateRenovationName("hello"));
        assertTrue(renovationValidation.validateRenovationName("HELLO"));
        assertTrue(renovationValidation.validateRenovationName("commaTest,"));
        assertTrue(renovationValidation.validateRenovationName("apostropheTest'"));
        assertTrue(renovationValidation.validateRenovationName("dotTest."));
        assertTrue(renovationValidation.validateRenovationName("hyphen-Test"));
        assertTrue(renovationValidation.validateRenovationName("Name With Spaces"));
        // Accented characters
        assertTrue(renovationValidation.validateRenovationName("Café"));
        assertTrue(renovationValidation.validateRenovationName("Māori"));
        assertTrue(renovationValidation.validateRenovationName("São Paulo"));
        assertTrue(renovationValidation.validateRenovationName("École"));
        // Kanji characters
        assertTrue(renovationValidation.validateRenovationName("東京"));
        assertTrue(renovationValidation.validateRenovationName("漢字テスト"));
        // Numbers are valid
        assertTrue(renovationValidation.validateRenovationName("0123456789"));
        // Mix of valid characters
        assertTrue(renovationValidation.validateRenovationName("École Internationale, Tokyo123"));
        assertTrue(renovationValidation.validateRenovationName("Ngāti Raukawa - Māori Heritage"));
    }

    @Test
    void testInvalidRenovationName() {
        // Empty or whitespace-only
        assertFalse(renovationValidation.validateRenovationName(""));
        assertFalse(renovationValidation.validateRenovationName("   "));
        // Special characters that are not allowed
        assertFalse(renovationValidation.validateRenovationName("Hello@World"));
        assertFalse(renovationValidation.validateRenovationName("Test#String"));
        assertFalse(renovationValidation.validateRenovationName("Dollar$ign"));
        assertFalse(renovationValidation.validateRenovationName("Percent%Value"));
        assertFalse(renovationValidation.validateRenovationName("Ampersand&Test"));
        assertFalse(renovationValidation.validateRenovationName("\nNewline"));
        assertFalse(renovationValidation.validateRenovationName("Tab\tCharacter"));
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

    @Test
    public void testValidRoomNames() {
        List<String> validRooms = Arrays.asList("Living Room", "Bedroom", "Office", "Salle à manger", "Espaço Zen", "Büro", "Kinderzimmer");
        assertTrue(renovationValidation.validateRoomName(validRooms));
    }

    @Test
    public void testKanjiRoomNames() {
        List<String> kanjiRooms = Arrays.asList("寝室", "書斎", "台所");
        assertTrue(renovationValidation.validateRoomName(kanjiRooms));
    }

    @Test
    public void testEmptyRoomName() {
        List<String> rooms = Arrays.asList("Living Room", null, " ");
        assertFalse(renovationValidation.validateRoomName(rooms));
    }

    @Test
    public void testInvalidCharacters() {
        List<String> rooms = Arrays.asList("Room%", "B@throom", "Bedroom!");
        assertFalse(renovationValidation.validateRoomName(rooms));
    }

    @Test
    public void testNumbersInRoomName() {
        List<String> rooms = Arrays.asList("0123456789", "Room 2");
        assertTrue(renovationValidation.validateRoomName(rooms));
    }

    @Test
    public void testEmptyList() {
        // User can create renovation record without any rooms
        List<String> rooms = Collections.emptyList();
        assertTrue(renovationValidation.validateRoomName(rooms));
        assertTrue(renovationValidation.validateRoomName(null));
    }
}