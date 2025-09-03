package nz.ac.canterbury.seng302.homehelper.utility;

import java.text.BreakIterator;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;

public class InputNormalisation {

    private static void addErrorsToMap(Map<String, String> errors, String errorAttribute, String errorMessage) {
        if (errors.containsKey(errorAttribute)) {
            errors.put(errorAttribute, errors.get(errorAttribute) + "<br>" + errorMessage);
        } else {
            errors.put(errorAttribute, errorMessage);
        }
    }

    /**
     * Validates that the provided description does not exceed
     * maxCharacters number of user-visible characters (grapheme clusters).
     * <p>
     * This method normalizes the input to Unicode NFC form to ensure that composed
     * characters (e.g., 'é') and emojis are counted correctly as a single character.
     * It uses a {@link BreakIterator} with the default locale to accurately count
     * grapheme clusters according to language-specific text boundaries.
     * </p>
     *
     * @param textInput the text to validate
     * @param errors    the map to which a validation message will be added if the limit is exceeded
     */
    public static void checkTextLengthLimit(String textInput, Map<String, String> errors, String errorAttribute, String errorMessage, Integer maxCharacters) {
        if (textInput == null) {
            addErrorsToMap(errors, errorAttribute, errorMessage);
            return;
        }
        String normalized = Normalizer.normalize(textInput,
                Normalizer.Form.NFC);
        BreakIterator charIterator = BreakIterator.getCharacterInstance(Locale.getDefault());
        charIterator.setText(normalized);
        int count = 0;
        for (int pos = charIterator.first(); pos != BreakIterator.DONE; pos = charIterator.next()) {
            count++;
        }
        count--; // remove one as it's counting the end position as well.
        if (count > maxCharacters) {
            addErrorsToMap(errors, errorAttribute, errorMessage);
        }
    }
}
