package nz.ac.canterbury.seng302.homehelper.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class GamblingController {

    @GetMapping("/jackpot")
    public String getMainPage() {
        return "jackpot";
    }
}
