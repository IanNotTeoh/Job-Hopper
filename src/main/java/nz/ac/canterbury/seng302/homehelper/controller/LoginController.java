package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.LoginInfo;
import nz.ac.canterbury.seng302.homehelper.service.LoginService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {
    Logger logger = LoggerFactory.getLogger(LoginController.class);

    private final LoginService loginService;

    @Autowired
    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }


    @GetMapping("/login")
    public String getLoginConfirmation(Model model) {
        logger.info("GET /login");
        // brings results from back end to the front end e.g. retrieve data from backend to display onf front end
        return "login.html";
    }


    @PostMapping("/login")
    public String sendLoginInfo(@RequestParam String email, @RequestParam String password, Model model) {
        logger.info("POST /login");
        // send info to backend
        return "login.html";
    }

}

