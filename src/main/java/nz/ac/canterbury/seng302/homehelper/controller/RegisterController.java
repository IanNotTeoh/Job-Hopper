package nz.ac.canterbury.seng302.homehelper.controller;


import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RegisterController {
    Logger logger = LoggerFactory.getLogger(RegisterController.class);

    private final UserService userService;

    @Autowired
    public RegisterController(UserService userService ) {
        this.userService = userService;
    }

    /**
     * Gets the user registration page
     * @param displayFirstName previous first name entered into form to be displayed
     * @param displayLastName previous last name entered into form to be displayed
     * @param displayEmail previous email entered into form to be displayed
     * @param displayPassword previous password entered into form to be displayed
     * @param displayRePassword previous password entered into form to be displayed
     * @param errorMessage
     * @param model representation of registration fields to be used in thymeleaf
     * @return thymeleaf register page
     */

//    TODO: make required fields, add errors checks
    @GetMapping("/register")
    public String getRegister(@RequestParam(name="displayFirstName", required = false, defaultValue = "") String displayFirstName,
                              @RequestParam(name="displayLastName", required = false, defaultValue = "") String displayLastName,
                              @RequestParam(name="displayEmail", required = false, defaultValue = "") String displayEmail,
                              @RequestParam(name="displayPassword", required = false, defaultValue = "") String displayPassword,
                              @RequestParam(name="displayRePassword", required = false, defaultValue = "") String displayRePassword,
                              @RequestParam(name="errorMessage", required = false) String errorMessage,
                              Model model) {
        logger.info("GET /register");
        model.addAttribute("displayFirstName", displayFirstName.trim());
        model.addAttribute("displayLastName", displayLastName.trim());
        model.addAttribute("displayEmail", displayEmail.trim());
        model.addAttribute("displayPassword", displayPassword.trim());
        model.addAttribute("displayRePassword", displayRePassword.trim());
        model.addAttribute("errorMessage", errorMessage); // Make sure errors persist
        return "register";
    }

    /**
     * Posts a form with user registration information
     * @param firstName first name of user
     * @param lastName last name of user
     * @param email email of user
     * @param password users password
     * @param rePassword password user re-entered
     * @param errorMessage any relevant error messages
     * @param model representation of relevant registration values set to parameters
     * @return thymeleaf register page
     */
    @PostMapping("/register")
    public String submitForm( @RequestParam(name="firstName", required = true) String firstName,
                              @RequestParam(name="lastName", required = false, defaultValue ="") String lastName,
                              @RequestParam(name="email", required = true) String email,
                              @RequestParam(name="password", required = true) String password,
                              @RequestParam(name="rePassword", required = true) String rePassword,
                              @RequestParam(name="errorMessage", required = false) String errorMessage,
                              Model model) {
        logger.info("POST /register");
        try {
            userService.validateReEnteredPassword(password, rePassword);
            userService.addUser(new UserProfile(firstName, lastName, email, password));
            model.addAttribute("firstName", firstName);
            model.addAttribute("lastName", lastName);
            model.addAttribute("email", email);
            model.addAttribute("password", password);
            model.addAttribute("rePassword", rePassword);
            model.addAttribute("errorMessage", errorMessage);

        } catch (IllegalArgumentException e) {
            logger.warn("Form submission error: " + e.getMessage());
            model.addAttribute("firstName", firstName);
            model.addAttribute("lastName", lastName);
            model.addAttribute("email", email);
            model.addAttribute("password", password);
            model.addAttribute("rePassword", rePassword);
            model.addAttribute("errorMessage", "Invalid input: " + e.getMessage());
        }
        return "register";
    }
}
