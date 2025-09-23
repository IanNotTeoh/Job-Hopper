package nz.ac.canterbury.seng302.homehelper.unit.util;
import nz.ac.canterbury.seng302.homehelper.utility.RevealedTilesConverter;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RevealedTilesConverterTest {

    private final RevealedTilesConverter converter = new RevealedTilesConverter();

    @Test
    void convertToDatabaseColumn_andBack_roundTrip() {
        List<Integer> original = Arrays.asList(0, 1, null, 0, 1);

        String json = converter.convertToDatabaseColumn(original);
        assertNotNull(json);
        assertTrue(json.startsWith("["), "Should be JSON array");

        List<Integer> restored = converter.convertToEntityAttribute(json);
        assertEquals(original, restored);
    }

    @Test
    void convertToDatabaseColumn_nullList_returnsJsonNulls() {
        String json = converter.convertToDatabaseColumn(null);
        assertEquals("null", json);
    }

    @Test
    void convertToEntityAttribute_invalidJson_throws() {
        assertThrows(IllegalStateException.class,
                () -> converter.convertToEntityAttribute("not valid json"));
    }

    @Test
    void listWithNulls_roundTripsThroughJson_NullAccepted() {
        List<Integer> original = Arrays.asList(0, null, 1, null, 0);

        String json = converter.convertToDatabaseColumn(original);
        assertEquals("[0,null,1,null,0]", json, "JSON should preserve null elements");

        List<Integer> restored = converter.convertToEntityAttribute(json);
        assertEquals(original, restored, "List should be restored with nulls intact");
    }
}
