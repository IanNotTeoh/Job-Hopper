package nz.ac.canterbury.seng302.homehelper.unit.util;

import nz.ac.canterbury.seng302.homehelper.utility.InputNormalisation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.context.annotation.Import;

import java.util.HashMap;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.INVALID_RENOVATION_DESCRIPTION_LENGTH;
import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.RENOVATION_DESC_ERROR_ATTRIBUTE;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Import(InputNormalisation.class)
class InputNormalisationTest {
    private final InputNormalisation inputNormalisation = new InputNormalisation();

    @Test
    void CheckRenovationDesc_ValidDescription_NoErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        String validDescription = "This is a short renovation record description.";
        inputNormalisation.checkTextLengthLimit(validDescription, errors, RENOVATION_DESC_ERROR_ATTRIBUTE, INVALID_RENOVATION_DESCRIPTION_LENGTH, 512);
        assertTrue(errors.isEmpty(), "Expected valid description but got: " + errors);
    }

    @ParameterizedTest
    @ValueSource(strings = {"\n", "\uD83D\uDE0D", "你", "à", "\t"})
    void CheckRenovationDesc_ValidText_NoErrorsAdded(String text) {
        HashMap<String, String> errors = new HashMap<>();
        String validDescription = text.repeat(512);
        inputNormalisation.checkTextLengthLimit(validDescription, errors, RENOVATION_DESC_ERROR_ATTRIBUTE, INVALID_RENOVATION_DESCRIPTION_LENGTH, 512);
        assertTrue(errors.isEmpty(), "Expected valid description but got: " + errors);
    }


    @Test
    void CheckRenovationDesc_DescInvalid_ErrorsAdded() {
        HashMap<String, String> errors = new HashMap<>();
        String invalidDescription = "A".repeat(513);  // String with 513 characters
        inputNormalisation.checkTextLengthLimit(invalidDescription, errors, RENOVATION_DESC_ERROR_ATTRIBUTE, INVALID_RENOVATION_DESCRIPTION_LENGTH, 512);
        assertFalse(errors.isEmpty(), errors.toString());
    }
}
