package nz.ac.canterbury.seng302.homehelper.controller;


import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.UserService;

import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * The controller for the registration page. Calls {@link UserService} to handle the error checking
 * for the registration fields
 */
@Controller
public class RegisterController {
    Logger logger = LoggerFactory.getLogger(RegisterController.class);
    private final UserService userService;
    private final UserValidator userValidator;
    private final AuthenticationManager authenticationManager;

    @Autowired
    public RegisterController(UserService userService, AuthenticationManager authenticationManager, UserValidator userValidator) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.userValidator = userValidator;
        //if this isnt a test environment, create the test user
        //this is to prevent screwing up test (cause they expect their users to be id 1 not 2)
        if (!isRunningTest()) {
            createTestUser(userService);
        }
    }

    /**
     * Checks the stack trace to see if its being run in a test environment.
     * This is so that createTestUser isn't being called during tests and breaking them.
     * Should really move it somewhere else though if this logic is needed by multiple classes
     * or if test user creation is moved elsewhere.
     *
     * Note: This code was obtained from a StackOverflow thread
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
     * Method registers a new user, for testing purposes
     * @param userService used to save the new user to repository
     */
    private static void createTestUser(UserService userService) {
        UserProfile newUser = new UserProfile("Mr Test", "Smith", "testEmail@gmail.com", "1234Test!");
        newUser.grantAuthority("ROLE_USER");
        userService.addUser(newUser);
    }

    /**
     * Gets the user registration page
     *
     * @param displayFirstName  previous first name entered into form to be displayed
     * @param displayLastName   previous last name entered into form to be displayed
     * @param displayEmail      previous email entered into form to be displayed
     * @param displayPassword   previous password entered into form to be displayed
     * @param displayRePassword previous password entered into form to be displayed
     * @param errorMessage      A error messages containing all the different error causes seperated with a breakline
     * @param model             representation of registration fields to be used in thymeleaf
     * @return thymeleaf register page
     */
    @GetMapping("/register")
    public String getRegister(@RequestParam(name = "displayFirstName", required = false, defaultValue = "") String displayFirstName,
                              @RequestParam(name = "displayLastName", required = false, defaultValue = "") String displayLastName,
                              @RequestParam(name = "displayEmail", required = false, defaultValue = "") String displayEmail,
                              @RequestParam(name = "displayPassword", required = false, defaultValue = "") String displayPassword,
                              @RequestParam(name = "displayRePassword", required = false, defaultValue = "") String displayRePassword,
                              @RequestParam(name = "errorMessage", required = false) String errorMessage,
                              Model model) {
        logger.info("GET /register");
        model.addAttribute("displayFirstName", displayFirstName.trim());
        model.addAttribute("displayLastName", displayLastName.trim());
        model.addAttribute("displayEmail", displayEmail.trim());
        model.addAttribute("displayPassword", displayPassword.trim());
        model.addAttribute("displayRePassword", displayRePassword.trim());
        model.addAttribute("errorMessage", errorMessage); // Make sure errors persist
        return "register.html";
    }

    /**
     * Posts a form with user registration information
     *
     * @param firstName    first name of user
     * @param lastName     last name of user
     * @param email        email of user
     * @param password     users password
     * @param rePassword   password user re-entered
     * @param errorMessage any relevant error messages
     * @param model        representation of relevant registration values set to parameters
     * @return The Thymeleaf registration page if there are validation errors;
     * otherwise, it returns the Thymeleaf sign-up confirmation page.
     */
    @PostMapping("/register")
    public String submitForm(@RequestParam(name = "firstName", required = false) String firstName,
                             @RequestParam(name = "lastName", required = false, defaultValue = "") String lastName,
                             @RequestParam(name = "email", required = false) String email,
                             @RequestParam(name = "password", required = false) String password,
                             @RequestParam(name = "rePassword", required = false) String rePassword,
                             @RequestParam(name = "errorMessage", required = false) String errorMessage,
                             Model model, HttpServletRequest request) {
        logger.info("POST /register");
        try {
            UserProfile newUser = new UserProfile(firstName, lastName, email,
                    password);
            userValidator.validateUser(newUser, rePassword);
            newUser.grantAuthority("ROLE_USER");

            userService.addUser(newUser);

            Authentication key = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email,
                            password));

            SecurityContextHolder.getContext().setAuthentication(key);

            HttpSession session = request.getSession();
            //grabs the current HTTP session,if a session doesn’t exist yet, it creates one.
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    SecurityContextHolder.getContext());
            // puts the current security context (which has the logged-in user’s details) into the session.
            // store it under this exact key, if not the next request will act
            // like the user is not logged in.
            return "redirect:/signupCode";
        } catch (IllegalArgumentException e) {
            logger.warn("Form submission error: " + e.getMessage());
            model.addAttribute("firstName", firstName);
            model.addAttribute("lastName", lastName);
            model.addAttribute("email", email);
            model.addAttribute("password", password);
            model.addAttribute("rePassword", rePassword);
            model.addAttribute("errorMessage", "Invalid input: " + e.getMessage());
            return "register.html";
        }
    }
}