package nz.ac.canterbury.seng302.homehelper.service;

import io.github.bucket4j.Bucket;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.exceptions.RateLimitExceededException;
import nz.ac.canterbury.seng302.homehelper.record.GeoapifyBiasResponse;
import nz.ac.canterbury.seng302.homehelper.record.GeoapifyResponse;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.LocationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class LocationService {
    private static final String API_URL = "https://api.geoapify.com/v1/geocode/autocomplete";
    private static final String API_LOCALISATION_URL = "https://api.geoapify.com/v1/ipinfo";

    private final LocationRepository locationRepository;
    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final RestTemplate restTemplate;
    private final Bucket rateLimiter;
    private final RenovationRepository renovationRepository;
    Logger logger = LoggerFactory.getLogger(LocationService.class);

    @Value("${GEOAPIFY_KEY}")
    private String apiKey;

    @Autowired
    public LocationService(LocationRepository locationRepository, RestTemplate restTemplate, @Qualifier("geoapifyBucket") Bucket rateLimiter, UserRepository userRepository, JobRepository jobRepository, RenovationRepository renovationRepository) {
        this.locationRepository = locationRepository;
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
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
                .fromHttpUrl(API_URL)
                .queryParam("text", text)
                .queryParam("apiKey", apiKey)
                .queryParam("bias", biasParam)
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
        Location userLocation;
        if (user != null) {
            userLocation = user.getLocation();
        } else {
            userLocation = null;
        }
        return updateOrSaveLocation(streetAddress, suburb, city, postcode, country, user != null, userLocation);
    }

    /**
     * Creates/updates the location of a job in the location repository
     * This method is separately considered, as a job's location only contains a city and optionally a suburb
     *
     * @param suburb users updated suburb
     * @param city   users updated city
     * @param id     job's id
     */
    public Location updateOrAddJobLocationById(String suburb, String city, Long id) {
        Job job = jobRepository.findById(id).orElse(null);
        Location jobLocation;
        if (job != null) {
            jobLocation = job.getLocation();
        } else {
            jobLocation = null;
        }
        return updateOrSaveJobLocation(suburb, city, job != null, jobLocation);
    }

    /**
     * Creates an unassigned location for a job
     *
     * @param suburb string suburb street address field
     * @param city   string suburb city address field
     * @return the newly created job location
     */
    public Location createJobLocation(String suburb, String city) {
        Location location = new Location(null, suburb, city, null, null);
        return locationRepository.save(location);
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
        RenovationRecord renovationRecord = renovationRepository.findById(id).orElse(null);
        Location recordLocation;
        if (renovationRecord != null) {
            recordLocation = renovationRecord.getLocation();
        } else {
            recordLocation = null;
        }
        return updateOrSaveLocation(streetAddress, suburb, city, postcode, country, renovationRecord != null, recordLocation);
    }

    /**
     * It takes in the location fields, a boolean to see if the user/record exists or not. If so, proceed with the update
     * or creation of the location. "Location2" is the potential location from the user/record. If it nulls, it means that
     * the user/record has no location and thus this function creates a new location. If it exists and isn't null, its updated.
     *
     * @param streetAddress     string street address field
     * @param suburb            string suburb street address field
     * @param city              string suburb city address field
     * @param postcode          string post code address field
     * @param country           string country address field
     * @param recordOrUserExist boolean if the user/record exists
     * @param location2         a potentially null location of the user/record
     * @return the newly saved/updated location, null if recordOrUserExist is false.
     */
    private Location updateOrSaveLocation(String streetAddress, String suburb, String city, String postcode, String country, boolean recordOrUserExist, Location location2) {
        if (recordOrUserExist) {
            if (location2 == null) {
                Location location = new Location(streetAddress, suburb, city, postcode, country);
                return locationRepository.save(location);
            } else {
                location2.setStreetAddress(streetAddress);
                if (suburb != null) location2.setSuburb(suburb);
                location2.setCity(city);
                location2.setPostcode(postcode);
                location2.setCountry(country);
                return locationRepository.save(location2);
            }
        }
        return null;
    }

    /**
     * Similar to above, takes in input fields for the location of a job. Uses the same kind of boolean check and logic
     * as prior, adjusted for the job entity
     *
     * @param suburb    string suburb street address field
     * @param city      string suburb city address field
     * @param jobExists boolean if the user/record exists
     * @param location2 a potentially null location of the user/record
     * @return the newly saved/updated location, null if recordOrUserExist is false.
     */
    private Location updateOrSaveJobLocation(String suburb, String city, boolean jobExists, Location location2) {
        if (jobExists) {
            if (location2 == null) {
                Location location = new Location(null, suburb, city, null, null);
                return locationRepository.save(location);
            } else {
                if (suburb != null) location2.setSuburb(suburb);
                location2.setCity(city);
                return locationRepository.save(location2);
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
                .fromHttpUrl(API_LOCALISATION_URL)
                .queryParam("apiKey", apiKey)
                .build()
                .toUriString();
        ResponseEntity<GeoapifyBiasResponse> ipResponse = restTemplate.getForEntity(url, GeoapifyBiasResponse.class);
        return ipResponse.getBody();
    }
}