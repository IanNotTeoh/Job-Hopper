package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.api.GeoapifyResponse;
import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.repository.LocationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;


@Service
public class LocationService {
    private static final String apiUrl = "https://api.geoapify.com/v1/geocode/autocomplete";
    private final LocationRepository locationRepository;
    private final RestTemplate restTemplate;
    Logger logger = LoggerFactory.getLogger(LocationService.class);

    @Value("${GEOAPIFY_KEY}")
    private String apiKey;

    @Autowired
    public LocationService(LocationRepository locationRepository, RestTemplate restTemplate) {
        this.locationRepository = locationRepository;
        this.restTemplate = restTemplate;
    }

    /**
     * Retrieves location suggestions from the Geoapify Autocomplete API based on the input text.
     *
     * @param text The partial address or location to search for.
     * @return A list of location suggestions as GeoapifyLocation objects.
     */
    public GeoapifyResponse getAutocompleteLocation(String text) {
        logger.info("Getting autocomplete location for text {}", text);
        String url = UriComponentsBuilder
                .fromHttpUrl(apiUrl)
                .queryParam("text", text)
                .queryParam("apiKey", apiKey)
                .build()
                .encode()
                .toUriString();
        logger.info("URL GET REQ: {}", url);
        logger.info("raw response: {}", restTemplate.getForEntity(url, String.class).getBody());
        ResponseEntity<GeoapifyResponse> response = restTemplate.exchange(url, HttpMethod.GET, null, GeoapifyResponse.class);
        return response.getBody();
    }

    /**
     * Adds the location to the database
     *
     * @param location the location to be added
     * @return the location object
     */
    public Location addLocation(Location location) {
        return locationRepository.save(location);
    }

    /**
     * deletes the location by id
     *
     * @param locationId id of the location to be deleted
     */
    public void deleteLocationByLocationId(Long locationId) {
        locationRepository.deleteById(locationId);
    }

    /**
     * Gets the location by id, else returns null
     *
     * @param id id of the location
     * @return location matching the given id
     */
    public Location getLocationById(Long id) {
        return locationRepository.findById(id).orElse(null);
    }

    /**
     * Updates users location in the location repository
     *
     * @param streetAddress users updated street address
     * @param suburb        users updated suburb
     * @param city          users updated city
     * @param postcode      users updated postcode
     * @param country       users updated country
     * @param id            users id
     */
    public void updateLocationById(String streetAddress, String suburb, String city, String postcode, String country, Long id) {
        Location location = getLocationById(id);
        location.setStreetAddress(streetAddress);
        if (suburb != null) location.setSuburb(suburb);
        location.setCity(city);
        location.setPostcode(postcode);
        location.setCountry(country);

        locationRepository.save(location);
    }
}
