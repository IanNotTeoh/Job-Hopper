package nz.ac.canterbury.seng302.homehelper.validator;

import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.TempUserRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.utility.InputNormalisation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Objects;
import java.util.regex.Pattern;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;

/**
 * The class in charge of checking that the user details are valid before user service adds it to the database
 */
@Service
public class UserValidator {

    private static final String EMOJI_BLOCK = "^(?!.*[\\uD800-\\uDBFF][\\uDC00-\\uDFFF])";
    private final UserRepository userRepository;
    private final TempUserRepository tempUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserValidator(UserRepository userRepository, TempUserRepository tempUserRepository, PasswordEncoder passwordEncoder) {
        this.tempUserRepository = tempUserRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * adds errorAttribute: errorMessage entries to the hashmap of errors
     * if an entry for an errorAttribute already exist, add the new error message as a newline
     * to the entry
     *
     * @param errors         Hashmap of errors
     * @param errorAttribute the errorAttribute
     * @param errorMessage   the errorMessage to be added
     */

    private static void addErrorsToHashMap(HashMap<String, String> errors, String errorAttribute, String errorMessage) {
        if (errors.containsKey(errorAttribute)) {
            errors.put(errorAttribute, errors.get(errorAttribute) + "<br>" + errorMessage);
        } else {
            errors.put(errorAttribute, errorMessage);
        }
    }

    /**
     * checks the fields of the user according to U1 AC3, AC4, AC5, AC6, AC8
     *
     * @param user              object to persist
     * @param reEnteredPassword the re-entered password from registration form
     * @return a hashmap of errorAttribute : errorMessage. Empty if no errors
     */
    public HashMap<String, String> validateUser(TempUser user, String reEnteredPassword) {
        HashMap<String, String> errors = new HashMap<>();

        validateFirstName(user.getFirstName(), errors);
        validateLastName(user.getLastName(), errors);
        validateEmail(user.getEmail(), errors);
        validatePassword(user.getPassword(), errors);
        if (!Objects.equals(reEnteredPassword, user.getPassword())) {
            addErrorsToHashMap(errors, REPASSWORD_ERROR_ATTRIBUTE, PASSWORD_MISMATCH);
        }
        return errors;
    }

    /**
     * Used by ProfileController to validate the user's new password when updating the user password.
     *
     * @param user              The User that's updating their password
     * @param newPassword       The raw new password
     * @param retypeNewPassword The raw new password, retyped for confirmation
     * @param oldPassword       The raw old password entered by the user
     * @return a hashmap of errorAttribute : errorMessage. Empty if no errors
     */
    public HashMap<String, String> validateNewPassword(UserProfile user, String newPassword, String retypeNewPassword, String oldPassword) {
        HashMap<String, String> errors = new HashMap<>();
        validatePassword(newPassword, errors);
        validatePasswordUnique(newPassword, user, errors);
        confirmationPassword(newPassword, retypeNewPassword, errors);
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            addErrorsToHashMap(errors, OLD_PASSWORD_ERROR_ATTRIBUTE, OLD_PASSWORD_INCORRECT);
        }
        return errors;
    }

    /**
     * checks to see if email fits U1 AC6 and AC5. If so add the error message to the
     * list of errors
     * Doesn't matter if the email exists or not.
     *
     * @param email  string email
     * @param errors HashMap<String, String> of error messages
     */
    public void validateEmailGeneric(String email, HashMap<String, String> errors) {
        if (!isValidEmail(email)) {
            addErrorsToHashMap(errors, EMAIL_ERROR_ATTRIBUTE, INVALID_EMAIL_FORMAT);
        }
        if (email.length() > 320) {
            addErrorsToHashMap(errors, EMAIL_ERROR_ATTRIBUTE, INVALID_EMAIL_LENGTH);
        }
    }

    /**
     * checks to see if email fits U1 AC6 and AC5. If so add the error message to the
     * list of errors
     *
     * @param email  string email
     * @param errors hash map of error messages
     */
    public void validateEmail(String email, HashMap<String, String> errors) {
        if (!isValidEmail(email)) {
            addErrorsToHashMap(errors, EMAIL_ERROR_ATTRIBUTE, INVALID_EMAIL_FORMAT);
        }
        if (this.userRepository.findByEmail(email).isPresent() || this.tempUserRepository.findByEmail(email).isPresent()) {
            addErrorsToHashMap(errors, EMAIL_ERROR_ATTRIBUTE, PREEXISTING_EMAIL);
        }
        if (email.length() > 320) {
            addErrorsToHashMap(errors, EMAIL_ERROR_ATTRIBUTE, INVALID_EMAIL_LENGTH);
        }
    }

    /**
     * checks to see if email fits U1 AC6 and AC5. If so add the error message to the
     * list of errors. This is used by the edit profile form to check if there is any change in
     * the email. If the email is changed, check to see if the new one is already in use
     *
     * @param newEmail     string new email
     * @param errors       HashMap<String, String> of error messages
     * @param currentEmail the current email of the logged in user
     */
    public void validateEmail(String newEmail, HashMap<String, String> errors, String currentEmail) {
        if (!isValidEmail(newEmail)) {
            addErrorsToHashMap(errors, EMAIL_ERROR_ATTRIBUTE, INVALID_EMAIL_FORMAT);
        }
        if (!Objects.equals(newEmail, currentEmail) && (this.userRepository.findByEmail(newEmail).isPresent() ||
            this.tempUserRepository.findByEmail(newEmail).isPresent())) {
            addErrorsToHashMap(errors, EMAIL_ERROR_ATTRIBUTE, PREEXISTING_EMAIL);
        }
        if (newEmail.length() > 320) {
            addErrorsToHashMap(errors, EMAIL_ERROR_ATTRIBUTE, INVALID_EMAIL_LENGTH);
        }
    }

    /**
     * Checks to see if unencrypted password is at least 8 characters long, has at least one uppercase, lowercase,
     * number and special character. Else add the error message to the list of error messages.
     * <br><br>
     * Note: This Regex was generated by ChatGPT
     *
     * @param password unencrypted password
     * @param errors   hashmap of error messages
     */
    public void validatePassword(String password, HashMap<String, String> errors) {
        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+={}\\[\\]|\\\\:;'\"<>,.?/-]).{8,}$";
        if (!Pattern.compile(regex).matcher(password).matches()) {
            addErrorsToHashMap(errors, PASSWORD_ERROR_ATTRIBUTE, INVALID_PASSWORD_FORMAT);
        }
        InputNormalisation.checkTextLengthLimit(password, errors, PASSWORD_ERROR_ATTRIBUTE, INVALID_PASSWORD_LENGTH, 128);
    }

    /**
     * Checks to see if the unencrypted password contains any of the user's first name, last name,
     * or email (excluding the email's domain) strings in full. If so, adds an error message to
     * errors specifying such.
     *
     * @param password Unencrypted password
     * @param user     user profile with which to check the other fields
     * @param errors   HashMap<String, String> of error messages
     */
    public void validatePasswordUnique(String password, UserProfile user, HashMap<String, String> errors) {
        if (password != null && user != null) {
            String statedPassword = password.toLowerCase();
            String userFirstName = user.getFirstName().toLowerCase();
            String userLastName = user.getLastName().toLowerCase();
            String userEmail = user.getEmail().split("@")[0].toLowerCase();
            if (!userLastName.isEmpty()) {
                if (statedPassword.contains(userLastName)) {
                    addErrorsToHashMap(errors, PASSWORD_ERROR_ATTRIBUTE, PASSWORD_CONTAINS_PERSONAL_INFO);
                    return;
                }
            }
            if (statedPassword.contains(userFirstName) || statedPassword.contains(userEmail)) {
                addErrorsToHashMap(errors, PASSWORD_ERROR_ATTRIBUTE, PASSWORD_CONTAINS_PERSONAL_INFO);
            }
        }
    }

    /**
     * Checks to see if unencrypted new password is identical to the users old password
     * <br><br>
     *
     * @param newPassword       unencrypted password
     * @param newPasswordRetype unencrypted password
     * @param errors            HashMap<String, String> of error messages
     */
    public void confirmationPassword(String newPassword, String newPasswordRetype, HashMap<String, String> errors) {
        if (!Objects.equals(newPassword, newPasswordRetype)) {
            addErrorsToHashMap(errors, REPASSWORD_ERROR_ATTRIBUTE, NEW_PASSWORD_MISMATCH);
        }
    }

    /**
     * checks to see that last name satisfies U1 AC3 and AC4. Add the error message to the list of error messages
     * otherwise.
     *
     * @param lastName the string last name
     * @param errors   the hashmap of error messages
     */
    public void validateLastName(String lastName, HashMap<String, String> errors) {
        if (!lastName.isEmpty()) {
            if (!isValidCharacterName(lastName)) {
                addErrorsToHashMap(errors, LASTNAME_ERROR_ATTRIBUTE, INVALID_LASTNAME_FORMAT);
            }
            InputNormalisation.checkTextLengthLimit(lastName, errors, LASTNAME_ERROR_ATTRIBUTE, INVALID_LASTNAME_LENGTH, 80);
        }
    }

    /**
     * checks to see that first name satisfies U1 AC3 and AC4. Add the error message to the list of error messages
     * otherwise.
     *
     * @param firstName the string first name
     * @param errors    the hashmap of error attribute: error messages
     */
    public void validateFirstName(String firstName, HashMap<String, String> errors) {
        if (firstName == null || firstName.trim().isEmpty()) {
            addErrorsToHashMap(errors, FIRSTNAME_ERROR_ATTRIBUTE, FIRSTNAME_EMPTY);
        }
        if (!isValidCharacterName(firstName)) {
            addErrorsToHashMap(errors, FIRSTNAME_ERROR_ATTRIBUTE, INVALID_FIRSTNAME_FORMAT);
        }
        InputNormalisation.checkTextLengthLimit(firstName, errors, FIRSTNAME_ERROR_ATTRIBUTE, INVALID_FIRSTNAME_LENGTH, 40);
    }

    /**
     * Checks and validates the input email via regex.
     * Note: This regex expression was obtained from regex101: <a href="https://emailregex.com/">...</a>
     *
     * @param email the string email
     * @return true if email matches the regex
     */
    public boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        String regexPattern = "^(?:[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*|\"(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21\\x23-\\x5b\\x5d-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])*\")@(?:(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[a-z0-9](?:[a-z0-9-]*[a-z0-9])?|\\[(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?|[a-z0-9-]*[a-z0-9]:(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21-\\x5a\\x53-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])+)\\])$";
        return Pattern.compile(regexPattern).matcher(email).matches() && email.length() <= 320;
    }

    /**
     * Checks the input name to see that it contains no special characters except
     * for spaces, hyphens and apostrophes.
     * <br><br>
     * Note: This regex expression was obtained from regex101 and modified with Chatgpt
     *
     * @param name the input string name
     * @return true if name matches the regex
     */
    private boolean isValidCharacterName(String name) {
        String regexPattern = "^[\\p{L}\\p{M}\\p{Lo}\\s'\\-་་།]+$";
        return Pattern.compile(regexPattern).matcher(name).matches();
    }
}