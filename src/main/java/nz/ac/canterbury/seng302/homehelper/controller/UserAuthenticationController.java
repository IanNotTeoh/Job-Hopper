package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.LocationService;
import nz.ac.canterbury.seng302.homehelper.service.TempUserService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Duration;
import java.util.HashMap;
import java.util.Objects;

import static nz.ac.canterbury.seng302.homehelper.utility.AddAttributes.addErrorFields;
import static nz.ac.canterbury.seng302.homehelper.utility.AddAttributes.addUserFields;
import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;

/**
 * The controller for the registration, sign up code, and login page.
 */
@Controller
public class UserAuthenticationController {
    private final TempUserService tempUserService;
    private final UserValidator userValidator;
    private final UserService userService;
    private final LocationService locationService;
    Logger logger = LoggerFactory.getLogger(UserAuthenticationController.class);

    @Autowired
    public UserAuthenticationController(TempUserService tempUserService, UserValidator userValidator, UserService userService, LocationService locationService) {
        this.tempUserService = tempUserService;
        this.userService = userService;
        this.userValidator = userValidator;
        this.locationService = locationService;

        if (!isRunningTest()) {
            createTestUser();
        }
    }


    /**
     * Checks the stack trace to see if its being run in a test environment.
     * This is so that createTestUser isn't being called during tests and breaking them.
     * Should really move it somewhere else though if this logic is needed by multiple classes
     * or if test user creation is moved elsewhere.
     * <p>
     * Note: This code was obtained from a StackOverflow thread
     *
     * @return true if in test environment.
     */
    private static boolean isRunningTest() {
        for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
            if (element.getClassName().startsWith("org.junit.") ||
                    element.getClassName().startsWith("org.springframework.boot.test.")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Gets the user registration page
     *
     * @param displayFirstName  previous first name entered into form to be displayed
     * @param displayLastName   previous last name entered into form to be displayed
     * @param displayEmail      previous email entered into form to be displayed
     * @param displayPassword   previous password entered into form to be displayed
     * @param displayRePassword previous password entered into form to be displayed
     * @param model             representation of registration fields to be used in thymeleaf
     * @return thymeleaf register page
     */
    @GetMapping("/register")
    public String getRegister(@RequestParam(name = "displayFirstName", required = false, defaultValue = "") String displayFirstName,
                              @RequestParam(name = "displayLastName", required = false, defaultValue = "") String displayLastName,
                              @RequestParam(name = "displayEmail", required = false, defaultValue = "") String displayEmail,
                              @RequestParam(name = "displayPassword", required = false, defaultValue = "") String displayPassword,
                              @RequestParam(name = "displayRePassword", required = false, defaultValue = "") String displayRePassword,
                              Model model) {
        logger.info("GET /register");
        model.addAttribute("displayFirstName", displayFirstName.trim());
        model.addAttribute("displayLastName", displayLastName.trim());
        model.addAttribute("displayEmail", displayEmail.trim());
        model.addAttribute("displayPassword", displayPassword.trim());
        model.addAttribute("displayRePassword", displayRePassword.trim());
        return "register.html";
    }

    /**
     * Posts a form with user registration information
     *
     * @param firstName  first name of user
     * @param lastName   last name of user
     * @param email      email of user
     * @param password   users password
     * @param rePassword password user re-entered
     * @param model      representation of relevant registration values set to parameters
     * @return The Thymeleaf registration page if there are validation errors;
     * otherwise, it returns the Thymeleaf sign-up confirmation page.
     */
    @PostMapping("/register")
    public String submitRegisterForm(@RequestParam(name = "firstName", required = false) String firstName,
                                     @RequestParam(name = "lastName", required = false, defaultValue = "") String lastName,
                                     @RequestParam(name = "email", required = false) String email,
                                     @RequestParam(name = "password", required = false) String password,
                                     @RequestParam(name = "rePassword", required = false) String rePassword,
                                     @RequestParam(name = "streetAddress", required = false) String streetAddress,
                                     @RequestParam(name = "suburb", required = false, defaultValue = "") String suburb,
                                     @RequestParam(name = "city", required = false) String city,
                                     @RequestParam(name = "postcode", required = false) String postcode,
                                     @RequestParam(name = "country", required = false) String country,
                                     Model model) {
        logger.info("POST /register");
        TempUser newUser = new TempUser(firstName, lastName, email,
                password);
        HashMap<String, String> errors = userValidator.validateUser(newUser, rePassword);
        if (errors.isEmpty()) {
            Location location = null;
            if (streetAddress != null && suburb != null && city != null && postcode != null && country != null) {
                location = new Location(streetAddress, suburb, city, postcode, country);
                locationService.addLocation(location);
                newUser.setLocation(location);
            }

            tempUserService.addTempUser(newUser);


            // 10 minutes is the time till registration code expiry as outlined in U6 AC2
            if (!isRunningTest()) {
                tempUserService.sendEmailRegistration(email, newUser.getUniqueCode(), Duration.ofMinutes(10));
                logger.info("SEND Email Success");
            }

            return "redirect:/sign-up-code";
        } else {
            logger.warn("Registration form submission error");
            addErrorFields(model, errors);
            if (errors.containsValue(INVALID_PASSWORD_FORMAT)) {
                password = "";
                rePassword = "";
            }
            if (errors.containsValue(PASSWORD_MISMATCH)) {
                rePassword = "";
            }
            model.addAttribute("password", password);
            model.addAttribute("rePassword", rePassword);
            addUserFields(model, firstName, lastName, email);
            return "register.html";
        }
    }

    /**
     * Gets the user registration page
     *
     * @return signUpCode register page
     */
    @GetMapping("/sign-up-code")
    public String getSignupCode() {
        logger.info("GET /sign-up-code");
        return "signUpCode";
    }

    /**
     * Posts a form with sing up code form information
     * This method accepts a user-provided code as a string, checks whether
     * it is a valid UUID, and attempts to match it with an existing user in
     * the system. If the code is missing, invalid, or not associated with
     * any user, an appropriate error message is added to the model and the
     * user is redirected back to the signup code form.
     *
     * @param signupCode         unique code send to user to its email
     * @param model              representation of relevant registration values
     *                           set to parameters
     * @param redirectAttributes special interface provided by Spring MVC
     *                           that helps you pass data during a redirect
     *                           from one controller method to another
     * @return The Thymeleaf registration page if there are validation errors;
     * otherwise, it returns the Thymeleaf sign-up confirmation page.
     */
    @PostMapping("/sign-up-code")
    public String submitCodeForm(@RequestParam(name = "uniqueCode",
            required = false) String signupCode,
                                 Model model, RedirectAttributes redirectAttributes) {
        logger.info("POST /sign-up-code");
        if (signupCode == null || signupCode.trim().isEmpty()) {
            model.addAttribute(SIGNUP_CODE_ERROR_ATTRIBUTE, INVALID_SIGNUP_CODE);
            return "signUpCode";
        }
        int uniqueCode;
        try {
            uniqueCode = Integer.parseInt(signupCode.trim());
        } catch (IllegalArgumentException e) {
            model.addAttribute(SIGNUP_CODE_ERROR_ATTRIBUTE, INVALID_SIGNUP_CODE);
            return "signUpCode";
        }
        TempUser tempUser = tempUserService.getTempUserByUniqueCode(uniqueCode);
        if (tempUser == null) {
            model.addAttribute(SIGNUP_CODE_ERROR_ATTRIBUTE, INVALID_SIGNUP_CODE);
            return "signUpCode";
        }
        tempUserService.authenticateTestUserByUniqueCode(tempUser.getUniqueCode());

        redirectAttributes.addAttribute("userJustRegister", "true");
        return "redirect:/login";
    }

    /**
     * This function was generated with the help of ChatGPT.
     * <br><br>
     * This method handles the GET request for the login page (/login).
     * If an authentication error occurs (such as incorrect credentials),
     * it will prevent the user from proceeding and display the error message
     * on the same login page (login.html). This method is invoked both
     * when the user explicitly navigates to the login page or when they
     * attempt to log in from another page.
     * <br><br>
     * If a Spring Security authentication error is detected, it will capture
     * the specific error (such as {@link BadCredentialsException}) and provide a
     * user-friendly error message. If the error is unknown, a generic "Invalid credentials"
     * message will be shown.
     * <br><br>
     * This method ensures the login page handles errors gracefully and offers
     * feedback to the user on authentication issues.
     *
     * @param error            The error query parameter (if any) indicating a failed login attempt.
     *                         If no error is present, this will be null.
     * @param model            model representation of registration fields to be used in thymeleaf
     * @param request          The HttpServletRequest object that provides access to the session and other request details.
     * @param userJustRegister Message passed from the signupCode controller
     *                         as a query parameter; used to show a success
     *                         message after registration when redirected
     *                         to the login page.
     * @return login page on success
     */
    @GetMapping("/login")
    public String getLoginConfirmation(@RequestParam(name = "userJustRegister", required = false) String userJustRegister,
                                       @RequestParam(value = "error", required = false) String error,
                                       @RequestParam(name = "resetPasswordLinkExpired", required = false) String resetPasswordLinkExpired,
                                       Model model,
                                       HttpServletRequest request) {
        logger.info("GET /login");
        if (Objects.equals(userJustRegister, "true")) {
            model.addAttribute(SIGNUP_CODE_SUCCESS_ATTRIBUTE, SIGNUP_CODE_SUCCESS);
        }

        if (Objects.equals(resetPasswordLinkExpired, "true")) {
            model.addAttribute(RESET_PASSWORD_EXPIRED_ATTRIBUTE, EXPIRED_PASSWORD_RESET_LINK);
        }

        if (error != null) {

            HttpSession session = request.getSession(false);

            if (session != null) {
                Object exception = session.getAttribute("SPRING_SECURITY_LAST_EXCEPTION");

                if (exception instanceof BadCredentialsException) {
                    String errorSecurity = ((BadCredentialsException) exception).getMessage();
                    if (errorSecurity.equals(USER_NOT_REGISTERED)) {
                        return "redirect:/sign-up-code";
                    }
                    if (errorSecurity.equals(INVALID_EMAIL_FORMAT)) {
                        model.addAttribute(EMAIL_ERROR_ATTRIBUTE, errorSecurity);
                    }
                    if (errorSecurity.equals(INVALID_LOGIN_CREDENTIALS)) {
                        model.addAttribute(LOGIN_ERROR_ATTRIBUTE, errorSecurity);
                    }
                    logger.warn("Login failed: " + errorSecurity);
                } else {
                    logger.warn("Login failed: Unknown authentication error");
                    model.addAttribute(LOGIN_ERROR_ATTRIBUTE, INVALID_CREDENTIALS);
                }
                String email = (String) session.getAttribute("email");
                model.addAttribute("email", email);
            }
        }
        return "login.html";
    }

    /**
     * Method registers the following default users, for testing purposes
     */
    private void createTestUser() {
        UserProfile newUser = new UserProfile("Mr Test", "Smith", "testemail@gmail.com", "1234Test!");
        UserProfile homeHelperUser = new UserProfile("HomeHelper", "", "homehelper942@gmail.com", "HomeHelper123!");
        UserProfile john = new UserProfile("John", "", "john@example.com", "P4$$word");
        UserProfile jane = new UserProfile("Jane", "", "jane@example.com", "P4$$word");

        homeHelperUser.grantAuthority("ROLE_USER");
        newUser.grantAuthority("ROLE_USER");
        john.grantAuthority("ROLE_USER");
        jane.grantAuthority("ROLE_USER");

        this.userService.addUser(homeHelperUser);
        this.userService.addUser(john);
        this.userService.addUser(jane);
        this.userService.addUser(newUser);
    }
}