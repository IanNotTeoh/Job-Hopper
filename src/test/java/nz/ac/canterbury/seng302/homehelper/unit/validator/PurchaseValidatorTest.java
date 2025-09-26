package nz.ac.canterbury.seng302.homehelper.unit.validator;

import nz.ac.canterbury.seng302.homehelper.entity.Theme;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.validator.PurchaseValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.stream.Stream;

import static nz.ac.canterbury.seng302.homehelper.utility.ThemeFileNames.CARROT_THEME_FILE;
import static org.junit.jupiter.api.Assertions.*;

public class PurchaseValidatorTest {
    private PurchaseValidator purchaseValidator;

    static Stream<Arguments> validPointsAndPrice() {
        return Stream.of(
                Arguments.of(BigDecimal.valueOf(5), 3),
                Arguments.of(BigDecimal.valueOf(0), 0),
                Arguments.of(BigDecimal.valueOf(25), -3)
        );
    }

    static Stream<Arguments> invalidPointsAndPrice() {
        return Stream.of(
                Arguments.of(BigDecimal.valueOf(3), 5),
                Arguments.of(BigDecimal.valueOf(0), 2),
                Arguments.of(BigDecimal.valueOf(-3), 25)
        );
    }

    @BeforeEach
    void setUp() {
        purchaseValidator = new PurchaseValidator();
    }

    @ParameterizedTest
    @MethodSource({"validPointsAndPrice"})
    void CheckEnoughPoints_ValidInputs_NoErrorsAdded(BigDecimal points, Integer price) {
        HashMap<String, String> errors = new HashMap<>();
        purchaseValidator.validateFunds(price, points, errors);
        assertTrue(errors.isEmpty());
    }

    @ParameterizedTest
    @MethodSource({"invalidPointsAndPrice"})
    void CheckEnoughPoints_InvalidInputs_ErrorsAdded(BigDecimal points, Integer price) {
        HashMap<String, String> errors = new HashMap<>();
        purchaseValidator.validateFunds(price, points, errors);
        assertFalse(errors.isEmpty());
    }

    @Test
    void CheckForPreexistingTheme_DuplicateTheme_ErrorsAdded() {
        Theme theme = new Theme("Carrot", 100, "/images/Carrot.png", CARROT_THEME_FILE,null);

        UserProfile userProfile = new UserProfile();
        userProfile.getThemes().add(theme);

        HashMap<String, String> errors = new HashMap<>();

        purchaseValidator.validateNoDuplicateTheme(userProfile, theme, errors);

        assertFalse(errors.isEmpty());
        assertTrue(errors.containsKey("purchaseErrorMessage"));
        assertEquals("You have already purchased this item", errors.get("purchaseErrorMessage"));
    }

}
