package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.LocationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LocationService {
    private final LocationRepository locationRepository;
    private final UserRepository userRepository;

    @Autowired
    public LocationService(LocationRepository locationRepository, UserRepository userRepository) {
        this.locationRepository = locationRepository;
        this.userRepository = userRepository;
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
    public Location updateOrAddLocationById(String streetAddress, String suburb, String city, String postcode, String country, Long id) {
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
}