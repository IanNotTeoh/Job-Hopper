package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

/**
 * The location class entity for storing user and record's location. Referenced by the
 * location's unique id.
 */
@Entity
@Table(name = "locations")
public class Location {

    /**
     * Used to uniquely identify a location. Locations may have the same value, but a different
     * id means it belongs to different records/users.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "location_id", nullable = false)
    private Long id;

    @Column
    private String streetAddress;

    private String suburb;

    @Column
    private String city;

    @Column
    private String postcode;

    @Column
    private String country;

    // No-arg constructor (required by JPA)
    public Location() {
    }

    public Location(String streetAddress, String suburb, String city, String postcode, String country) {
        this.streetAddress = streetAddress;
        if (suburb.trim().isEmpty()) {
            this.suburb = null;
        } else {
            this.suburb = suburb;
        }
        this.city = city;
        this.postcode = postcode;
        this.country = country;
    }

    /**
     * Shorter constructor for the purposes of making job posting locations
     */
    public Location(String suburb, String city) {
        this.suburb = suburb;
        this.city = city;
        this.postcode = null;
        this.country = null;
        this.streetAddress = null;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStreetAddress() {
        return streetAddress;
    }

    public void setStreetAddress(String streetAddress) {
        this.streetAddress = streetAddress;
    }

    public String getSuburb() {
        return suburb;
    }

    public void setSuburb(String suburb) {
        this.suburb = suburb;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPostcode() {
        return postcode;
    }

    public void setPostcode(String postcode) {
        this.postcode = postcode;
    }

    public String getCountry() {
        return String.format(country);
    }

    public void setCountry(String country) {
        this.country = country;
    }

    @Override
    public String toString() {
        String formattedSuburb = (suburb != null && !suburb.isBlank()) ? suburb + ", " : "";
        return String.format("%s, %s%s, %s, %s", streetAddress, formattedSuburb, city, postcode, country);
    }
}
