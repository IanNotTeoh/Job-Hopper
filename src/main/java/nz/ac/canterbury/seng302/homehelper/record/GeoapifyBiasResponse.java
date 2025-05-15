package nz.ac.canterbury.seng302.homehelper.record;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GeoapifyBiasResponse (
        Localisation localisation
){
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Localisation(
            double latitude,
            double longitude
    ) {}
}
