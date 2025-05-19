package nz.ac.canterbury.seng302.homehelper.unit.validator;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.validator.RenovationValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

@Import(RenovationValidator.class)
class TagValidatorTest {
    private RenovationValidator renovationValidator;
    private RenovationRecord renovationRecord;

    @Mock
    private RenovationRepository renovationRepository;
    @Mock
    private RoomRepository roomRepository;
    @Mock
    private TaskRepository taskRepository;
    @Mock
    private TagRepository tagRepository;

    // Generated with ChaGPT, manually verified
    static Stream<Arguments> provideValidTagNames() {
        return Stream.of(
                // Simple and base cases
                Arguments.of("tag123"),                          // Latin + numbers
                Arguments.of("123tag"),                          // Numbers + Latin
                Arguments.of("tag_123"),                         // Latin + underscore + numbers
                Arguments.of("hello-world!"),                    // Latin + hyphen + punctuation
                Arguments.of("a"),                               // Single Latin letter

                // Diacritics and composed Latin letters
                Arguments.of("déjà_vu"),                         // Latin with diacritics + underscore
                Arguments.of("cliché#2025"),                     // Latin + accent + symbol + number
                Arguments.of("façade!"),                         // Latin + cedilla + punctuation

                // Mixed scripts: Latin + non-Latin letters
                Arguments.of("data_分析"),                        // Latin + Chinese
                Arguments.of("hello_مرحبا"),                     // Latin + Arabic
                Arguments.of("русский123test"),                 // Cyrillic + Latin + numbers
                Arguments.of("मिक्सtag"),                         // Hindi + Latin

                // Scripts from various languages
                Arguments.of("こんにちは123"),                   // Japanese Hiragana + numbers
                Arguments.of("안녕@world"),                      // Korean Hangul + symbol + Latin
                Arguments.of("γειάσου-2025!"),                  // Greek + numbers + symbols
                Arguments.of("שָׁלוֹם_tag"),                     // Hebrew + Latin
                Arguments.of("добро-пожаловать!"),              // Cyrillic + hyphen + symbol
                Arguments.of("tag🌍"),                           // Latin + emoji (if emojis are allowed)

                // Symbol-heavy but with at least one letter
                Arguments.of("###abc###"),                      // Symbols + Latin
                Arguments.of("@#世界123!"),                      // Symbols + Chinese + numbers
                Arguments.of("⚡️cool_tag✨"),                    // Emojis + Latin + underscore
                Arguments.of("123#مرحبا!@"),                     // Numbers + symbols + Arabic

                // Edge combinations
                Arguments.of("用户_user123"),                   // Chinese + Latin + numbers
                Arguments.of("123_über!"),                      // Numbers + Latin with umlaut + punctuation
                Arguments.of("नमस्ते#tag_42"),                   // Hindi + Latin + symbols + numbers
                Arguments.of("tag-مرحبا-123"),                  // Latin + Arabic + hyphens + numbers
                Arguments.of("שָׁלוֹם@123!hello"),               // Hebrew + Latin + symbols + numbers
                Arguments.of("Русский_分析_2025"),              // Cyrillic + Chinese + numbers
                Arguments.of("¡Hola_mundo_123!"),               // Spanish + symbols + numbers
                Arguments.of("123_ありがとう_456"),               // Japanese + numbers + underscores

                // Escaped or rare punctuation
                Arguments.of("tag$name%你好"),                  // Latin + symbol + Chinese
                Arguments.of("€conomía2025"),                   // Latin + currency symbol + numbers
                Arguments.of("hello•مرحبا•123"),                // Dots + Latin + Arabic + numbers
                Arguments.of("tag—分析—2025"),                  // Em dash + Latin + Chinese + numbers

                // Combining diacritical marks (e.g., accents added after base char)
                Arguments.of("e\u0301clair123"),                // Latin + combining acute accent (é) + numbers

                // Optional: Emoji-based but has letters
                Arguments.of("🚀launch计划"),                    // Emoji + Latin + Chinese
                Arguments.of("🔥🔥test🔥🔥")                     // Emojis + Latin
        );
    }

    static Stream<Arguments> provideInvalidTagNames() {
        return Stream.of(
                Arguments.of("123456"),                  // Numbers only
                Arguments.of("!@#$%^&*()"),              // Symbols only
                Arguments.of("____"),                    // Underscores only
                Arguments.of("     "),                   // Whitespace only
                Arguments.of("123_456"),                 // Numbers + underscore, no letters
                Arguments.of("!@#_123"),                 // Symbols + numbers
                Arguments.of("---"),                     // Dashes only
                Arguments.of("123!456"),                 // Numbers + punctuation
                Arguments.of("💯🔥🚀"),                    // Emojis only
                Arguments.of("123💡456"),                 // Numbers + emoji
                Arguments.of("🚀_#_🔥"),                   // Symbols + emojis
                Arguments.of("١٢٣٤٥٦"),                  // Arabic-Indic numerals only (no letters)
                Arguments.of("１２３４５"),               // Full-width numerals (common in Japanese/Chinese)
                Arguments.of("٢٥٥١٥"),                   // Eastern Arabic numerals only
                Arguments.of("०१२३४५"),                 // Hindi numerals (Devanagari digits only)
                Arguments.of("٣.١٤١٥"),                  // Decimal number in Arabic numerals
                Arguments.of("١٢٣٤٥@!"),                 // Symbols + numerals, no letters
                Arguments.of("💥💢🔒💀"),                   // Emojis (no text content)
                Arguments.of("№#%@&"),                   // Symbols from multiple scripts, no letters
                Arguments.of("////"),                    // Slashes only
                Arguments.of("--__--"),                  // Hyphens and underscores
                Arguments.of("•●○◇◆"),                   // Decorative symbols
                Arguments.of("￥€£"),                     // Currency symbols only
                Arguments.of("∑∞≈√"),                   // Math symbols only

                // Edge: empty or null equivalent
                Arguments.of(""),                        // Empty string
                Arguments.of(" "),                       // Non-breaking space (U+00A0)
                Arguments.of("\u200B"),                  // Zero-width space
                Arguments.of("\u3000"),                  // Ideographic space (Japanese full-width space)
                Arguments.of("\t\n"),                    // Tab/newline characters only
                Arguments.of("👨‍👩‍👧‍👦")                  // ZWJ emoji sequence (family emoji)
        );
    }


    @BeforeEach
    public void setUp() {
        renovationRecord = mock(RenovationRecord.class);

        RenovationService recordService = new RenovationService(renovationRepository, roomRepository, taskRepository, tagRepository);
        renovationValidator = new RenovationValidator(recordService);
    }

    @ParameterizedTest
    @MethodSource("provideInvalidTagNames")
    @WithMockUser
    void CheckTagName_InvalidInput_ErrorsAdded(String invalidTagName) {
        Tag tag = new Tag();
        tag.setName(invalidTagName);
        Map<String, String> errors = renovationValidator.validateTag(tag, renovationRecord);
        assertFalse(errors.isEmpty());
    }

    @ParameterizedTest
    @MethodSource("provideValidTagNames")
    @WithMockUser
    void CheckTagName_ValidInput_NoErrorsAdded(String invalidTagName) {
        Tag tag = new Tag();
        tag.setName(invalidTagName);
        Map<String, String> errors = renovationValidator.validateTag(tag, renovationRecord);
        assertTrue(errors.isEmpty());
    }

    @Test
    @WithMockUser
    void CheckTagNameLength_InvalidInput_ErrorsAdded() {
        Tag tag = new Tag();
        String tagMoreThanLimit = "a".repeat(36);
        tag.setName(tagMoreThanLimit);
        Map<String, String> errors = renovationValidator.validateTag(tag, renovationRecord);
        assertTrue(!errors.isEmpty());
    }

    @Test
    @WithMockUser
    void CheckTagNameLength_ValidInput_ErrorsAdded() {
        Tag tag = new Tag();
        String tagMoreThanLimit = "a".repeat(35);
        tag.setName(tagMoreThanLimit);
        Map<String, String> errors = renovationValidator.validateTag(tag, renovationRecord);
        assertTrue(errors.isEmpty());
    }

    @Test
    @WithMockUser
    void CheckTagNameLength_LargeInput_ErrorsAdded() {
        Tag tag = new Tag();
        String tagMoreThanLimit = "a".repeat(23435);
        tag.setName(tagMoreThanLimit);
        Map<String, String> errors = renovationValidator.validateTag(tag, renovationRecord);
        assertTrue(!errors.isEmpty());
    }

    @Test
    @WithMockUser
    void CheckTagNameLength_NormalValidInput_ErrorsAdded() {
        Tag tag = new Tag();
        String tagMoreThanLimit = "Glowup";
        tag.setName(tagMoreThanLimit);
        Map<String, String> errors = renovationValidator.validateTag(tag, renovationRecord);
        assertTrue(errors.isEmpty());
    }

}