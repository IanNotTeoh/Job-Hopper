package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions.utility;

import java.util.Arrays;
import java.util.List;

/**
 * public method class for step utils, particularly parsing list of strings for cucumber step defs
 */
public class StepUtils {
    /**
     * Takes in a csv and returns a list of the values
     *
     * @param csv csv string
     * @return list of values from the csv
     */
    public static List<String> parseCsv(String csv) {
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty()).toList();
    }
}
