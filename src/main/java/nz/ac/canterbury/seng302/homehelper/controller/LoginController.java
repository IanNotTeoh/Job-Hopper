package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Objects;

/**
 * This is the controller class for the login form.
 */
@Controller
public class LoginController {
    Logger logger = LoggerFactory.getLogger(LoginController.class);
    UserService userService;

    @Autowired
    public LoginController(UserService userService) {
        this.userService = userService;
        if (!isRunningTest()) {
            createTestUser(userService);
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
     * Method registers the following default users, for testing purposes
     *
     * @param userService used to save the new user to repository
     */
    private static void createTestUser(UserService userService) {
        UserProfile newUser = new UserProfile("Mr Test", "Smith", "testemail@gmail.com", "1234Test!");
        UserProfile homeHelperUser = new UserProfile("HomeHelper", "", "homehelper942@gmail.com", "HomeHelper123!");
        UserProfile john = new UserProfile("John", "", "john@example.com", "P4$$word");
        UserProfile jane = new UserProfile("Jane", "", "jane@example.com", "P4$$word");

        homeHelperUser.grantAuthority("ROLE_USER");
        newUser.grantAuthority("ROLE_USER");
        john.grantAuthority("ROLE_USER");
        jane.grantAuthority("ROLE_USER");

        userService.addUser(homeHelperUser);
        userService.addUser(john);
        userService.addUser(jane);
        userService.addUser(newUser);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .formLogin(form -> form
                        .loginPage("/login")
                        .failureHandler((request, response, exception) -> {
                            String email = request.getParameter("email");
                            request.getSession().setAttribute("email", email);
                            request.getSession().setAttribute("SPRING_SECURITY_LAST_EXCEPTION", exception);
                            response.sendRedirect("/login?error=true");
                        })
                )
                // other config...
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().authenticated()
                );

        return http.build();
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
            String message = "Your account has been " +
                    "activated, please log in";
            model.addAttribute("signUpCodeSuccess", message);
        }

        if (Objects.equals(resetPasswordLinkExpired, "true")) {
            model.addAttribute("resetPasswordLinkExpired", "Reset password link has expired");
        }

        if (error != null) {

            HttpSession session = request.getSession(false);

            if (session != null) {
                Object exception = session.getAttribute("SPRING_SECURITY_LAST_EXCEPTION");

                if (exception instanceof BadCredentialsException) {
                    String errorSecurity = ((BadCredentialsException) exception).getMessage();
                    if (errorSecurity.equals("User not registered, please try again")) {
                        return "redirect:/sign-up-code";
                    }
                    model.addAttribute("loginError", errorSecurity);
                    logger.warn("Login failed: " + errorSecurity);
                } else {
                    logger.warn("Login failed: Unknown authentication error");
                    model.addAttribute("loginError", "Invalid credentials.");
                }
                String email = (String) session.getAttribute("email");
                model.addAttribute("email", email);
            }
        }
        return "login.html";
    }

}