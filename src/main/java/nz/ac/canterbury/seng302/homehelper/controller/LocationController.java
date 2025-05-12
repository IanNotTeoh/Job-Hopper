package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.record.GeoapifyResponse;
import nz.ac.canterbury.seng302.homehelper.service.LocationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LocationController {

    private final LocationService locationService;
    Logger logger = LoggerFactory.getLogger(LocationController.class);

    @Autowired
    LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    /**
     * Handles GET requests to retrieve location suggestions based on a search string.
     *
     * @param searchString The partial address or location to search for.
     * @return A list of GeoapifyLocation objects containing location suggestions.
     */
    @GetMapping("/get-locations")
    public GeoapifyResponse getLocations(@RequestParam("searchString") String searchString) {
        GeoapifyResponse locationData = locationService.getAutocompleteLocation(searchString);
        logger.info("GET/ Received location data: " + locationData.results().getFirst().addressLine1());
        return locationData;
    }
}