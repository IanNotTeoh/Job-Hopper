package nz.ac.canterbury.seng302.homehelper.unit.validator;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.RecordRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.validator.RenovationValidation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Import(RenovationValidation.class)
public class RenovationValidationTest {

    private RenovationValidation renovationValidation;
    private RenovationService recordService;
    private RecordRepository recordRepository;
    private RenovationRecord renovationRecord;
    private UserProfile userProfile;

    @BeforeEach
    public void setUp() {
        recordService = mock(RenovationService.class);
        recordRepository = mock(RecordRepository.class);
        renovationRecord = mock(RenovationRecord.class);
        userProfile = mock(UserProfile.class);
        renovationValidation = new RenovationValidation(recordService, recordRepository);
    }

    @Test
    void testValidRenovationName() {
        List<String> errors = new ArrayList<>();
        // Should pass for [\\p{L} .,'-]+
        renovationValidation.validateRenovationName("hello", 1, errors);
        renovationValidation.validateRenovationName("HELLO", 1, errors);
        renovationValidation.validateRenovationName("commaTest,", 1, errors);
        renovationValidation.validateRenovationName("apostropheTest'", 1, errors);
        renovationValidation.validateRenovationName("dotTest.", 1, errors);
        renovationValidation.validateRenovationName("hyphen-Test", 1, errors);
        renovationValidation.validateRenovationName("Name With Spaces", 1, errors);
        // Accented characters
        renovationValidation.validateRenovationName("Café", 1, errors);
        renovationValidation.validateRenovationName("Māori", 1, errors);
        renovationValidation.validateRenovationName("São Paulo", 1, errors);
        renovationValidation.validateRenovationName("École", 1, errors);
        // Kanji characters
        renovationValidation.validateRenovationName("東京", 1, errors);
        renovationValidation.validateRenovationName("漢字テスト", 1, errors);
        // Numbers are valid
        renovationValidation.validateRenovationName("0123456789", 1, errors);
        // Mix of valid characters
        renovationValidation.validateRenovationName("École Internationale, Tokyo123", 1, errors);
        renovationValidation.validateRenovationName("Ngāti Raukawa - Māori Heritage", 1, errors);
        // Test for errors
        assertTrue(errors.isEmpty(), "Valid names should not produce validation errors: " + errors);
    }

    @Test
    void testInvalidRenovationNames() {
        List<String> errors = new ArrayList<>();
        int NUM_TESTS = 9;
        renovationValidation.validateRenovationName("", 1, errors);
        renovationValidation.validateRenovationName("   ", 1, errors);
        renovationValidation.validateRenovationName("Hello@World", 1, errors);
        renovationValidation.validateRenovationName("Test#String", 1, errors);
        renovationValidation.validateRenovationName("Dollar$ign", 1, errors);
        renovationValidation.validateRenovationName("Percent%Value", 1, errors);
        renovationValidation.validateRenovationName("Ampersand&Test", 1, errors);
        renovationValidation.validateRenovationName("\nNewline", 1, errors);
        renovationValidation.validateRenovationName("Tab\tCharacter", 1, errors);
        assertTrue(errors.size() >= NUM_TESTS, "Expected at least " + NUM_TESTS + " errors, but got: " + errors.size());
    }

    @Test
    void testCheckDuplicate_NoDuplicates() {
        List<String> errors = new ArrayList<>();
        String renovationRecordName = "New Renovation";
        int userId = 1;
        // Mocking the behavior of renovationRecord and userProfile
        when(renovationRecord.getName()).thenReturn(renovationRecordName);
        when(userProfile.getUid()).thenReturn((long) userId);
        when(recordService.getRenovationRecord(renovationRecordName, userId)).thenReturn(null);

        renovationValidation.duplicateRenovationName(renovationRecordName, userId, errors);
        assertTrue(errors.isEmpty(), "Duplicate renovation record should not produce validation errors: " + errors);
    }

    @Test
    void testCheckDuplicate_WithDuplicates() {
        List<String> errors = new ArrayList<>();
        String renovationRecordName = "New Renovation";
        int userId = 1;
        RenovationRecord mockRecord = new RenovationRecord();
        // Mock the behavior of recordService to return a non-null record (indicating a duplicate)
        when(renovationRecord.getName()).thenReturn(renovationRecordName);
        when(userProfile.getUid()).thenReturn((long) userId);
        when(recordService.getRenovationRecord(renovationRecordName, userId)).thenReturn(mockRecord);

        renovationValidation.duplicateRenovationName(renovationRecordName, userId, errors);
        assertFalse(errors.isEmpty(), "Received errors: " + errors);
    }

    @Test
    void testCheckDescriptionValid() {
        List<String> errors = new ArrayList<>();
        String validDescription = "This is a short renovation record description.";
        renovationValidation.checkDescriptionNotLong(validDescription, errors);
        assertTrue(errors.isEmpty(), "Expected valid description but got: " + errors);
    }

    @Test
    void testCheckDescriptionInvalid() {
        List<String> errors = new ArrayList<>();
        String invalidDescription = "A".repeat(513);  // String with 513 characters
        renovationValidation.checkDescriptionNotLong(invalidDescription, errors);
        assertFalse(errors.isEmpty(), errors.toString());
    }

    @Test
    public void testValidRoomNames() {
        List<String> errors = new ArrayList<>();
        List<String> validRooms = Arrays.asList("Living Room", "Bedroom", "Office", "Salle à manger", "Espaço Zen", "Büro", "Kinderzimmer");
        renovationValidation.validateRoomName(validRooms, errors);
        assertTrue(errors.isEmpty(), "Expected valid room name, but got: " + errors);
    }

    @Test
    public void testKanjiRoomNames() {
        List<String> errors = new ArrayList<>();
        List<String> kanjiRooms = Arrays.asList("寝室", "書斎", "台所");
        renovationValidation.validateRoomName(kanjiRooms, errors);
        assertTrue(errors.isEmpty(), "Expected valid room name, but got: " + errors);
    }

    @Test
    public void testInvalidCharacters() {
        List<String> errors = new ArrayList<>();
        List<String> rooms = Arrays.asList("Room%", "B@throom", "Bedroom!");
        renovationValidation.validateRoomName(rooms, errors);
        assertFalse(errors.isEmpty(), "Expected invalid room name, but got: " + errors);
    }

    @Test
    public void testNumbersInRoomName() {
        List<String> errors = new ArrayList<>();
        List<String> rooms = Arrays.asList("0123456789", "Room 2");
        renovationValidation.validateRoomName(rooms, errors);
        assertTrue(errors.isEmpty(), "Expected valid room name, but got: " + errors);
    }

    @Test
    void testValidRecord() {
        String name = "Valid Renovation";
        String description = "A valid description that is not too long.";
        int userId = 1;
        List<String> rooms = new ArrayList<>();
        // Assert that the method does not throw an exception for valid input
        assertDoesNotThrow(() -> renovationValidation.validateRecord(name, description, userId, rooms, true));
    }
}