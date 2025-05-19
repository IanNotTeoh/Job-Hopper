package nz.ac.canterbury.seng302.homehelper.unit.validator;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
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

import java.time.LocalDate;
import java.time.Year;
import java.util.*;
import java.util.stream.Stream;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;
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
    private TaskRepository taskRepository;
    @MockBean
    private TagRepository tagRepository;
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
                Arguments.of("Ampersand&Test"),
                Arguments.of("greaterthanfiftyfivecharactersssssssssssssssssssssssssss")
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
                Arguments.of("11/03/2003"),
                Arguments.of("50/09/" + futureYear),
                Arguments.of("30/02/" + getNextLeapYear()),
                Arguments.of("14/04/55000"),
                Arguments.of("14/04/550"),
                Arguments.of("//"),
                Arguments.of(""),
                Arguments.of("32/01/" + futureYear),
                Arguments.of("31/11/" + futureYear),
                Arguments.of("00/12/" + futureYear),
                Arguments.of("15/00/" + futureYear),
                Arguments.of("15/13/" + futureYear),
                Arguments.of("15/12/991"),
                Arguments.of("15/12/1"),
                Arguments.of("15-12-1949"),
                Arguments.of("15.08." + (LocalDate.now().getYear() - 1)),
                Arguments.of("15//" + futureYear),
                Arguments.of("/08/" + futureYear),
                Arguments.of("15/08/"),
                Arguments.of("15/08/2O25"),
                Arguments.of("15/08/20_5"),
                Arguments.of("15 08 " + futureYear),
                Arguments.of("15-08/2025"),
                Arguments.of("15/08-2025"),
                Arguments.of("15/08/2025/extra"),
                Arguments.of("August 15, 2025")
        );
    }

    static Stream<Arguments> validDateInputs() {
        int futureYear = LocalDate.now().plusYears(2).getYear();
        return Stream.of(
                Arguments.of("29/02/" + getNextLeapYear()),
                Arguments.of("12/02/" + futureYear),
                Arguments.of("12/4/" + futureYear),
                Arguments.of("01/01/" + futureYear),
                Arguments.of("31/12/" + futureYear),
                Arguments.of("29/02/" + getNextLeapYear()),
                Arguments.of("1/1/" + futureYear),
                Arguments.of("01-01-" + futureYear),
                Arguments.of("1-1-" + futureYear),
                Arguments.of("01.01." + futureYear),
                Arguments.of("1.1." + futureYear),
                Arguments.of("01/01/" + (futureYear % 100)),
                Arguments.of("1/1/" + (futureYear % 100))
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
                Arguments.of("Ngāti Raukawa - Māori Heritage"),
                Arguments.of("Planification stratégique 2025"),
                Arguments.of("Déploiement v2.1"),
                Arguments.of("Révision de l'offre"),
                Arguments.of("مرحلة 1"),                         // The rest below are generated by GPT
                Arguments.of("مهمة جديدة اليوم"),
                Arguments.of("Перевірка завдання 3"),
                Arguments.of("Zadanie końcowe"),
                Arguments.of("Тестирование функции"),
                Arguments.of("จัดการโครงการ"),
                Arguments.of("タスク作成"),
                Arguments.of("项目管理 - 版本2"),
                Arguments.of("Chấm điểm bài tập"),
                Arguments.of("Revisão de código"),
                Arguments.of("Analyser le document d'Étude"),
                Arguments.of("Ajout d'un nouvel utilisateur"),
                Arguments.of("Tātari kōnae – wāhanga tuarua"),
                Arguments.of("Dati ng ulat ni Juan"),
                Arguments.of("L'école d'Ingénierie"),
                Arguments.of("Final Exam Review - 2024"),
                Arguments.of("Budget Q4 2025"),
                Arguments.of("Child's Playbook"),
                Arguments.of("O'Reilly Training Task"),
                Arguments.of("Préparation d’examen"),
                Arguments.of("Analyse économique 3.2"),
                Arguments.of("Verificare modulo 7"),
                Arguments.of("Prüfung der Benutzerrechte"),
                Arguments.of("User Feedback – Phase 1"),
                Arguments.of("Daily standup notes"),
                Arguments.of("Fix bug 1023 - urgent"),
                Arguments.of("Task 123"),
                Arguments.of("A"),
                Arguments.of("مرحبا بالعالم"),
                Arguments.of("Zadanie numer pięć"),
                Arguments.of("Nota del curso v1.0"),
                Arguments.of("Revisión diaria"),
                Arguments.of("改善点の確認"),
                Arguments.of("New Task - John's Version"),
                Arguments.of("Standup - 10.05.2025"),
                Arguments.of("Feature rollout v3.0"),
                Arguments.of("Analyse du marché – S1"),
                Arguments.of("Étape numéro un"),
                Arguments.of("དགོས་མཁོ་ཞིབ་འཇུག"),
                Arguments.of("དཔེ་མཛོད་ཀྱི་ལས་ཀ"),
                Arguments.of("མཐར་འཁྱོལ་ཞིབ་དཔྱད"),
                Arguments.of("རིམ་པ་གསར་པ།"),
                Arguments.of("གསར་བརྗེ་བྱ་རྒྱུ་པ།"),
                Arguments.of("གནད་འགག་ལས་ཀ་ v2.0")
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
                Arguments.of("Ampersand&Test"),            // The following is generated with chatgpt
                Arguments.of("Fix@bug"),                   // @ not allowed
                Arguments.of("Price#update"),              // # not allowed
                Arguments.of("50% Complete"),              // % not allowed
                Arguments.of("Dev & QA"),                  // & not allowed
                Arguments.of("Urgent!"),                   // ! not allowed
                Arguments.of("To-do*now"),                 // * not allowed
                Arguments.of("How? When?"),                // ? not allowed
                Arguments.of("Review=Today"),              // = not allowed
                Arguments.of("Run_this_now"),              // Underscore not allowed
                Arguments.of("Start/stop"),                // Slash not allowed
                Arguments.of("Back\\up"),                  // Backslash not allowed
                Arguments.of("Pipe | symbol"),             // Pipe not allowed
                Arguments.of("Check <this>"),              // Angle brackets not allowed
                Arguments.of("**Bold Task**"),             // Markdown-style asterisks
                Arguments.of("1234^5678"),                 // Caret not allowed
                Arguments.of("🚀 Launch"),                 // Emoji not allowed
                Arguments.of("Fix 💡 Issue"),              // Emoji in middle
                Arguments.of("📊 Data"),                   // Emoji start
                Arguments.of("مهمة جديدة!"),                // Arabic with ! (not allowed)
                Arguments.of("测试@任务"),                    // Chinese with @
                Arguments.of("デバッグ#タスク"),              // Japanese with #
                Arguments.of("Задача_тест"),               // Cyrillic with underscore
                Arguments.of("Prüfung@Heute"),             // German with @
                Arguments.of("Révision – test!"),          // French with exclamation
                Arguments.of("Étape $1"),                  // $ not allowed
                Arguments.of("ファイル名<>"),                // Japanese with angle brackets
                Arguments.of("नया_कार्य"),                 // Hindi with underscore
                Arguments.of("⛔ Important"),               // Symbol emoji
                Arguments.of("⚠️ Review needed"),           // Combined emoji with VS-16
                Arguments.of("⬆️⬇️"),                      // Arrows (emoji)
                Arguments.of("版本更新✓"),                   // Checkmark emoji
                Arguments.of("ལས་ཀ།✅"),                     // Tibetan with checkmark emoji
                Arguments.of("L'école – update ✅"),        // Emoji with French
                Arguments.of("١٢٣٤٥٦٧٨٩٪"),                 // Arabic percent
                Arguments.of("Changement = confirmé"),     // Equal sign
                Arguments.of("完成了吗？")                   // Chinese question mark
        );
    }

    @BeforeEach
    void setUp() {
        RenovationRepository renovationRepository = mock(RenovationRepository.class);
        renovationRecord = mock(RenovationRecord.class);
        userProfile = mock(UserProfile.class);

        recordService = new RenovationService(renovationRepository, roomRepository, taskRepository, tagRepository);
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
        when(recordService.getRenovationRecord(renovationRecordName, userId)).thenReturn(null);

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
        List<Object> roomNames = Arrays.asList("greaterthanfiftyfivecharactersssssssssssssssssssssssssss", "greaterthanfiftyfivecharactersssssssssssssssssssssssssss");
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
        Assertions.assertTrue(errors.isEmpty(), date + errors.get(RENOVATION_TASK_DATE_ERROR_ATTRIBUTE));
    }

    @ParameterizedTest
    @MethodSource("validTaskNameInputs")
    void CheckTaskName_ValidInputs_NoErrorsAdded(String name) {
        HashMap<String, String> errors = new HashMap<>();
        renovationValidator.validateTaskName(name, errors);
        assertTrue(errors.isEmpty(), "Valid names should not produce validation errors: " + errors.get(TASK_NAME_ERROR_ATTRIBUTE));
    }

    @ParameterizedTest
    @MethodSource("invalidTaskNameInputs")
    void CheckTaskName_InvalidInputs_ErrorsAdded(String name) {
        HashMap<String, String> errors = new HashMap<>();
        renovationValidator.validateTaskName(name, errors);
        assertFalse(errors.isEmpty(), "invalid names should produce validation errors: " + errors.size());
    }

    @Test
    void CheckTaskDescription_NotEmpty_NoErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        String description = "Hello this is a description";
        renovationValidator.validateTaskDescription(description, errors);
        assertTrue(errors.isEmpty(), "Valid description should not produce validation error: " + errors);
    }

    @Test
    void CheckTaskDescription_Empty_ErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        String description = "     ";
        renovationValidator.validateTaskDescription(description, errors);
        assertFalse(errors.isEmpty(), "Invalid description should produce validation error: " + errors);
    }
}