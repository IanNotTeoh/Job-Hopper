package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * The controller for the SignupCode page.
 */
@Controller
public class SignupCodeController {
    private final Logger logger = LoggerFactory.getLogger(SignupCodeController.class);

    private final UserService userService;
    private final AuthenticationManager authenticationManager;

    @Autowired
    public SignupCodeController(UserService userService, AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Gets the user registration page
     *
     * @return signUpCode register page
     */
    @GetMapping("/signupCode")
    public String getSignupCode() {
        logger.info("GET /signupCode");
        return "signUpCode";
    }
}
