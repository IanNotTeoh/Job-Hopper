package nz.ac.canterbury.seng302.homehelper.utility;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import org.springframework.ui.Model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class AddAttributes {

    public static final String JOB_DATE = "jobDate";
    public static final String ROOMS = "rooms";

    /**
     * Empty constructor to prevent compiler from creating one
     */
    private AddAttributes() {

    }

    /**
     * Sets the firstName, lastName, email
     *
     * @param firstName the first name
     * @param lastName  the entered last name
     * @param email     the entered email
     * @param model     representation of relevant registration values set to parameters
     */
    public static void addUserFields(Model model, String firstName, String lastName, String email) {
        model.addAttribute("firstName", firstName);
        model.addAttribute("lastName", lastName);
        model.addAttribute("email", email);
    }

    /**
     * Sets password and retype password
     *
     * @param password   the password
     * @param rePassword the retype password
     * @param model      representation of relevant registration values set to parameters
     */
    public static void addPasswordAndRePasswordAttribute(String password, String rePassword, Model model) {
        model.addAttribute("password", password);
        model.addAttribute("rePassword", rePassword);
    }

    /**
     * @param streetAddress the street address
     * @param suburb        the suburb
     * @param city          the city
     * @param postcode      the postcode
     * @param country       the country
     * @param model         representation of relevant registration values set to parameters
     */
    public static void addLocationAttributes(String streetAddress, String suburb, String city, String postcode, String country, Model model) {
        model.addAttribute("streetAddress", streetAddress);
        model.addAttribute("suburb", suburb);
        model.addAttribute("city", city);
        model.addAttribute("postcode", postcode);
        model.addAttribute("country", country);
    }

    /**
     * Add attributes to the model for the location of a job
     *
     * @param suburb the suburb
     * @param city   the city
     * @param model  representation of relevant registration values set to parameters
     */
    public static void addJobLocationAttributes(String suburb, String city, Model model) {
        model.addAttribute("suburb", suburb);
        model.addAttribute("city", city);
    }

    /**
     * Adds the error messages to the respective error attribute fields
     *
     * @param model  the model to set the fields to
     * @param errors map of errorAttribute : errorMessage
     */
    public static void addErrorFields(Model model, Map<String, String> errors) {
        for (Map.Entry<String, String> entry : errors.entrySet()) {
            String errorAttribute = entry.getKey();
            String errorMessage = entry.getValue();
            model.addAttribute(errorAttribute, errorMessage);
        }
    }

    /**
     * Sets the error message from e, and adds user input to html to retain input fields
     *
     * @param model       (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @param userId      int user id
     * @param name        string name of the renovation record
     * @param description string description of the renovation record
     * @param rooms       List of string room names
     */
    public static void rePopulateRenovationFormFields(Model model,
                                                      Integer userId,
                                                      String name,
                                                      String description,
                                                      List<Object> rooms) {
        model.addAttribute("name", name.trim());
        model.addAttribute("description", description.trim());
        model.addAttribute("userId", userId);
        model.addAttribute(ROOMS, rooms);
    }

    /**
     * Adds renovation attributes to the given html model, for already existing renovations
     *
     * @param model            (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @param renovationRecord to display on the html page
     * @param userId           the id if the signed-in user
     */
    public static void rePopulateExistingRenovationFormFields(Model model, RenovationRecord renovationRecord, Integer userId) {
        model.addAttribute("name", renovationRecord.getName());
        model.addAttribute("description", renovationRecord.getDescription());
        model.addAttribute(ROOMS, renovationRecord.getRooms());
        model.addAttribute("userId", userId);
        model.addAttribute("recordId", renovationRecord.getRenovationId());
    }

    /**
     * Populates the model with the user’s input so that form fields retain their values
     * after validation errors.
     *
     * @param model               the Spring MVC Model to which attributes are added
     * @param jobName             the name of the job entered by the user
     * @param jobDescription      the description of the job entered by the user
     * @param allRooms            all rooms in the renovation
     * @param selectedJobRoomsIds the list of room names selected for this job
     * @param date                the date chosen by the user for the renovation job
     */
    public static void addJobModelAttributes(Model model, String jobName,
                                             String jobDescription,
                                             List<Room> allRooms, List<Long> selectedJobRoomsIds, String date) {
        model.addAttribute("jobName", jobName);
        model.addAttribute("jobDescription", jobDescription);
        model.addAttribute(ROOMS, allRooms);
        model.addAttribute("jobRoomsIds", selectedJobRoomsIds);
        if (date != null && !date.isEmpty()) {
            try {
                DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                DateTimeFormatter isoFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

                LocalDate parsedDate = LocalDate.parse(date, inputFormatter);
                String isoDate = parsedDate.format(isoFormatter);
                model.addAttribute(JOB_DATE, isoDate);
            } catch (Exception e) {
                model.addAttribute(JOB_DATE, null);
            }
        } else {
            model.addAttribute(JOB_DATE, null);
        }

    }
}