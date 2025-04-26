package nz.ac.canterbury.seng302.homehelper.utility;

import org.springframework.ui.Model;

import java.util.HashMap;
import java.util.Map;

public class AddAttributes {

    /**
     * Sets the firstName, lastName, email, and error message fields of the model
     *
     * @param firstName the first name
     * @param lastName  the entered last name
     * @param email     the entered email
     * @param model     representation of relevant registration values set to parameters
     * @param e         the error message to display
     */
    public static void addUserFields(Model model, String firstName, String lastName, String email, IllegalArgumentException e) {
        model.addAttribute("firstName", firstName);
        model.addAttribute("lastName", lastName);
        model.addAttribute("email", email);
        if (e != null) {
            model.addAttribute("errorMessage", "Invalid input: " + e.getMessage());
        }
    }

    /**
     * Sets the firstName, lastName, email fields of the model
     *
     * @param model     the model to set the fields to
     * @param firstName first name of user
     * @param lastName  last name of user
     * @param email     email of user
     */
    public static void addUserFields(Model model, String firstName, String lastName, String email) {
        addUserFields(model, firstName, lastName, email, null);
    }

    /**
     * Adds the error messages to the respective error attribute fields
     *
     * @param model  the model to set the fields to
     * @param errors hashmap of errorAttribute : errorMessage
     */
    public static void addErrorFields(Model model, HashMap<String, String> errors) {
        for (Map.Entry<String, String> entry : errors.entrySet()) {
            String errorAttribute = entry.getKey();
            String errorMessage = entry.getValue();
            model.addAttribute(errorAttribute, errorMessage);
        }
    }
}
