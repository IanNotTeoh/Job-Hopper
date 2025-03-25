package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.TempUserService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.thymeleaf.TemplateEngine;

import java.util.Optional;
import java.util.UUID;

/**
 * The controller for the SignupCode page.
 */
@Controller
public class SignupCodeController {
    private final Logger logger = LoggerFactory.getLogger(SignupCodeController.class);

    private final UserService userService;

    private final TempUserService tempUserService;

    @Autowired
    public SignupCodeController(UserService userService, TempUserService tempUserService) {
        this.userService = userService;
        this.tempUserService = tempUserService;
    }

    /**
     * Gets the user registration page
     *
     * @return signUpCode register page
     */
    @GetMapping("/signupcode")
    public String getSignupCode() {
        logger.info("GET /signupcode");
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
     * @param uniqueCode         unique code send to user to its email
     * @param errorMessage       any relevant error messages
     * @param model              representation of relevant registration values
     *                           set to parameters
     * @param redirectAttributes special interface provided by Spring MVC
     *                           that helps you pass data during a redirect
     *                           from one controller method to another
     * @return The Thymeleaf registration page if there are validation errors;
     * otherwise, it returns the Thymeleaf sign-up confirmation page.
     */
    @PostMapping("/signupcode")
    public String submitForm(@RequestParam(name = "uniqueCode",
                                     required = false) String uniqueCode,
                             @RequestParam(name = "errorMessage", required = false) String errorMessage,
                             Model model, RedirectAttributes redirectAttributes) {
        logger.info("POST /signupcode");
        if (uniqueCode == null || uniqueCode.trim().isEmpty()) {
            model.addAttribute("errorMessage", "Signup code invalid");
            return "signUpCode";
        }
        UUID uuidCode;
        try {
            uuidCode = UUID.fromString(uniqueCode.trim());
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", "Signup code invalid");
            return "signUpCode";
        }
        TempUser tempUser = tempUserService.getUserByUniqueCode(uuidCode);
        if (tempUser == null) {
            model.addAttribute("errorMessage", "Signup code invalid");
            return "signUpCode";
        }
        tempUserService.deleteTempUserByUUID(tempUser.getUniqueCode());

        String message = "Your account has been " +
                "activated, please log in";

        redirectAttributes.addAttribute("userJustRegister", message);
        return "redirect:/login";

    }
}
