package nz.ac.canterbury.seng302.homehelper.service;

import io.github.bucket4j.Bucket;
import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.exceptions.RateLimitExceededException;
import nz.ac.canterbury.seng302.homehelper.record.GeoapifyBiasResponse;
import nz.ac.canterbury.seng302.homehelper.record.GeoapifyResponse;
import nz.ac.canterbury.seng302.homehelper.repository.LocationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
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
    private static final String apiLocalisationUrl = "https://api.geoapify.com/v1/ipinfo";

    private final LocationRepository locationRepository;
    private final UserRepository userRepository;
    private final RestTemplate restTemplate;
    private final Bucket rateLimiter;
    private final RenovationRepository renovationRepository;
    Logger logger = LoggerFactory.getLogger(LocationService.class);

    @Value("${GEOAPIFY_KEY}")
    private String apiKey;

    @Autowired
    public LocationService(LocationRepository locationRepository, RestTemplate restTemplate, Bucket rateLimiter, UserRepository userRepository, RenovationRepository renovationRepository) {
        this.locationRepository = locationRepository;
        this.userRepository = userRepository;
        this.restTemplate = restTemplate;
        this.rateLimiter = rateLimiter;
        this.renovationRepository = renovationRepository;
    }

    /**
     * Retrieves location suggestions from the Geoapify Autocomplete API based on the input text.
     * Applies location proximity bias to api call to ensure localised location suggestions
     *
     * @param text The partial address or location to search for.
     * @return A list of location suggestions as GeoapifyLocation objects.
     */
    public GeoapifyResponse getAutocompleteLocation(String text) {
        logger.info("Getting autocomplete location for text {}", text);
        if (!rateLimiter.tryConsume(1)) {
            throw new RateLimitExceededException("Geoapify rate limit exceeded");
        }
        GeoapifyBiasResponse.Location userBias = getUserLocationByIpAddress().location();
        String biasParam = String.format("proximity:%f,%f", userBias.longitude(), userBias.latitude());

        String url = UriComponentsBuilder
                .fromHttpUrl(apiUrl)
                .queryParam("text", text)
                .queryParam("apiKey", apiKey)
                .queryParam("bias",biasParam)
                .queryParam("format", "json")
                .build()
                .toUriString();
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
     * Updates/ creates users location in the location repository
     *
     * @param streetAddress users updated street address
     * @param suburb        users updated suburb
     * @param city          users updated city
     * @param postcode      users updated postcode
     * @param country       users updated country
     * @param id            user's id
     */
    public Location updateOrAddUserLocationById(String streetAddress, String suburb, String city, String postcode, String country, Long id) {
        UserProfile user = userRepository.findById(id).orElse(null);
        if (user != null) {
            Location potentialLocation = user.getLocation();
            if (potentialLocation == null) {
                Location location = new Location(streetAddress, suburb, city, postcode, country);
                return locationRepository.save(location);
            } else {
                potentialLocation.setStreetAddress(streetAddress);
                if (suburb != null) potentialLocation.setSuburb(suburb);
                potentialLocation.setCity(city);
                potentialLocation.setPostcode(postcode);
                potentialLocation.setCountry(country);
                return locationRepository.save(potentialLocation);
            }
        }
        return null;
    }

    /**
     * Updates/ creates renovation record location in the location repository
     *
     * @param streetAddress records updated street address
     * @param suburb        records updated suburb
     * @param city          records updated city
     * @param postcode      records updated postcode
     * @param country       records updated country
     * @param id            record's id
     */

    public Location updateOrAddRecordLocationById(String streetAddress, String suburb, String city, String postcode, String country, Long id) {
        RenovationRecord record = renovationRepository.findById(id).orElse(null);
        if (record != null) {
            Location potentialLocation = record.getLocation();
            if (potentialLocation == null) {
                Location location = new Location(streetAddress, suburb, city, postcode, country);
                return locationRepository.save(location);
            } else {
                potentialLocation.setStreetAddress(streetAddress);
                if (suburb != null) potentialLocation.setSuburb(suburb);
                potentialLocation.setCity(city);
                potentialLocation.setPostcode(postcode);
                potentialLocation.setCountry(country);
                return locationRepository.save(potentialLocation);
            }
        }
        return null;
    }

    /**
     * Retrieves the user's geographical location using their IP address via the Geoapify IP localisation API.
     * This is typically used to provide a proximity bias when suggesting locations.
     * This method enforces a rate limiter to prevent overuse of the API.
     *
     * @return A {@link GeoapifyBiasResponse} object containing location information based on IP.
     * @throws RateLimitExceededException if the rate limit is exceeded.
     */
    private GeoapifyBiasResponse getUserLocationByIpAddress() {
        logger.info("Getting user bias location");
        if (!rateLimiter.tryConsume(1)) {
            throw new RateLimitExceededException("Geoapify rate limit exceeded");
        }
        String url = UriComponentsBuilder
                .fromHttpUrl(apiLocalisationUrl)
                .queryParam("apiKey", apiKey)
                .build()
                .toUriString();
        logger.info("Getting localisation location using url {}", url);
        ResponseEntity<GeoapifyBiasResponse> ipResponse = restTemplate.getForEntity(url, GeoapifyBiasResponse.class);
        return ipResponse.getBody();
    }
}