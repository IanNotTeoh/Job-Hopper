package nz.ac.canterbury.seng302.homehelper.record;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * This is the record class meant for the GeoAPify autocomplete response JSON object.
 * <p>
 * This was generated with the help of our glorious king, Chatgpt
 *
 * @param results list of location results
 * @param query   the query sent by the get request
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record GeoapifyResponse(
        List<Result> results,
        Query query
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Result(
            String country,
            @JsonProperty("country_code") String countryCode,
            String state,
            String county,
            String city,
            String postcode,
            String suburb,
            String street,
            @JsonProperty("iso3166_2") String isoCode,
            Datasource datasource,
            @JsonProperty("state_code") String stateCode,
            Double lon,
            Double lat,
            String housenumber,
            @JsonProperty("result_type") String resultType,
            String formatted,
            @JsonProperty("address_line1") String addressLine1,
            @JsonProperty("address_line2") String addressLine2,
            Timezone timezone,
            @JsonProperty("plus_code") String plusCode,
            Rank rank,
            @JsonProperty("place_id") String placeId,
            BBox bbox
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Datasource(
            String sourcename,
            String attribution,
            String license,
            String url
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Timezone(
            String name,
            @JsonProperty("offset_STD") String offsetStd,
            @JsonProperty("offset_STD_seconds") int offsetStdSeconds,
            @JsonProperty("offset_DST") String offsetDst,
            @JsonProperty("offset_DST_seconds") int offsetDstSeconds,
            @JsonProperty("abbreviation_STD") String abbreviationStd,
            @JsonProperty("abbreviation_DST") String abbreviationDst
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Rank(
            float confidence,
            @JsonProperty("confidence_street_level") float confidenceStreetLevel,
            @JsonProperty("confidence_building_level") float confidenceBuildingLevel,
            @JsonProperty("match_type") String matchType
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record BBox(
            double lon1,
            double lat1,
            double lon2,
            double lat2
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Query(
            String text,
            Parsed parsed
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Parsed(
            String housenumber,
            String street,
            @JsonProperty("expected_type") String expectedType
    ) {
    }
}