package nz.ac.canterbury.seng302.homehelper.unit.validator;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.validator.RenovationValidator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.context.annotation.Import;

import java.time.LocalDate;
import java.time.Year;
import java.util.*;
import java.util.stream.Stream;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;
import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.INVALID_RENOVATION_DESCRIPTION_LENGTH;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Import(RenovationValidator.class)
public class RenovationValidatorTest {

    private RenovationValidator renovationValidator;
    private RenovationService recordService;
    private RenovationRecord renovationRecord;
    private UserProfile userProfile;

    static Stream<Arguments> validRenovationNameInputs() {
        return Stream.of(
                Arguments.of("hello"),
                Arguments.of("commaTest,"),
                Arguments.of("apostropheTest'"),
                Arguments.of("dotTest."),
                Arguments.of("hyphen-Test"),
                Arguments.of("Name With Spaces"),
                Arguments.of("Café"),
                Arguments.of("Māori"),
                Arguments.of("São Paulo"),
                Arguments.of("École"),
                Arguments.of("東京"),
                Arguments.of("漢字テスト"),
                Arguments.of("0123456789"),
                Arguments.of("École Internationale, Tokyo123"),
                Arguments.of("Ngāti Raukawa - Māori Heritage")
        );
    }

    static Stream<Arguments> invalidRenovationNameInputs() {
        return Stream.of(
                Arguments.of(""),
                Arguments.of("   "),
                Arguments.of("Hello@World"),
                Arguments.of("Test#String"),
                Arguments.of("Dollar$ign"),
                Arguments.of("Percent%Value"),
                Arguments.of("Ampersand&Test")
        );
    }

    /**
     * Gets the next leap year
     *
     * @return a year integer
     */
    private static int getNextLeapYear() {
        int year = LocalDate.now().getYear() + 1;
        while (!Year.isLeap(year)) {
            year++;
        }
        return year;
    }

    /**
     * Gets the next year that's not a leap year
     *
     * @return a year integer
     */
    private static int getNextNonLeapYear() {
        int year = LocalDate.now().getYear() + 1;
        while (Year.isLeap(year)) {
            year++;
        }
        return year;
    }

    static Stream<Arguments> invalidDateInputs() {
        int futureYear = LocalDate.now().plusYears(2).getYear();
        return Stream.of(
                Arguments.of("29/02/" + getNextNonLeapYear()),
                Arguments.of("17/-05\\" + futureYear),
                Arguments.of("lvy/alrg/alwg"),
                Arguments.of("11/03/2003"), // Past date
                Arguments.of("50/09/" + futureYear),
                Arguments.of("30/02/" + getNextLeapYear()),
                Arguments.of("14/04/55000"),
                Arguments.of("14/04/550"),
                Arguments.of("//"),
                Arguments.of("")
        );
    }

    static Stream<Arguments> validDateInputs() {
        int futureYear = LocalDate.now().plusYears(2).getYear();
        return Stream.of(
                Arguments.of("29/02/" + getNextLeapYear()),
                Arguments.of("12/02/" + futureYear),
                Arguments.of("12/4/" + futureYear)
        );
    }

    static Stream<Arguments> validTaskNameInputs() {
        return Stream.of(
                Arguments.of("hello"),
                Arguments.of("commaTest,"),
                Arguments.of("apostropheTest'"),
                Arguments.of("dotTest."),
                Arguments.of("hyphen-Test"),
                Arguments.of("Name With Spaces"),
                Arguments.of("Café"),
                Arguments.of("Māori"),
                Arguments.of("São Paulo"),
                Arguments.of("École"),
                Arguments.of("東京"),
                Arguments.of("漢字テスト"),
                Arguments.of("0123456789"),
                Arguments.of("École Internationale, Tokyo123"),
                Arguments.of("Ngāti Raukawa - Māori Heritage")
        );
    }

    static Stream<Arguments> invalidTaskNameInputs() {
        return Stream.of(
                Arguments.of(""),
                Arguments.of("   "),
                Arguments.of("Hello@World"),
                Arguments.of("Test#String"),
                Arguments.of("Dollar$ign"),
                Arguments.of("Percent%Value"),
                Arguments.of("Ampersand&Test")
        );
    }

    @BeforeEach
    public void setUp() {
        recordService = mock(RenovationService.class);
        RenovationRepository renovationRepository = mock(RenovationRepository.class);
        renovationRecord = mock(RenovationRecord.class);
        userProfile = mock(UserProfile.class);
        renovationValidator = new RenovationValidator(recordService, renovationRepository);
    }

    @ParameterizedTest
    @MethodSource("validRenovationNameInputs")
    void CheckRenovationName_ValidInputs_NoErrorsAdded(String name) {
        HashMap<String, String> errors = new HashMap<>();
        renovationValidator.validateRenovationName(name, errors);
        assertTrue(errors.isEmpty(), "Valid names should not produce validation errors: " + errors.size());
    }

    @ParameterizedTest
    @MethodSource("invalidRenovationNameInputs")
    void CheckRenovationName_InvalidInputs_ErrorsAdded(String name) {
        HashMap<String, String> errors = new HashMap<>();
        renovationValidator.validateRenovationName(name, errors);
        assertFalse(errors.isEmpty(), "invalid names should produce validation errors: " + errors.size());
    }

    @Test
    void CheckRenovationRecord_NoDuplicates_NoErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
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
    void CheckRenovationRecord_HaveDuplicates_ErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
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
    void CheckRenovationDesc_ValidDescription_NoErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        String validDescription = "This is a short renovation record description.";
        renovationValidator.checkTextLengthLimit(validDescription, errors, RENOVATION_DESC_ERROR_ATTRIBUTE, INVALID_RENOVATION_DESCRIPTION_LENGTH);
        assertTrue(errors.isEmpty(), "Expected valid description but got: " + errors);
    }

    @Test
    void CheckRenovationDesc_DescHasNewline_NoErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        String validDescription = "\n".repeat(512);
        renovationValidator.checkTextLengthLimit(validDescription, errors, RENOVATION_DESC_ERROR_ATTRIBUTE, INVALID_RENOVATION_DESCRIPTION_LENGTH);
        assertTrue(errors.isEmpty(), "Expected valid description but got: " + errors);
    }

    @Test
    void CheckRenovationDesc_DescHasEmoji_NoErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        String validDescription = "\uD83D\uDE0D".repeat(512);
        renovationValidator.checkTextLengthLimit(validDescription, errors, RENOVATION_DESC_ERROR_ATTRIBUTE, INVALID_RENOVATION_DESCRIPTION_LENGTH);
        assertTrue(errors.isEmpty(), "Expected valid description but got: " + errors);
    }

    @Test
    void CheckRenovationDesc_DescHasChinese_NoErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        String validDescription = "你好我\n".repeat(128);
        renovationValidator.checkTextLengthLimit(validDescription, errors, RENOVATION_DESC_ERROR_ATTRIBUTE, INVALID_RENOVATION_DESCRIPTION_LENGTH);
        assertTrue(errors.isEmpty(), "Expected valid description but got: " + errors);
    }

    @Test
    void CheckRenovationDesc_DescHasSpecialCharacters_NoErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        String validDescription = "êôà\n".repeat(128);
        renovationValidator.checkTextLengthLimit(validDescription, errors, RENOVATION_DESC_ERROR_ATTRIBUTE, INVALID_RENOVATION_DESCRIPTION_LENGTH);
        assertTrue(errors.isEmpty(), "Expected valid description but got: " + errors);
    }

    @Test
    void CheckRenovationDesc_DescHasTab_NoErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        String validDescription = "\t".repeat(512);
        renovationValidator.checkTextLengthLimit(validDescription, errors, RENOVATION_DESC_ERROR_ATTRIBUTE, INVALID_RENOVATION_DESCRIPTION_LENGTH);
        assertTrue(errors.isEmpty(), "Expected valid description but got: " + errors);
    }

    @Test
    void CheckRenovationDesc_DescInvalid_ErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        String invalidDescription = "A".repeat(513);  // String with 513 characters
        renovationValidator.checkTextLengthLimit(invalidDescription, errors, RENOVATION_DESC_ERROR_ATTRIBUTE, INVALID_RENOVATION_DESCRIPTION_LENGTH);
        assertFalse(errors.isEmpty(), errors.toString());
    }

    @Test
    public void CheckRoomNames_ValidRoomNames_NoErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        List<Object> validRoomNames = Arrays.asList("Living Room", "Bedroom", "Office", "Salle à manger", "Espaço Zen", "Büro", "Kinderzimmer");
        renovationValidator.validateRoomName(validRoomNames, errors);
        assertTrue(errors.isEmpty(), "Expected valid room name, but got: " + errors);
    }

    @Test
    public void CheckRoomNames_ValidKanjiRoomNames_NoErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        List<Object> kanjiRoomNames = Arrays.asList("寝室", "書斎", "台所");

        renovationValidator.validateRoomName(kanjiRoomNames, errors);
        assertTrue(errors.isEmpty(), "Expected valid room name, but got: " + errors);
    }

    @Test
    public void CheckRoomNames_InvalidRoomNames_ErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        List<Object> roomNames = Arrays.asList("Room%", "B@throom", "Bedroom!");
        renovationValidator.validateRoomName(roomNames, errors);
        assertFalse(errors.isEmpty(), "Expected invalid room name, but got: " + errors);
    }

    @Test
    public void CheckRoomNames_ValidNumberRoomNames_NoErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        List<Object> roomNames = Arrays.asList("0123456789", "Room 2");

        renovationValidator.validateRoomName(roomNames, errors);
        assertTrue(errors.isEmpty(), "Expected valid room name, but got: " + errors);
    }

    @Test
    void CheckRenovationRecord_ValidRecord_NoErrorsAdded() {
        String name = "Valid Renovation";
        String description = "A valid description that is not too long.";
        int userId = 1;
        List<Object> rooms = new ArrayList<>();
        // Assert that the method does not throw an exception for valid input
        Map<String, String> errors = renovationValidator.validateRecord(name, description, userId, rooms, true);
        Assertions.assertTrue(errors.isEmpty());
    }

    @ParameterizedTest
    @MethodSource("invalidDateInputs")
    void CheckDateFormat_InvalidInput_ErrorsAdded(String date) {
        HashMap<String, String> errors = new HashMap<>();
        renovationValidator.validateDate(date, errors);
        Assertions.assertFalse(errors.isEmpty());
    }

    @ParameterizedTest
    @MethodSource("validDateInputs")
    void CheckDateFormat_ValidInput_NoErrorsAdded(String date) {
        HashMap<String, String> errors = new HashMap<>();
        renovationValidator.validateDate(date, errors);
        Assertions.assertTrue(errors.isEmpty());
    }

    @ParameterizedTest
    @MethodSource("validTaskNameInputs")
    void CheckTaskName_ValidInputs_NoErrorsAdded(String name) {
        HashMap<String, String> errors = new HashMap<>();
        renovationValidator.validateTaskName(name, errors);
        assertTrue(errors.isEmpty(), "Valid names should not produce validation errors: " + errors.size());
    }

    @ParameterizedTest
    @MethodSource("invalidTaskNameInputs")
    void CheckTaskName_InvalidInputs_ErrorsAdded(String name) {
        HashMap<String, String> errors = new HashMap<>();
        renovationValidator.validateTaskName(name, errors);
        assertFalse(errors.isEmpty(), "invalid names should produce validation errors: " + errors.size());
    }

    @Test
    public void CheckTaskDescription_NotEmpty_NoErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        String description = "Hello this is a description";
        renovationValidator.validateTaskDescription(description, errors);
        assertTrue(errors.isEmpty(), "Valid description should not produce validation error: " + errors);
    }

    @Test
    public void CheckTaskDescription_Empty_ErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        String description = "     ";
        renovationValidator.validateTaskDescription(description, errors);
        assertFalse(errors.isEmpty(), "Invalid description should produce validation error: " + errors);
    }
}