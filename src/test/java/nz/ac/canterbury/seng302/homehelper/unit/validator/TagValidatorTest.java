package nz.ac.canterbury.seng302.homehelper.unit.validator;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.validator.RenovationValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.Map;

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
    @Mock
    private UserProfile userProfile;

    @BeforeEach
    public void setUp() {
        renovationRecord = mock(RenovationRecord.class);

        RenovationService recordService = new RenovationService(renovationRepository, roomRepository, taskRepository, tagRepository);
        renovationValidator = new RenovationValidator(recordService);
    }


    @ParameterizedTest
    @ValueSource(strings = {"12345", "!!!@@@", "     ", "000", "-_-", "\uD83D\uDE00"})
    @WithMockUser
    void CheckTagName_InvalidInput_ErrorsAdded(String invalidTagName) {
        Tag tag = new Tag();
        tag.setName(invalidTagName);
        Map<String, String> errors = renovationValidator.validateTag(tag, renovationRecord);
        assertFalse(errors.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"exampleTagName", "AnotherTag$%&*&*4654784", "lowercase", "123Tag", "TAG-UPPER", "爱猫"})
    @WithMockUser
    void CheckTagName_ValidInput_NoErrorsAdded(String invalidTagName) {
        Tag tag = new Tag();
        tag.setName(invalidTagName);
        Map<String, String> errors = renovationValidator.validateTag(tag, renovationRecord);
        assertTrue(errors.isEmpty());
    }
}
