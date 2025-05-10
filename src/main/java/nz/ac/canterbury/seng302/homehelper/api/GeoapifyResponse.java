package nz.ac.canterbury.seng302.homehelper.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GeoapifyResponse(@JsonProperty("results")List<GeoapifyLocation> results) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GeoapifyLocation(Country country, Postcode postcode, Suburb suburb, Address address, City city, Rank rank) {
        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Country(String country,
                              @JsonProperty("country_code") String countryCode) {

        }
        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Postcode(String postcode) {

        }
        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Suburb(String suburb) {

        }
        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Address(@JsonProperty("address_line1") String addressLine1,
                              @JsonProperty("address_line2") String addressLine2) {

        }
        @JsonIgnoreProperties(ignoreUnknown = true)
        public record City(String city) {

        }
        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Rank(float importance, int confidence,
                           @JsonProperty("confidence_city_level") int confidenceCityLevel,
                           @JsonProperty("confidence_street_level") int confidenceStreetLevel,
                           @JsonProperty("confidence_building_level") int confidenceBuildingLevel,
                           @JsonProperty("match_type") String matchType) {
        }
    }
}
