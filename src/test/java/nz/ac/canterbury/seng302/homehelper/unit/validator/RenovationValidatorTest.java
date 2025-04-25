package nz.ac.canterbury.seng302.homehelper.unit.validator;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.validator.RenovationValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Import(RenovationValidator.class)
public class RenovationValidatorTest {

    private RenovationValidator renovationValidator;
    private RenovationService recordService;
    private RenovationRepository renovationRepository;
    private RenovationRecord renovationRecord;
    private UserProfile userProfile;

    @BeforeEach
    public void setUp() {
        recordService = mock(RenovationService.class);
        renovationRepository = mock(RenovationRepository.class);
        renovationRecord = mock(RenovationRecord.class);
        userProfile = mock(UserProfile.class);
        renovationValidator = new RenovationValidator(recordService, renovationRepository);
    }

    @Test
    void testValidRenovationName() {
        List<String> errors = new ArrayList<>();
        // Should pass for [\\p{L} .,'-]+
        renovationValidator.validateRenovationName("hello", 1, errors);
        renovationValidator.validateRenovationName("HELLO", 1, errors);
        renovationValidator.validateRenovationName("commaTest,", 1, errors);
        renovationValidator.validateRenovationName("apostropheTest'", 1, errors);
        renovationValidator.validateRenovationName("dotTest.", 1, errors);
        renovationValidator.validateRenovationName("hyphen-Test", 1, errors);
        renovationValidator.validateRenovationName("Name With Spaces", 1, errors);
        // Accented characters
        renovationValidator.validateRenovationName("Café", 1, errors);
        renovationValidator.validateRenovationName("Māori", 1, errors);
        renovationValidator.validateRenovationName("São Paulo", 1, errors);
        renovationValidator.validateRenovationName("École", 1, errors);
        // Kanji characters
        renovationValidator.validateRenovationName("東京", 1, errors);
        renovationValidator.validateRenovationName("漢字テスト", 1, errors);
        // Numbers are valid
        renovationValidator.validateRenovationName("0123456789", 1, errors);
        // Mix of valid characters
        renovationValidator.validateRenovationName("École Internationale, Tokyo123", 1, errors);
        renovationValidator.validateRenovationName("Ngāti Raukawa - Māori Heritage", 1, errors);
        // Test for errors
        assertTrue(errors.isEmpty(), "Valid names should not produce validation errors: " + errors);
    }

    @Test
    void testInvalidRenovationNames() {
        List<String> errors = new ArrayList<>();
        int NUM_TESTS = 8;
        renovationValidator.validateRenovationName("", 1, errors);
        renovationValidator.validateRenovationName("   ", 1, errors);
        renovationValidator.validateRenovationName("Hello@World", 1, errors);
        renovationValidator.validateRenovationName("Test#String", 1, errors);
        renovationValidator.validateRenovationName("Dollar$ign", 1, errors);
        renovationValidator.validateRenovationName("Percent%Value", 1, errors);
        renovationValidator.validateRenovationName("Ampersand&Test", 1, errors);
        renovationValidator.validateRenovationName("Tab\tCharacter", 1, errors);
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

        renovationValidator.duplicateRenovationName(renovationRecordName, userId, errors);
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

        renovationValidator.duplicateRenovationName(renovationRecordName, userId, errors);
        assertFalse(errors.isEmpty(), "Received errors: " + errors);
    }

    @Test
    void testCheckDescriptionValid() {
        List<String> errors = new ArrayList<>();
        String validDescription = "This is a short renovation record description.";
        renovationValidator.checkDescriptionNotLong(validDescription, errors);
        assertTrue(errors.isEmpty(), "Expected valid description but got: " + errors);
    }
    @Test
    void testCheckDescriptionValid_newLine() {
        List<String> errors = new ArrayList<>();
        String validDescription = "\n".repeat(512);
        renovationValidator.checkDescriptionNotLong(validDescription, errors);
        assertTrue(errors.isEmpty(), "Expected valid description but got: " + errors);
    }
    @Test
    void testCheckDescriptionValid_emoji() {
        List<String> errors = new ArrayList<>();
        String validDescription = "\uD83D\uDE0D".repeat(512);
        renovationValidator.checkDescriptionNotLong(validDescription, errors);
        assertTrue(errors.isEmpty(), "Expected valid description but got: " + errors);
    }
    @Test
    void testCheckDescriptionValid_chinese() {
        List<String> errors = new ArrayList<>();
        String validDescription = "你好我\n".repeat(128);
        renovationValidator.checkDescriptionNotLong(validDescription, errors);
        assertTrue(errors.isEmpty(), "Expected valid description but got: " + errors);
    }
    @Test
    void testCheckDescriptionValid_specialCharacter() {
        List<String> errors = new ArrayList<>();
        String validDescription = "êôà\n".repeat(128);
        renovationValidator.checkDescriptionNotLong(validDescription, errors);
        assertTrue(errors.isEmpty(), "Expected valid description but got: " + errors);
    }
    @Test
    void testCheckDescriptionValid_tab() {
        List<String> errors = new ArrayList<>();
        String validDescription = "\t".repeat(512);
        renovationValidator.checkDescriptionNotLong(validDescription, errors);
        assertTrue(errors.isEmpty(), "Expected valid description but got: " + errors);
    }

    @Test
    void testCheckDescriptionInvalid() {
        List<String> errors = new ArrayList<>();
        String invalidDescription = "A".repeat(513);  // String with 513 characters
        renovationValidator.checkDescriptionNotLong(invalidDescription, errors);
        assertFalse(errors.isEmpty(), errors.toString());
    }

    @Test
    public void testValidRoomNames() {
        List<String> errors = new ArrayList<>();
        List<String> validRooms = Arrays.asList("Living Room", "Bedroom", "Office", "Salle à manger", "Espaço Zen", "Büro", "Kinderzimmer");
        renovationValidator.validateRoomName(validRooms, errors);
        assertTrue(errors.isEmpty(), "Expected valid room name, but got: " + errors);
    }

    @Test
    public void testKanjiRoomNames() {
        List<String> errors = new ArrayList<>();
        List<String> kanjiRooms = Arrays.asList("寝室", "書斎", "台所");
        renovationValidator.validateRoomName(kanjiRooms, errors);
        assertTrue(errors.isEmpty(), "Expected valid room name, but got: " + errors);
    }

    @Test
    public void testInvalidCharacters() {
        List<String> errors = new ArrayList<>();
        List<String> rooms = Arrays.asList("Room%", "B@throom", "Bedroom!");
        renovationValidator.validateRoomName(rooms, errors);
        assertFalse(errors.isEmpty(), "Expected invalid room name, but got: " + errors);
    }

    @Test
    public void testNumbersInRoomName() {
        List<String> errors = new ArrayList<>();
        List<String> rooms = Arrays.asList("0123456789", "Room 2");
        renovationValidator.validateRoomName(rooms, errors);
        assertTrue(errors.isEmpty(), "Expected valid room name, but got: " + errors);
    }

    @Test
    void testValidRecord() {
        String name = "Valid Renovation";
        String description = "A valid description that is not too long.";
        int userId = 1;
        List<String> rooms = new ArrayList<>();
        // Assert that the method does not throw an exception for valid input
        assertDoesNotThrow(() -> renovationValidator.validateRecord(name, description, userId, rooms, true));
    }
}