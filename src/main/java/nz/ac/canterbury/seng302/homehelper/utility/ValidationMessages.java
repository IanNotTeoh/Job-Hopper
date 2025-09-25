package nz.ac.canterbury.seng302.homehelper.utility;

/**
 * This class stores all the constants for validation/confirmation messages.
 * This should only be used in the validator classes and sometimes in the controllers.
 */
public class ValidationMessages {
    public static final String STREET_ADDRESS_ERROR_ATTRIBUTE = "streetAddressErrorMessage";
    public static final String SUBURB_ERROR_ATTRIBUTE = "suburbErrorMessage";
    public static final String CITY_ERROR_ATTRIBUTE = "cityErrorMessage";
    public static final String POSTCODE_ERROR_ATTRIBUTE = "postcodeErrorMessage";
    public static final String COUNTRY_ERROR_ATTRIBUTE = "countryErrorMessage";
    public static final String LOGIN_ERROR_ATTRIBUTE = "loginErrorMessage";
    public static final String LASTNAME_ERROR_ATTRIBUTE = "lastNameErrorMessage";
    public static final String FIRSTNAME_ERROR_ATTRIBUTE = "firstNameErrorMessage";
    public static final String EMAIL_ERROR_ATTRIBUTE = "emailErrorMessage";
    /**
     * This is for errors relating to when user enters their old password
     */
    public static final String OLD_PASSWORD_ERROR_ATTRIBUTE = "oldPasswordErrorMessage";
    /**
     * This is for errors relating to newPassword
     */
    public static final String ERROR_DIRECTION_MESSAGE = "The requested page could not be found.";
    public static final String PASSWORD_ERROR_ATTRIBUTE = "passwordErrorMessage";
    public static final String REPASSWORD_ERROR_ATTRIBUTE = "rePasswordErrorMessage";
    public static final String FILE_ERROR_ATTRIBUTE = "fileErrorMessage";
    public static final String EDIT_JOB_GENERIC_ERROR_ATTRIBUTE = "editJobGenericErrorMessage";
    public static final String RENOVATION_ROOM_ERROR_ATTRIBUTE = "roomErrorMessage";
    public static final String RENOVATION_NAME_ERROR_ATTRIBUTE = "renovationNameErrorMessage";
    public static final String RENOVATION_DESC_ERROR_ATTRIBUTE = "renovationDescErrorMessage";
    public static final String SIGNUP_CODE_SUCCESS_ATTRIBUTE = "signUpCodeSuccess";
    public static final String SIGNUP_CODE_ERROR_ATTRIBUTE = "signUpCodeErrorMessage";
    public static final String RESET_PASSWORD_EXPIRED_ATTRIBUTE = "resetPasswordLinkExpired";
    public static final String INVALID_ROOM_NAME_FORMAT = "Renovation record room names must only include letters, numbers, spaces, dots, hyphens or apostrophes";
    public static final String INVALID_ROOM_NAME_LENGTH = "Room name cannot be longer than 55 characters";
    public static final String INVALID_LOGIN_CREDENTIALS = "The email address is unknown, or the password is invalid";
    public static final String PASSWORD_MISMATCH = "Passwords do not match";
    public static final String PREEXISTING_EMAIL = "This email address is already in use.";
    public static final String INVALID_EMAIL_LENGTH = "Email cannot be longer than 320 characters";
    public static final String OLD_PASSWORD_INCORRECT = "Your old password is incorrect";
    public static final String NEW_PASSWORD_MISMATCH = "The new passwords do not match";
    public static final String INVALID_EMAIL_FORMAT = "Email address must be in the form `jane@doe.nz`";
    public static final String INVALID_PASSWORD_FORMAT = "Your password must be at least 8 characters long and include at least one " +
            "uppercase letter, one lowercase letter, one number, and one special character.";
    public static final String INVALID_PASSWORD_LENGTH = "Password cannot be longer than 128 characters";
    public static final String PASSWORD_CONTAINS_PERSONAL_INFO = "Your password cannot contain any information from your name or email.";
    public static final String FIRSTNAME_EMPTY = "First name cannot be empty";
    public static final String INVALID_FIRSTNAME_FORMAT = "First name must only include letters, spaces, hyphens or apostrophes";
    public static final String INVALID_FIRSTNAME_LENGTH = "First name cannot be longer than 40 characters";
    public static final String INVALID_LASTNAME_FORMAT = "Last name must only include letters, spaces, hyphens or apostrophes";
    public static final String INVALID_LASTNAME_LENGTH = "Last name cannot be longer than 80 characters";
    public static final String NOT_LOGGED_IN = "User not logged in";
    public static final String INVALID_ACCESS = "Oops, you're not allowed to access this!";
    public static final String USER_NOT_FOUND = "User not found";
    public static final String INVALID_RENOVATION_NAME_FORMAT = "Renovation record name must only include letters," +
            "numbers, spaces, dots, hyphens or apostrophes";
    public static final String INVALID_RENOVATION_NAME_LENGTH = "Renovation name cannot be longer than 55 characters";
    public static final String PREEXISTING_RENOVATION_NAME = "Renovation record name already in use";
    public static final String RENOVATION_NAME_EMPTY = "Renovation name cannot be empty";
    public static final String INVALID_RENOVATION_DESCRIPTION_LENGTH = "Renovation record description must be 512 characters or less";
    public static final String RECORD_NOT_FOUND = "Renovation record does not exist";
    public static final String INVALID_JOB_DESCRIPTION_LENGTH = "Job description must be 512 characters or less";
    public static final String EMPTY_FILE = "File is empty";
    public static final String INVALID_PROFILE_IMAGE_SIZE = "Image must be less than 10MB";
    public static final String INVALID_JOB_IMAGE_SIZE = "Image must be less than 5MB";
    public static final String INVALID_IMAGE_TYPE = "Image must be of type png, jpg or svg";
    public static final String INVALID_SIGNUP_CODE = "Signup code invalid";
    public static final String SIGNUP_CODE_SUCCESS = "Your account has been activated, please log in";
    public static final String EXPIRED_PASSWORD_RESET_LINK = "Reset password link has expired";
    public static final String INVALID_CREDENTIALS = "Invalid credentials.";
    public static final String USER_NOT_REGISTERED = "User not registered, please try again";
    public static final String INVALID_DATE_FORMAT = "Date is not in valid format (DD/MM/YYYY)";
    public static final String RENOVATION_JOB_DATE_ERROR_ATTRIBUTE = "renovationJobDateErrorMessage";
    public static final String DATE_IN_PAST_ERROR = "Due date must be in the future";
    public static final String INVALID_JOB_NAME_FORMAT = "Job name cannot be empty and must only include letters, numbers, spaces, dots, hyphens or apostrophes";
    public static final String JOB_DESCRIPTION_EMPTY = "Job description cannot be empty.";
    public static final String JOB_IMAGE_COUNT_LIMIT_EXCEEDED = "You can upload a maximum of 3 images";
    public static final String JOB_NAME_ERROR_ATTRIBUTE = "jobNameErrorMessage";
    public static final String JOB_DESCRIPTION_ERROR_ATTRIBUTE = "jobDescriptionErrorMessage";
    public static final String JOB_APPLICATION_MESSAGE_ERROR = "jobApplicationMessageError";
    public static final String INVALID_JOB_NAME_LENGTH = "Job name cannot be longer than 55 characters";
    public static final String INVALID_STREET_ADDRESS_NAME = "Street address contains invalid characters.";
    public static final String INVALID_SUBURB_NAME = "Suburb contains invalid characters.";
    public static final String INVALID_CITY_NAME = "City contains invalid characters.";
    public static final String INVALID_POSTCODE_NUMBER = "Postcode contains invalid characters.";
    public static final String INVALID_COUNTRY_NAME = "Country contains invalid characters.";
    public static final String STREET_ADDRESS_EMPTY = "Street address cannot be empty.";
    public static final String CITY_EMPTY = "City cannot be empty";
    public static final String POSTCODE_EMPTY = "Postcode cannot be empty";
    public static final String COUNTRY_EMPTY = "Country cannot be empty";
    /**
     * Tag errors
     */
    public static final String NO_CHARACTERS_ERROR = "tags must contain letters";
    public static final String TAG_ERROR_ATTRIBUTE = "tagErrorMessage";
    public static final String MAX_ASSIGNED_TAGS_EXCEEDED = "Cannot add over 5 tags to a job";
    public static final String INVALID_TAG_NAME_LENGTH = "Tag name cannot be longer than 35 characters";
    public static final String CONTAINS_PROFANITY = "Tag name contains profanity.";
    /**
     * Location errors
     */
    public static final String STREET_ADDRESS_MAX_CHAR_EXCEEDED = "Street Address cannot be longer than 94 characters";
    public static final String SUBURB_MAX_CHAR_EXCEEDED = "Suburb cannot be longer than 50 characters";
    public static final String CITY_MAX_CHAR_EXCEEDED = "City cannot be longer than 50 characters";
    public static final String POSTCODE_MAX_CHAR_EXCEEDED = "Postcode cannot be longer than 16 characters";
    public static final String COUNTRY_MAX_CHAR_EXCEEDED = "Country cannot be longer than 57 characters";
    /**
     * Job errors
     */
    public static final String INVALID_POINTS_FORMAT = "Number of points contains invalid characters.";
    public static final String POINTS_OUT_OF_BOUNDS = "Number of points must be between 1 and 100 (inclusive).";
    public static final String POINTS_EMPTY_ERROR = "Number of points cannot be empty.";
    public static final String INVALID_NUM_PEOPLE_FORMAT = "Number of people must be an integer.";
    public static final String NUM_WORKERS_OUT_OF_BOUNDS = "Number of people must be between 1 and 100 (inclusive).";
    public static final String NUM_WORKERS_EMPTY_ERROR = "Number of people cannot be empty.";
    public static final String JOB_NUM_WORKERS_ERROR_ATTRIBUTE = "numWorkersErrorMessage";
    public static final String JOB_POINTS_ERROR_ATTRIBUTE = "pointsErrorMessage";
    public static final String INVALID_JOB_APPLICATION_MESSAGE_LENGTH = "Job application message must not exceed 150 characters.";
    public static final String MAX_NUM_PEOPLE_FOR_JOB_MET_ERROR = "The number of people needed for this job has been met.";
    public static final String PEOPLE_ACCEPTED_ERROR_ATTRIBUTE = "numWorkersAcceptedForJobErrorMessage";
    public static final String JOB_ALREADY_APPLIED = "You have already applied to this job";
    public static final String JOB_ALREADY_COMPLETED = "This job is already completed";
    public static final String JOB_POSTING_NEEDS_LOCATION = "This job is posted and requires a location";
    public static final String INSUFFICIENT_POINTS_ERROR = "You do not have enough points";
    /**
     * Gambling errors
     */
    public static final String WAGER_TOO_LARGE_ERROR = "Your wager must not exceed your current balance or exceed the limit of 999,999,999,999,999";
    public static final String NEED_AT_LEAST_ONE_TICKET_ERROR = "You need at least 1 ticket to play";
    public static final String INVALID_WAGER_TYPE = "Your wager must be a non-zero positive whole number";
    public static final String INVALID_SPIN_REQUEST = "Invalid Spin Request";
    public static final String INVALID_WAGER_REQUEST = "Invalid Wager Request";
    public static final String MAX_WARREN_SELECTION_REACHED = "You have reached the maximum grid numbers you can select";
    public static final String INSUFFICIENT_WARREN_SELECTION = "You must select at least 1 grid number";
    public static final String WIN_CHANCE_RANGE = "Your slider value must be in the range of 2 and 98 inclusive";

    /**
     * Purchase errors
     */
    public static final String INVALID_POINT_AMOUNT = "You do not have enough points to purchase this item";
    public static final String INVALID_DUPLICATE_PURCHASE = "You have already purchased this item";
    public static final String INVALID_PURCHASE_ATTRIBUTE = "purchaseErrorMessage";
    public static final String INVALID_TILE_INDEX = "Tile index must be between 1 and 25";

    private ValidationMessages() {
        throw new IllegalStateException("Utility class");
    }
}
