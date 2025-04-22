package nz.ac.canterbury.seng302.homehelper.controller;


import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.service.SendEmailService;
import nz.ac.canterbury.seng302.homehelper.service.TempUserService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.UserValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Duration;

/**
 * The controller for the registration page. Calls {@link UserService} to handle the error checking
 * for the registration fields
 */
@Controller
public class RegisterController {
    private final TempUserService tempUserService;
    private final UserValidator userValidator;
    private final SendEmailService sendEmailService;
    Logger logger = LoggerFactory.getLogger(RegisterController.class);

    @Autowired
    public RegisterController(TempUserService tempUserService, UserValidator userValidator, SendEmailService sendEmailService) {
        this.tempUserService = tempUserService;
        this.sendEmailService = sendEmailService;
        this.userValidator = userValidator;
    }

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
    public String submitForm(@RequestParam(name = "firstName", required = false) String firstName,
                             @RequestParam(name = "lastName", required = false, defaultValue = "") String lastName,
                             @RequestParam(name = "email", required = false) String email,
                             @RequestParam(name = "password", required = false) String password,
                             @RequestParam(name = "rePassword", required = false) String rePassword,
                             Model model, HttpServletRequest request) {
        logger.info("POST /register");
        try {
            TempUser newUser = new TempUser(firstName, lastName, email,
                    password);
            userValidator.validateUser(newUser, rePassword);

            tempUserService.addTempUser(newUser);

            String messageContent = "Thank you for registering with Home Helper!\n\nHere is your confirmation code:\n" + newUser.getUniqueCode() + "\n\n if you didn’t register, ignore this email, and your account will be deleted in 10 minutes.";
            // 10 minutes is the time till registration code expiry as outlined in U6 AC2
            if (!isRunningTest()) {
                tempUserService.sendEmailRegistration(email, "Home Helper Registration confirmation code", messageContent, newUser.getUniqueCode(), Duration.ofMinutes(10));
                logger.info("SEND Email Success");
            }

            return "redirect:/sign-up-code";
        } catch (IllegalArgumentException e) {
            logger.warn("Form submission error: " + e.getMessage());
            model.addAttribute("errorMessage", "Invalid input: " + e.getMessage());

            Object errorAttr = model.getAttribute("errorMessage");
            if (errorAttr instanceof String errorMessage) {
                if (errorMessage.contains("Your password must be at least 8 characters long and include at least one " +
                        "uppercase letter, one lowercase letter, one number, and one special character.")) {
                    password = "";
                    rePassword = "";
                }
                if (errorMessage.contains("The new passwords do not match")) {
                    password = "";
                }
            }

            model.addAttribute("firstName", firstName);
            model.addAttribute("lastName", lastName);
            model.addAttribute("email", email);
            model.addAttribute("password", password);
            model.addAttribute("rePassword", rePassword);

            return "register.html";
        }
    }
}