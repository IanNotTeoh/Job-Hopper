package nz.ac.canterbury.seng302.homehelper.unit.validator;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobPostingService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.ProfanityService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.validator.JobValidator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class JobValidatorTest {
    private JobValidator jobValidator;

    @Mock
    private JobPostingService jobPostingService;

    private static String padTo150Chars(String base) {
        int length = base.codePointCount(0, base.length());
        if (length >= 150) return base;

        int needed = 150 - length;
        return base + "x".repeat(needed);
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

    static Stream<Arguments> validMessage() {
        return Stream.of(
                Arguments.of(padTo150Chars("")),
                Arguments.of(padTo150Chars("   ")),
                Arguments.of(padTo150Chars("Hello@World")),
                Arguments.of(padTo150Chars("Test#String")),
                Arguments.of(padTo150Chars("Dollar$ign")),
                Arguments.of(padTo150Chars("Percent%Value")),
                Arguments.of(padTo150Chars("Ampersand&Test")),
                Arguments.of(padTo150Chars("Fix@bug")),
                Arguments.of(padTo150Chars("Price#update")),
                Arguments.of(padTo150Chars("50% Complete")),
                Arguments.of(padTo150Chars("Dev & QA")),
                Arguments.of(padTo150Chars("Urgent!")),
                Arguments.of(padTo150Chars("To-do*now")),
                Arguments.of(padTo150Chars("How? When?")),
                Arguments.of(padTo150Chars("Review=Today")),
                Arguments.of(padTo150Chars("Run_this_now")),
                Arguments.of(padTo150Chars("Start/stop")),
                Arguments.of(padTo150Chars("Back\\up")),
                Arguments.of(padTo150Chars("Pipe | symbol")),
                Arguments.of(padTo150Chars("Check <this>")),
                Arguments.of(padTo150Chars("**Bold Task**")),
                Arguments.of(padTo150Chars("1234^5678")),
                Arguments.of(padTo150Chars("🚀 Launch")),
                Arguments.of(padTo150Chars("Fix 💡 Issue")),
                Arguments.of(padTo150Chars("📊 Data")),
                Arguments.of(padTo150Chars("مهمة جديدة!")),
                Arguments.of(padTo150Chars("测试@任务")),
                Arguments.of(padTo150Chars("デバッグ#タスク")),
                Arguments.of(padTo150Chars("Задача_тест")),
                Arguments.of(padTo150Chars("Prüfung@Heute")),
                Arguments.of(padTo150Chars("Révision – test!")),
                Arguments.of(padTo150Chars("Étape $1")),
                Arguments.of(padTo150Chars("ファイル名<>")),
                Arguments.of(padTo150Chars("नया_कार्य")),
                Arguments.of(padTo150Chars("⛔ Important")),
                Arguments.of(padTo150Chars("⚠️ Review needed")),
                Arguments.of(padTo150Chars("⬆️⬇️")),
                Arguments.of(padTo150Chars("版本更新✓")),
                Arguments.of(padTo150Chars("ལས་ཀ།✅")),
                Arguments.of(padTo150Chars("L'école – update ✅")),
                Arguments.of(padTo150Chars("١٢٣٤٥٦٧٨٩٪")),
                Arguments.of(padTo150Chars("Changement = confirmé")),
                Arguments.of(padTo150Chars("完成了吗？")),
                Arguments.of(padTo150Chars("Hello! I am very interested in this job, I have experience in cleaning & organizing. Could you please consider my application?")),
                Arguments.of(padTo150Chars("I am reliable 🚀 and hard-working. Please consider my application for the job.")),
                Arguments.of(padTo150Chars("Bonjour! Je suis intéressé par ce poste. 🌟 Merci de prendre en compte ma candidature.")),
                Arguments.of(padTo150Chars("您好，我非常适合这个职位，并且期待加入您的团队。谢谢！")),
                Arguments.of(padTo150Chars("Hola! I can start mañana, also flexible on weekends. Please contact me at email@example.com")),
                Arguments.of(padTo150Chars("Available Monday-Friday: 9am-5pm. Experienced in home maintenance, gardening, and light carpentry. #reliable #punctual")),
                Arguments.of(padTo150Chars("I ❤️ cleaning & organizing! 🏡💼 Looking forward to working with you.")),
                Arguments.of(padTo150Chars("!@#$%^&*()_+[]{}|;:'\",.<>?/`~ Repeat edge cases to see if validator flags something correctly.")),
                Arguments.of(padTo150Chars("Thank you for your time and consideration. I am confident that I can contribute to this job and would be thrilled to join your team.")),
                Arguments.of(
                        "Line1\nLine2\nLine3\nLine4\nLine5\nLine6\nLine7\nLine8\nLine9\nLine10\nLine11\nLine12\nLine13\nLine14\nLine15"
                )
        );

    }

    static Stream<Arguments> invalidMessage() {
        return Stream.of(
                Arguments.of("x".repeat(160)),
                Arguments.of("!@#$%^&*()_+".repeat(15)),
                Arguments.of("This is a very long message that exceeds the allowed 150 characters. \nIt includes punctuation!!! and should trigger the validator for being too long. \n"),
                Arguments.of("I ❤️ cleaning & organizing! 🏡💼 ".repeat(10)),
                Arguments.of("Line1\\nLine2\\nLine3\\nLine4\\nLine5\\nLine6" +
                        "\\nLine7\\nLine8\\nLine9\\nLine10\\nLine11\\nLine12" +
                        "\\nLine13\\nLine14\\nLine15\\nLine6\\nLine16\\nLine17Line18\\n\\nEXTRA_LINE"
                ),
                Arguments.of("测试@任务🚀🔥💡! ".repeat(20)),
                Arguments.of("<<This>> message is definitely longer than 150 chars because we are adding a lot of repeated sequences like <abc> to force it past the limit. <abc>".repeat(3)),
                Arguments.of("   ! ! !   ".repeat(20)),
                Arguments.of("Supercalifragilisticexpialidocious".repeat(5)),
                Arguments.of("مرحبا世界Привет".repeat(20))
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

    @BeforeEach
    void setUp() {
        ProfanityService mockProfanityService = mock(ProfanityService.class);
        JobRepository mockJobRepository = mock(JobRepository.class);
        RenovationService mockrenovationService = mock(RenovationService.class);
        TagRepository mockTagRepository = mock(TagRepository.class);
        JobService jobService = new JobService(mockJobRepository, mockrenovationService, mockTagRepository);
        jobValidator = new JobValidator(jobService, mockProfanityService, jobPostingService);
    }

    @ParameterizedTest
    @MethodSource("invalidDateInputs")
    void CheckDateFormat_InvalidInput_ErrorsAdded(String date) {
        HashMap<String, String> errors = new HashMap<>();
        jobValidator.validateDate(date, errors);
        Assertions.assertFalse(errors.isEmpty());
    }

    @ParameterizedTest
    @MethodSource("validDateInputs")
    void CheckDateFormat_ValidInput_NoErrorsAdded(String date) {
        HashMap<String, String> errors = new HashMap<>();
        jobValidator.validateDate(date, errors);
        Assertions.assertTrue(errors.isEmpty(), date + errors.get(RENOVATION_JOB_DATE_ERROR_ATTRIBUTE));
    }

    @ParameterizedTest
    @MethodSource("validTaskNameInputs")
    void CheckJobName_ValidInputs_NoErrorsAdded(String name) {
        HashMap<String, String> errors = new HashMap<>();
        jobValidator.validateJobName(name, errors);
        assertTrue(errors.isEmpty(), "Valid names should not produce validation errors: " + errors.get(JOB_NAME_ERROR_ATTRIBUTE));
    }

    @ParameterizedTest
    @MethodSource("invalidTaskNameInputs")
    void CheckJobName_InvalidInputs_ErrorsAdded(String name) {
        HashMap<String, String> errors = new HashMap<>();
        jobValidator.validateJobName(name, errors);
        assertFalse(errors.isEmpty(), "invalid names should produce validation errors: " + errors.size());
    }

    @Test
    void CheckJobDescription_NotEmpty_NoErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        String description = "Hello this is a description";
        jobValidator.validateJobDescription(description, errors);
        assertTrue(errors.isEmpty(), "Valid description should not produce validation error: " + errors);
    }

    @Test
    void CheckJobDescription_Empty_ErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        String description = "     ";
        jobValidator.validateJobDescription(description, errors);
        assertFalse(errors.isEmpty(), "Invalid description should produce validation error: " + errors);
    }

    @ParameterizedTest
    @MethodSource("validMessage")
    void CheckApplicationMessage_ValidInputs_NoErrorsAdded(String message) {
        Map<String, String> errors =
                jobValidator.validateApplication(message);
        assertTrue(errors.isEmpty(), "Valid message should not produce " +
                "validation " +
                "errors: " + errors.get(JOB_APPLICATION_MESSAGE_ERROR));
    }

    @ParameterizedTest
    @MethodSource("invalidMessage")
    void CheckApplicationMessage_InValidInputs_ErrorsAdded(String message) {
        Map<String, String> errors =
                jobValidator.validateApplication(message);
        assertFalse(errors.isEmpty(), "invalid message should produce validation errors: " + errors.size());
    }

    @Test
    void CheckNumWorkersAcceptedNotExceeded_ValidInputs_NoErrorsAdded() {
        JobPosting jobPosting = new JobPosting(new Job(), 2, BigDecimal.valueOf(2));
        jobPosting.setJobWorkers(List.of(new UserProfile()));

        when(jobPostingService.getJobPostingById(anyLong())).thenReturn(Optional.of(jobPosting));
        Map<String, String> errors = jobValidator.validateNumApplicantsAccepted(1L);

        assertTrue(errors.isEmpty(), "Valid num workers should not produce validation errors: " + errors);
    }

    @Test
    void CheckNumWorkersAcceptedNotExceeded_InvalidInputs_ErrorsAdded() {
        JobPosting jobPosting = new JobPosting(new Job(), 2, BigDecimal.valueOf(2));
        jobPosting.setJobWorkers(List.of(new UserProfile(), new UserProfile()));

        when(jobPostingService.getJobPostingById(anyLong())).thenReturn(Optional.of(jobPosting));
        Map<String, String> errors = jobValidator.validateNumApplicantsAccepted(1L);

        assertFalse(errors.isEmpty(), "invalid num workers should produce validation errors: " + errors);
    }

    @Test
    void UserTryToPostJob_ButDoesNotHaveEnoughPoints_ErrorMessageDisplay() {
        Map<String, String> errors = jobValidator.validateJobPost("10", "6", null, "Rancagua", BigDecimal.valueOf(50), "01/01/2100");
        assertFalse(errors.isEmpty());
        assertTrue(errors.containsKey(JOB_POINTS_ERROR_ATTRIBUTE));
    }

    @Test
    void UserTryToPostJob_HasExactlyEnoughPoints_ErrorMessageDisplay(){
        Map<String, String> errors =  jobValidator.validateJobPost("10","5",
                null,"Rancagua",BigDecimal.valueOf(50), "01/01/2100");
        assertTrue(errors.isEmpty());
    }

    @Test
    void UserTryToPostJob_EnterNegativeNumberOfPoints_ErrorMessageDisplay(){
        Map<String, String> errors =  jobValidator.validateJobPost("-10","5",
                null,"Rancagua",BigDecimal.valueOf(50), "01/01/2100");
        assertFalse(errors.isEmpty());
        assertTrue(errors.containsKey(JOB_POINTS_ERROR_ATTRIBUTE));
    }

    @Test
    void UserTryToPostJob_EnterNegativeNumberOfWorkers_ErrorMessageDisplay(){
        Map<String, String> errors =  jobValidator.validateJobPost("2","-5",
                null,"Rancagua",BigDecimal.valueOf(50), "01/01/2100");
        assertFalse(errors.isEmpty());
        assertTrue(errors.containsKey(JOB_NUM_WORKERS_ERROR_ATTRIBUTE));
    }

    @Test
    void UserTryToPostJob_EnterZeroNumberOfWorkers_ErrorMessageDisplay(){
        Map<String, String> errors =  jobValidator.validateJobPost("2","0",
                null,"Rancagua",BigDecimal.valueOf(50), "01/01/2100");
        assertFalse(errors.isEmpty());
        assertTrue(errors.containsKey(JOB_NUM_WORKERS_ERROR_ATTRIBUTE));
    }

    @Test
    void UserTryToPostJob_EnterOver100NumberOfWorkers_ErrorMessageDisplay(){
        Map<String, String> errors =  jobValidator.validateJobPost("2","101",
                null,"Rancagua",BigDecimal.valueOf(50), "01/01/2100");
        assertFalse(errors.isEmpty());
        assertTrue(errors.containsKey(JOB_NUM_WORKERS_ERROR_ATTRIBUTE));
    }

    @Test
    void UserTryToPostJob_EnterOverCorrectNumberOfWorkers_ErrorMessageDisplay(){
        Map<String, String> errors =  jobValidator.validateJobPost("2","4",
                null,"Rancagua",BigDecimal.valueOf(50), "01/01/2100");
        assertTrue(errors.isEmpty());

    }

    @Test
    void UserTryToPostJob_EnterZeroNumberOfPoints_ErrorMessageDisplay(){
        Map<String, String> errors =  jobValidator.validateJobPost("0","5",
                null,"Rancagua",BigDecimal.valueOf(50), "01/01/2100");
        assertFalse(errors.isEmpty());
        assertTrue(errors.containsKey(JOB_POINTS_ERROR_ATTRIBUTE));
    }

    @Test
    void UserTryToPostJob_EnterOver100NumberOfPoints_ErrorMessageDisplay(){
        Map<String, String> errors =  jobValidator.validateJobPost("110","5",
                null,"Rancagua",BigDecimal.valueOf(50), "01/01/2100");
        assertFalse(errors.isEmpty());
        assertTrue(errors.containsKey(JOB_POINTS_ERROR_ATTRIBUTE));
    }

    @Test
    void UserTryToPostJob_EnterCorrectNumberOfPoints_ErrorMessageDisplay(){
        Map<String, String> errors =  jobValidator.validateJobPost("100","5",
                null,"Rancagua",BigDecimal.valueOf(10000), "01/01/2100");
        assertTrue(errors.isEmpty());
    }

    @Test
    void UserTryToPostJob_EnterEmptyNumberOfPoints_ErrorMessageDisplay(){
        Map<String, String> errors =  jobValidator.validateJobPost("","5",
                null,"Rancagua",BigDecimal.valueOf(50), "01/01/2100");
        assertFalse(errors.isEmpty());
        assertTrue(errors.containsKey(JOB_POINTS_ERROR_ATTRIBUTE));
    }

    @Test
    void UserTryToPostJob_EnterNullNumberOfPoints_ErrorMessageDisplay(){
        Map<String, String> errors =  jobValidator.validateJobPost(null,"5",
                null,"Rancagua",BigDecimal.valueOf(50), "01/01/2100");
        assertFalse(errors.isEmpty());
        assertTrue(errors.containsKey(JOB_POINTS_ERROR_ATTRIBUTE));
    }

    @Test
    void UserTryToPostJob_EnterEmptyNumberOfWorkers_ErrorMessageDisplay(){
        Map<String, String> errors =  jobValidator.validateJobPost("2"," ",
                null,"Rancagua",BigDecimal.valueOf(50), "01/01/2100");
        assertFalse(errors.isEmpty());
        assertTrue(errors.containsKey(JOB_NUM_WORKERS_ERROR_ATTRIBUTE));
    }

    @Test
    void UserTryToPostJob_EnterNullNumberOfWorkers_ErrorMessageDisplay(){
        Map<String, String> errors =  jobValidator.validateJobPost("2",null,
                null,"Rancagua",BigDecimal.valueOf(50), "01/01/2100");
        assertFalse(errors.isEmpty());
        assertTrue(errors.containsKey(JOB_NUM_WORKERS_ERROR_ATTRIBUTE));
    }

    @Test
    void UserTryToPostJob_EnterMathExperionsNumberOfWorkers_ErrorMessageDisplay(){
        Map<String, String> errors =  jobValidator.validateJobPost("2","e",
                null,"Rancagua",BigDecimal.valueOf(50), "01/01/2100");
        assertFalse(errors.isEmpty());
        assertTrue(errors.containsKey(JOB_NUM_WORKERS_ERROR_ATTRIBUTE));
    }

    @Test
    void UserTryToPostJob_LettersNumberOfPoints_ErrorMessageDisplay(){
        Map<String, String> errors =  jobValidator.validateJobPost("fdsafa","5",
                null,"Rancagua",BigDecimal.valueOf(50), "01/01/2100");
        assertFalse(errors.isEmpty());
        assertTrue(errors.containsKey(JOB_POINTS_ERROR_ATTRIBUTE));
    }

    @Test
    void UserTryToPostJob_LongNumberOfWorkers_ErrorMessageDisplay() {
        Map<String, String> errors = jobValidator.validateJobPost("3",
                "43241353254355432543",
                null,"Rancagua",BigDecimal.valueOf(50), "01/01/2100");
        assertFalse(errors.isEmpty());
        assertTrue(errors.containsKey(JOB_NUM_WORKERS_ERROR_ATTRIBUTE));
    }

    @Test
    void UserTryToPostJob_LongNumberOfPoints_ErrorMessageDisplay() {
        Map<String, String> errors = jobValidator.validateJobPost(
                "42398492038409328493289438",
                "2",
                null,"Rancagua",BigDecimal.valueOf(50), "01/01/2100");
        assertFalse(errors.isEmpty());
        assertTrue(errors.containsKey(JOB_POINTS_ERROR_ATTRIBUTE));
    }
}
