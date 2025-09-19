package nz.ac.canterbury.seng302.homehelper.utility;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.List;

/**This class was developed with teh help of AI
 * JPA converter for persisting {@code List<Integer>} as JSON text.
 * <p>
 * Preserves {@code null} elements so unrevealed tiles can be stored and restored.
 * </p>
 **/
@Converter
public class RevealedTilesConverter implements AttributeConverter<List<Integer>, String> {
    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Converts a list of integers (with possible null elements) to JSON for storage.
     */
    @Override
    public String convertToDatabaseColumn(List<Integer> attribute) {
        try {
            return mapper.writeValueAsString(attribute);
        } catch (Exception e) {
            throw new IllegalStateException("Could not convert list to JSON", e);
        }
    }

    /**
     * Converts stored JSON back into a list of integers (preserving null elements).
     */
    @Override
    public List<Integer> convertToEntityAttribute(String dbData) {
        try {
            return mapper.readValue(dbData, new TypeReference<List<Integer>>() {});
        } catch (Exception e) {
            throw new IllegalStateException("Could not convert JSON to list", e);
        }
    }
}