package nz.ac.canterbury.seng302.homehelper.unit.validator;

import nz.ac.canterbury.seng302.homehelper.validator.LocationValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.HashMap;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LocationValidatorTest {
    private LocationValidator locationValidator;

    static Stream<Arguments> invalidLocations() {
        final String validStreet = "Main Street";
        final String validSuburb = "Northwood";
        final String validCity = "Christchurch";
        final String validPostcode = "8052";
        final String validCountry = "New Zealand";

        // Gemini made and looked over to make sure each is right, just more efficient as not hard at all
        return Stream.of(
                Arguments.of("!@#$%^&*()", validSuburb, validCity, validPostcode, validCountry),
                Arguments.of("Main Street,", validSuburb, validCity, validPostcode, validCountry),
                Arguments.of("High_Street", validSuburb, validCity, validPostcode, validCountry),
                Arguments.of("Park Avenue;", validSuburb, validCity, validPostcode, validCountry),
                Arguments.of("King Street []", validSuburb, validCity, validPostcode, validCountry),

                Arguments.of(validStreet, "Suburb.", validCity, validPostcode, validCountry),
                Arguments.of(validStreet, "Suburb!", validCity, validPostcode, validCountry),
                Arguments.of(validStreet, "Suburb_Ville", validCity, validPostcode, validCountry),
                Arguments.of(validStreet, "Suburb, Central", validCity, validPostcode, validCountry),

                Arguments.of(validStreet, validSuburb, "City1", validPostcode, validCountry),
                Arguments.of(validStreet, validSuburb, "City.", validPostcode, validCountry),
                Arguments.of(validStreet, validSuburb, "City!", validPostcode, validCountry),
                Arguments.of(validStreet, validSuburb, "Old_Town", validPostcode, validCountry),
                Arguments.of(validStreet, validSuburb, "Future City, CA", validPostcode, validCountry),
                Arguments.of(validStreet, validSuburb, "Los Angeles. CA", validPostcode, validCountry),

                Arguments.of(validStreet, validSuburb, validCity, "80-52", validCountry),
                Arguments.of(validStreet, validSuburb, validCity, "SW1A  1AA", validCountry),
                Arguments.of(validStreet, validSuburb, validCity, "90210!", validCountry),
                Arguments.of(validStreet, validSuburb, validCity, "WC2H.7LT", validCountry),
                Arguments.of(validStreet, validSuburb, validCity, "Apost'code", validCountry),
                Arguments.of(validStreet, validSuburb, validCity, "12 34 56", validCountry),
                Arguments.of(validStreet, validSuburb, validCity, "  8052", validCountry),

                Arguments.of(validStreet, validSuburb, validCity, validPostcode, "New_Zealand"),
                Arguments.of(validStreet, validSuburb, validCity, validPostcode, "United Kingdom."),
                Arguments.of(validStreet, validSuburb, validCity, validPostcode, "France1"),
                Arguments.of(validStreet, validSuburb, validCity, validPostcode, "Germany!"),
                Arguments.of(validStreet, validSuburb, validCity, validPostcode, "U S A"),
                Arguments.of(validStreet, validSuburb, validCity, validPostcode, "Country  Name"),
                Arguments.of(validStreet, validSuburb, validCity, validPostcode, "  Country"),

                Arguments.of("!@#$%^&*()", "Suburb.", validCity, validPostcode, validCountry),
                Arguments.of(validStreet, validSuburb, "City.", "90210!", validCountry),
                Arguments.of("High_Street", validSuburb, validCity, validPostcode, "Germany!"),
                Arguments.of("Invalid Street!", "Invalid Suburb@", "Invalid City#", "Invalid Postcode$", "Invalid Country%"),
                Arguments.of("  Street  ", "  Suburb  ", "  City  ", "  90210  ", "  Country  "),

                // Check valid field length : 94, 50, 50, 16, 57
                Arguments.of("94 characterssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssss",
                        "50charactersssssssssssssssssssssssssssssssssssssss",
                        "50charactersssssssssssssssssssssssssssssssssssssss", "16charactersssss",
                        "57characterssssssssssssssssssssssssssssssssssssssssssssss")
        );
    }

    static Stream<Arguments> invalidJobLocations() {
        final String validSuburb = "Northwood";
        final String validCity = "Christchurch";

        // Gemini made and looked over to make sure each is right, just more efficient as not hard at all
        return Stream.of(
                Arguments.of("Suburb.", validCity),
                Arguments.of("Suburb!", validCity),
                Arguments.of("Suburb_Ville", validCity),
                Arguments.of("Suburb, Central", validCity),

                Arguments.of(validSuburb, "City1"),
                Arguments.of(validSuburb, "City."),
                Arguments.of(validSuburb, "City!"),
                Arguments.of(validSuburb, "Old_Town"),
                Arguments.of(validSuburb, "Future City, CA"),
                Arguments.of(validSuburb, "Los Angeles. CA"),
                Arguments.of(validSuburb, null),

                // Check valid field length : 94, 50, 50, 16, 57
                Arguments.of(
                        "50charactersssssssssssssssssssssssssssssssssssssss",
                        "50charactersssssssssssssssssssssssssssssssssssssss")
        );
    }

    // Gemini made and looked over to make sure each is right, just more efficient as not hard at all
    static Stream<Arguments> validLocations() {
        return Stream.of(
                Arguments.of("Main Street", "Northwood", "Christchurch", "8052", "New Zealand"),
                Arguments.of("123 High Street", "St Albans", "Wellington", "SW1A 1AA", "United Kingdom"),
                Arguments.of("O'Connell Street", "O'Malley's Creek", "O'Fallon", "WC2H 7LT", "Cote d'Ivoire"),
                Arguments.of("Route 66", "Riccarton 1", "Lower Hutt", "90210", "Germany"),
                Arguments.of("Park Avenue West", "Mount Maunganui", "Palmerston North", "12345", "Timor-Leste"),
                Arguments.of("Apt. 5B", "Sector 5", "Saint Asaph", "ABC 123", "Oman"),
                Arguments.of("First.Street", "East-Side", "New-York", "1A2 B3C", "New Zealand"),
                Arguments.of("Street O'Malley's Way", "New Brighton", "San Francisco", "K1A0B1", "United Kingdom"),
                Arguments.of("t", "Merivale", "Christchurch", "8052", "Germany"),
                Arguments.of("1-2 Some Place", "Upper Hutt", "Wellington", "90210", "Cote d'Ivoire"),

                Arguments.of("Lot 7 Block C", "St Albans", "Christchurch", "SW1A 1AA", "United Kingdom"),
                Arguments.of("NumberTen Street", "Merivale", "Wellington", "WC2H 7LT", "Germany"),
                Arguments.of("One Two Three Street", "Mount Maunganui", "Palmerston North", "12345", "New Zealand"),
                Arguments.of("A-B-C Street", "Northwood", "Lower Hutt", "8052", "Timor-Leste"),
                Arguments.of("Main Street West", "East-Side", "San Francisco", "90210", "Oman"),
                Arguments.of("High Street North", "New Brighton", "Saint Asaph", "ABC 123", "Cote d'Ivoire"),
                Arguments.of("Route 1", "Sector 5", "O'Fallon", "1A2 B3C", "Germany"),
                Arguments.of("Elm Street", "Riccarton 1", "New-York", "K1A0B1", "United Kingdom"),
                Arguments.of("Oak Avenue", "Upper Hutt", "Christchurch", "8052", "New Zealand"),
                Arguments.of("Pine Lane", "Merivale", "Wellington", "SW1A 1AA", "Timor-Leste"),
                Arguments.of("Pine Lane", null, "Wellington", "SW1A 1AA", "Timor-Leste")
        );
    }

    static Stream<Arguments> validJobLocations() {
        return Stream.of(
                Arguments.of("Northwood", "Christchurch"),
                Arguments.of("O'Malley's Creek", "O'Fallon"),
                Arguments.of("Riccarton 1", "Lower Hutt"),
                Arguments.of(null, "Wellington")
        );
    }


    // Gemini made and looked over to make sure each is right, just more efficient as not hard at all
    static Stream<Arguments> validLocationsLessSuburb() {
        return Stream.of(
                Arguments.of("Main Street", "Christchurch", "8052", "New Zealand"),
                Arguments.of("123 High Street", "Wellington", "SW1A 1AA", "United Kingdom"),
                Arguments.of("O'Connell Street", "O'Fallon", "WC2H 7LT", "Cote d'Ivoire"),
                Arguments.of("Route 66", "Lower Hutt", "90210", "Germany"),
                Arguments.of("Park Avenue West", "Palmerston North", "12345", "Timor-Leste"),
                Arguments.of("Apt. 5B", "Saint Asaph", "ABC 123", "Oman"),
                Arguments.of("First.Street", "New-York", "1A2 B3C", "New Zealand"),
                Arguments.of("Street O'Malley's Way", "San Francisco", "K1A0B1", "United Kingdom"),
                Arguments.of("t", "Christchurch", "8052", "Germany"),
                Arguments.of("1-2 Some Place", "Wellington", "90210", "Cote d'Ivoire"),

                Arguments.of("Lot 7 Block C", "Christchurch", "SW1A 1AA", "United Kingdom"),
                Arguments.of("NumberTen Street", "Wellington", "WC2H 7LT", "Germany"),
                Arguments.of("One Two Three Street", "Palmerston North", "12345", "New Zealand"),
                Arguments.of("A-B-C Street", "Lower Hutt", "8052", "Timor-Leste"),
                Arguments.of("Main Street West", "San Francisco", "90210", "Oman"),
                Arguments.of("High Street North", "Saint Asaph", "ABC 123", "Cote d'Ivoire"),
                Arguments.of("Route 1", "O'Fallon", "1A2 B3C", "Germany"),
                Arguments.of("Elm Street", "New-York", "K1A0B1", "United Kingdom"),
                Arguments.of("Oak Avenue", "Christchurch", "8052", "New Zealand"),
                Arguments.of("Pine Lane", "Wellington", "SW1A 1AA", "Timor-Leste"),
                Arguments.of("Pine Lane", "Wellington", "SW1A 1AA", "Timor-Leste"),

                // Check invalid field length 1 over limits: 95, 51, 51, 17, 58
                Arguments.of("94 charactersssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssss",
                        "50characterssssssssssssssssssssssssssssssssssssssss",
                        "50characterssssssssssssssssssssssssssssssssssssssss", "16charactersssssss",
                        "57charactersssssssssssssssssssssssssssssssssssssssssssssss"),
                // Largely over limits
                Arguments.of("94 charactersssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssss",
                        "50charactersssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssss",
                        "50charactersssssssssssssssssssssssssssssssssssssssssssssssssssssssssssss", "16charactersssssssssssssssssssssssssssssssssssssssss",
                        "57charactersssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssssss")
        );
    }

    static Stream<Arguments> emptyLocations() {
        return Stream.of(
                Arguments.of(null, "valid", "valid", "valid"),
                Arguments.of("valid", null, "valid", "valid"),
                Arguments.of("valid", "valid", null, "valid"),
                Arguments.of("valid", "valid", "valid", null),
                Arguments.of(null, null, null, null)
        );
    }

    // Generated by ChatGPT, verified manually
    static Stream<Arguments> shouldCheckTestCases() {
        return Stream.of(
                Arguments.of("123 Main St", null, null, null, null, false),
                Arguments.of(null, "Suburbia", null, null, null, false),
                Arguments.of(null, null, "Christchurch", null, null, false),
                Arguments.of(null, null, null, "8023", null, false),
                Arguments.of(null, null, null, null, "New Zealand", false),
                Arguments.of("123 Main St", "Suburbia", null, null, null, false),
                Arguments.of(null, "Suburbia", "City", null, null, false),
                Arguments.of("123 Main St", "Suburbia", "City", "8023", null, false),
                Arguments.of("123 Main St", "Suburbia", "City", "8023", "New Zealand", true),
                Arguments.of(" 123 ", " Suburbia ", " City ", " 8023 ", " NZ ", true)
        );
    }

    static Stream<Arguments> shouldCheckJobTestCases() {
        return Stream.of(
                Arguments.of("Suburbia", null, false),
                Arguments.of(null, "Christchurch", false),
                Arguments.of("Suburbia", "City", false)
        );
    }

    static Stream<Arguments> shouldNotCheckTestCases() {
        return Stream.of(
                Arguments.of(null, null, null, null, null, true),
                Arguments.of("", "", "", "", "", true),
                Arguments.of("   ", "   ", "   ", "   ", "   ", true)
        );
    }

    static Stream<Arguments> shouldNotCheckJobTestCases() {
        return Stream.of(
                Arguments.of(null, null, true),
                Arguments.of("", "", true),
                Arguments.of("   ", "   ", true)
        );
    }


    @BeforeEach
    void setUp() {
        locationValidator = new LocationValidator();
    }

    @ParameterizedTest
    @MethodSource({"invalidLocations"})
    void CheckLocationAttributeFormats_InvalidInputs_ErrorsAdded(String streetName, String suburbName, String cityName, String postcode, String countryName) {
        HashMap<String, String> errors = new HashMap<>();
        locationValidator.validFormatLocation(streetName, suburbName, cityName, postcode, countryName, errors);
        assertFalse(errors.isEmpty(), "invalid names should produce validation errors: " + errors);
    }

    @ParameterizedTest
    @MethodSource({"validLocations"})
    void CheckLocationAttributeFormats_ValidInputs_NoErrorsAdded(String streetName, String suburbName, String cityName, String postcode, String countryName) {
        HashMap<String, String> errors = new HashMap<>();
        locationValidator.validFormatLocation(streetName, suburbName, cityName, postcode, countryName, errors);
        assertTrue(errors.isEmpty(), "valid names should not produce validation errors: " + errors);
    }

    @ParameterizedTest
    @MethodSource({"emptyLocations"})
    void CheckLocationAttributesNotNull_InvalidInputs_ErrorsAdded(String streetName, String cityName, String postcode, String countryName) {
        HashMap<String, String> errors = new HashMap<>();
        assertFalse(locationValidator.checkRequiredFieldsNotNull(streetName, cityName, postcode, countryName, errors));
    }

    @ParameterizedTest
    @MethodSource({"shouldCheckTestCases"})
    void CheckIfShouldCheckLocation_AtLeastOneFieldIsPresent_ShouldCheckIsTrue(String streetName, String suburb, String cityName, String postcode, String countryName) {
        assertTrue(locationValidator.shouldCheckLocation(streetName, suburb, cityName, postcode, countryName));
    }

    @ParameterizedTest
    @MethodSource({"shouldNotCheckTestCases"})
    void CheckIfShouldCheckLocation_NoFieldIsPresent_ShouldCheckIsFalse(String streetName, String suburb, String cityName, String postcode, String countryName) {
        assertFalse(locationValidator.shouldCheckLocation(streetName, suburb, cityName, postcode, countryName));
    }

    @ParameterizedTest
    @MethodSource({"invalidJobLocations"})
    void CheckJobLocationAttributeFormats_InvalidInputs_ErrorsAdded(String suburbName, String cityName) {
        HashMap<String, String> errors = new HashMap<>();
        locationValidator.validFormatJobLocation(suburbName, cityName, errors);
        assertFalse(errors.isEmpty(), "invalid names should produce validation errors: " + errors);
    }

    @ParameterizedTest
    @MethodSource({"validJobLocations"})
    void CheckJobLocationAttributeFormats_ValidInputs_NoErrorsAdded(String suburbName, String cityName) {
        HashMap<String, String> errors = new HashMap<>();
        locationValidator.validFormatJobLocation(suburbName, cityName, errors);
        assertTrue(errors.isEmpty(), "valid names should not produce validation errors: " + errors);
    }

    @ParameterizedTest
    @MethodSource({"shouldCheckJobTestCases"})
    void CheckIfShouldCheckJobLocation_AtLeastOneFieldIsPresent_ShouldCheckIsTrue(String suburb, String cityName) {
        assertTrue(locationValidator.shouldCheckJobLocation(suburb, cityName));
    }

    @ParameterizedTest
    @MethodSource({"shouldNotCheckJobTestCases"})
    void CheckIfShouldCheckJobLocation_NoFieldIsPresent_ShouldCheckIsFalse(String suburb, String cityName) {
        assertFalse(locationValidator.shouldCheckJobLocation(suburb, cityName));
    }
}

