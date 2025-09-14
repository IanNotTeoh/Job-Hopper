package nz.ac.canterbury.seng302.homehelper.unit.validator;

import nz.ac.canterbury.seng302.homehelper.validator.PurchaseValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
        purchaseValidator.validatePurchase(price, points, errors);
        assertTrue(errors.isEmpty());
    }

    @ParameterizedTest
    @MethodSource({"invalidPointsAndPrice"})
    void CheckEnoughPoints_InvalidInputs_ErrorsAdded(BigDecimal points, Integer price) {
        HashMap<String, String> errors = new HashMap<>();
        purchaseValidator.validatePurchase(price, points, errors);
        assertFalse(errors.isEmpty());
    }
}
