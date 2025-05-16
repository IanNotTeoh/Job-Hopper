package nz.ac.canterbury.seng302.homehelper.record;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * This is the record class meant for the GeoAPify Ip-based geolocation response JSON object.
 * <p>
 * This was generated with the help of our glorious king, Chatgpt
 *
 * @param city         the city information of the IP address
 * @param continent    the continent information of the IP address
 * @param country      the country information of the IP address
 * @param location     the geographical coordinates
 * @param state        the state or region
 * @param subdivisions the list of regional subdivisions
 * @param datasource   the list of data sources used
 * @param ip           the IP address queried
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record GeoapifyBiasResponse(
        City city,
        Continent continent,
        Country country,
        Location location,
        State state,
        List<Subdivision> subdivisions,
        List<Datasource> datasource,
        String ip
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record City(
            String name,
            Names names
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Continent(
            String code,
            @JsonProperty("geoname_id") int geonameId,
            Names names,
            String name
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Country(
            @JsonProperty("geoname_id") int geonameId,
            @JsonProperty("iso_code") String isoCode,
            Names names,
            String name,
            @JsonProperty("name_native") String nameNative,
            @JsonProperty("phone_code") String phoneCode,
            String capital,
            String currency,
            String flag,
            List<Language> languages
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Names(
            String en,
            String de,
            String es,
            String fa,
            String fr,
            String ja,
            String ko,
            @JsonProperty("pt-BR") String ptBr,
            String ru,
            @JsonProperty("zh-CN") String zhCn
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Language(
            @JsonProperty("iso_code") String isoCode,
            String name,
            @JsonProperty("name_native") String nameNative
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Location(
            double latitude,
            double longitude
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record State(
            String name
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Subdivision(
            Names names
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Datasource(
            String name,
            String attribution,
            String license
    ) {}
}
