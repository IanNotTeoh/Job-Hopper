package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * This is the controller class for the login form.
 */
@Controller
public class LoginController {
    Logger logger = LoggerFactory.getLogger(LoginController.class);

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
    public String getLoginConfirmation(@RequestParam(name = "userJustRegister", required = false) String userJustRegister, @RequestParam(value = "error", required = false) String error,
                                       Model model,
                                       HttpServletRequest request) {

        logger.info("GET /login");
        if (userJustRegister != null) {
            logger.info("User Just Registered: " + userJustRegister);
            model.addAttribute("signUpCodeSuccess", userJustRegister);
        }


        if (error != null) {

            HttpSession session = request.getSession(false);

            if (session != null) {
                Object exception = session.getAttribute("SPRING_SECURITY_LAST_EXCEPTION");

                if (exception instanceof BadCredentialsException) {
                    String errorSecurity = ((BadCredentialsException) exception).getMessage();
                    if (errorSecurity.equals("User not registered, please try again")) {
                        return "redirect:/signupCode";
                    }
                    model.addAttribute("loginError", errorSecurity);
                    logger.warn("Login failed: " + errorSecurity);
                } else {
                    logger.warn("Login failed: Unknown authentication error");
                    model.addAttribute("loginError", "Invalid credentials.");
                }
            }
        }
        return "login.html";
    }
}