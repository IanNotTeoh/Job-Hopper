package nz.ac.canterbury.seng302.homehelper.utility;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import org.springframework.ui.Model;

import java.util.List;
import java.util.Map;

public class AddAttributes {

    /**
     * Sets the firstName, lastName, email, location, and error message fields of the model
     *
     * @param firstName     the first name
     * @param lastName      the entered last name
     * @param email         the entered email
     * @param model         representation of relevant registration values set to parameters
     * @param e             the error message to display
     * @param streetAddress the entered street address
     * @param suburb        the entered suburb
     * @param city          the entered city
     * @param postcode      the entered postcode
     * @param country       the entered country
     */
    public static void addUserFields(Model model, String firstName, String lastName, String email, String streetAddress, String suburb, String city, String postcode, String country, IllegalArgumentException e) {
        model.addAttribute("firstName", firstName);
        model.addAttribute("lastName", lastName);
        model.addAttribute("email", email);
        model.addAttribute("streetAddress", streetAddress);
        model.addAttribute("suburb", suburb);
        model.addAttribute("city", city);
        model.addAttribute("postcode", postcode);
        model.addAttribute("country", country);
        if (e != null) {
            model.addAttribute("errorMessage", "Invalid input: " + e.getMessage());
        }
    }

    /**
     * Sets the firstName, lastName, email and location fields of the model
     *
     * @param model         the model to set the fields to
     * @param firstName     first name of user
     * @param lastName      last name of user
     * @param email         email of user
     * @param streetAddress users street address
     * @param suburb        the entered suburb
     * @param city          the entered city
     * @param postcode      the entered postcode
     * @param country       the entered country
     */
    public static void addUserFields(Model model, String firstName, String lastName, String email, String streetAddress, String suburb, String city, String postcode, String country) {
        addUserFields(model, firstName, lastName, email, streetAddress, suburb, city, postcode, country, null);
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
    public static void rePopulateRenovationFormFields(Model model, Integer userId, String name, String description, List<String> rooms) {
        model.addAttribute("name", name.trim());
        model.addAttribute("description", description.trim());
        model.addAttribute("userId", userId);
        model.addAttribute("rooms", rooms);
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
        model.addAttribute("rooms", renovationRecord.getRooms());
        model.addAttribute("userId", userId);
        model.addAttribute("recordId", renovationRecord.getRenovationId());
    }

    /**
     * Populates the model with the user’s input so that form fields retain their values
     * after validation errors.
     *
     * @param model            the Spring MVC Model to which attributes are added
     * @param taskName         the name of the task entered by the user
     * @param taskDescription  the description of the task entered by the user
     * @param rooms            all rooms in the renovation
     * @param taskRooms        the list of room names selected for this task
     * @param taskRoomIndicesList the indices of selected task rooms, as names aren't unique
     * @param date             the date chosen by the user for the renovation task
     */
    public static void addTaskModelAttributes(Model model, String taskName, String taskDescription, List<String> rooms, List<String> taskRooms, List<String> taskRoomIndicesList, String date) {
        model.addAttribute("taskName", taskName);
        model.addAttribute("taskDescription", taskDescription);
        model.addAttribute("rooms", rooms);
        model.addAttribute("taskRooms", taskRooms);
        model.addAttribute("selectedRoomIndices", taskRoomIndicesList);
        model.addAttribute("taskDate", date);
    }
}