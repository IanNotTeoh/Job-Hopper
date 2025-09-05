package nz.ac.canterbury.seng302.homehelper.unit.validator;

import jakarta.persistence.EntityManager;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.service.ProfanityService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.validator.RenovationValidator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Import(RenovationValidator.class)
class RenovationValidatorTest {
    private RenovationValidator renovationValidator;
    @MockBean
    private RenovationRepository renovationRepository;
    @MockBean
    private RoomRepository roomRepository;
    @MockBean
    private RenovationService recordService;
    private RenovationRecord renovationRecord;
    private ProfanityService profanityService;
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
                Arguments.of("Ampersand&Test"),
                Arguments.of("h".repeat(56))
        );
    }

    @BeforeEach
    void setUp() {
        RenovationRepository renovationRepository = mock(RenovationRepository.class);
        renovationRecord = mock(RenovationRecord.class);
        userProfile = mock(UserProfile.class);

        profanityService = mock(ProfanityService.class);
        recordService = new RenovationService(renovationRepository, roomRepository, mock(JobRepository.class), mock(EntityManager.class), mock(JobPostingRepository.class));
        renovationValidator = new RenovationValidator(recordService);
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
        recordService = mock(RenovationService.class);
        renovationValidator = new RenovationValidator(recordService);

        HashMap<String, String> errors = new HashMap<>();
        String renovationRecordName = "New Renovation";
        int userId = 1;
        // Mocking the behavior of renovationRecord and userProfile
        when(renovationRecord.getName()).thenReturn(renovationRecordName);
        when(userProfile.getUid()).thenReturn((long) userId);
        when(recordService.getRenovationRecordByNameAndId(renovationRecordName, userId)).thenReturn(null);

        renovationValidator.duplicateRenovationName(renovationRecordName, userId, errors);
        assertTrue(errors.isEmpty(), "Duplicate renovation record should not produce validation errors: " + errors);
    }

    @Test
    void CheckRenovationRecord_HaveDuplicates_ErrorsAdded() {
        recordService = mock(RenovationService.class);
        renovationValidator = new RenovationValidator(recordService);

        HashMap<String, String> errors = new HashMap<>();
        String renovationRecordName = "New Renovation";
        int userId = 1;
        RenovationRecord mockRecord = new RenovationRecord();
        // Mock the behavior of recordService to return a non-null record (indicating a duplicate)
        when(renovationRecord.getName()).thenReturn(renovationRecordName);
        when(userProfile.getUid()).thenReturn((long) userId);
        when(recordService.getRenovationRecordByNameAndId(renovationRecordName, userId)).thenReturn(mockRecord);

        renovationValidator.duplicateRenovationName(renovationRecordName, userId, errors);
        assertFalse(errors.isEmpty(), "Received errors: " + errors);
    }

    @Test
    void CheckRoomNames_ValidRoomNames_NoErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        List<Object> validRoomNames = Arrays.asList("Living Room", "Bedroom", "Office", "Salle à manger", "Espaço Zen", "Büro", "Kinderzimmer");
        renovationValidator.validateRoomName(validRoomNames, errors);
        assertTrue(errors.isEmpty(), "Expected valid room name, but got: " + errors);
    }

    @Test
    void CheckRoomNames_ValidKanjiRoomNames_NoErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        List<Object> kanjiRoomNames = Arrays.asList("寝室", "書斎", "台所");

        renovationValidator.validateRoomName(kanjiRoomNames, errors);
        assertTrue(errors.isEmpty(), "Expected valid room name, but got: " + errors);
    }

    @Test
    void CheckRoomNames_InvalidRoomNames_ErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        List<Object> roomNames = Arrays.asList("Room%", "B@throom", "Bedroom!");
        renovationValidator.validateRoomName(roomNames, errors);
        assertFalse(errors.isEmpty(), "Expected invalid room name, but got: " + errors);
    }

    @Test
    void CheckRoomNames_InvalidLongRoomNames_ErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        List<Object> roomNames = Arrays.asList("h".repeat(56), "h".repeat(56));
        renovationValidator.validateRoomName(roomNames, errors);
        assertFalse(errors.isEmpty(), "Expected invalid room name, but got: " + errors);
    }

    @Test
    void CheckRoomNames_ValidNumberRoomNames_NoErrorsAdded() {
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
        Map<String, String> errors = renovationValidator.validateRecord(name, description, userId, rooms, true);
        Assertions.assertTrue(errors.isEmpty());
    }
}