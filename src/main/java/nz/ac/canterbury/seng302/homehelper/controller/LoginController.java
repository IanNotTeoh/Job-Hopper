package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.service.LoginService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.RequestParam;


import javax.naming.AuthenticationException;

@Controller
public class LoginController {
    Logger logger = LoggerFactory.getLogger(LoginController.class);

    private final LoginService loginService;

    @Autowired
    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }


//    @GetMapping("/login")
//    public String getLoginConfirmation(@RequestParam(value = "error",
//            required = false) String error, Model model, HttpServletRequest request) {
//        logger.info("GET /login");
//        if (error != null ) {
//            HttpSession session = request.getSession(false);
//
//            if (session != null) {
//                AuthenticationException authException =
//                        (AuthenticationException) session.getAttribute("SPRING_SECURITY_LAST_EXCEPTION");
//                if (authException != null) {
//                    String errorSecurity = authException.getMessage();
//                    model.addAttribute("loginError", errorSecurity);
//                }
//
//            }
//
//
//        }
    /**This code was generated with the help of ChatGpt and**/
@GetMapping("/login")
public String getLoginConfirmation(@RequestParam(value = "error", required = false) String error,
                                   Model model,
                                   HttpServletRequest request) {

    logger.info("GET /login");

    if (error != null) {

        HttpSession session = request.getSession(false);

        if (session != null) {
            Object exception = session.getAttribute("SPRING_SECURITY_LAST_EXCEPTION");

            if (exception instanceof BadCredentialsException) {
                String errorSecurity = ((BadCredentialsException) exception).getMessage();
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

