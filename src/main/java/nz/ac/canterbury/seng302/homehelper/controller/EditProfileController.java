package nz.ac.canterbury.seng302.homehelper.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class EditProfileController {

    @GetMapping("/editProfile")
    public String getPage() {
        return "editProfile.html";
    }

    @PostMapping("/editProfilePost")
    public String getPageSecure() {
        return "editProfile.html";
    }
}
