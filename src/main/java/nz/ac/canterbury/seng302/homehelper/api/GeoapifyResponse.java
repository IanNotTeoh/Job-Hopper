package nz.ac.canterbury.seng302.homehelper.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GeoapifyResponse(@JsonProperty("results") List<GeoapifyLocation> results) {
}
