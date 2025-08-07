package nz.ac.canterbury.seng302.homehelper.controller;

import org.springframework.web.bind.annotation.GetMapping;

@org.springframework.stereotype.Controller
public class GamblingController {

    @GetMapping("/jackpot")
    public String getMainPage() {
        return "jackpot";
    }
}
