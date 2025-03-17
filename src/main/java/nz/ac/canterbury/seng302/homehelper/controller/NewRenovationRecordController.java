package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.utility.RenovationValidation;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
@RequestMapping("/renovation")
public class NewRenovationRecordController {

    private final RenovationService renovationService;
    private RenovationValidation renovationValidation;
    Logger logger = LoggerFactory.getLogger(NewRenovationRecordController.class);
    private final UserService userService;
    private final SessionValidator sessionValidator;


    @Autowired
    public NewRenovationRecordController(RenovationService renovationService, UserService userService, SessionValidator sessionValidator) {
        this.renovationService = renovationService;
        renovationValidation = new RenovationValidation(renovationService);
        this.userService = userService;
        this.sessionValidator = sessionValidator;
    }

    /**
     * When user wants to create a new-record
     * If user signed in, method loads the new record page
     * If not signed in, method redirects to home page
     *
     * @return Either redirect to home, or return new record page
     */
    @GetMapping("/new")
    public String newRecord() {
        String userEmail;
        try {
            userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (NullPointerException e) {
            logger.error("Unable to obtain user email");
            return "redirect:/login";
        }
        if (userEmail.equals("anonymousUser")) {
            return "redirect:/login";
        }
        Long id = userService.getUserByEmail(userEmail).get().getUid();
        Optional<UserProfile> user = userService.getUserById(id);
        if (user.isEmpty()) {
            return "redirect:/login";
        }
        //model.addAttribute("renovationRecords", renovationService.getRenovationRecords(null));
        return "redirect:new/" + id;
    }

    @GetMapping("/new/{id}")
    public String displayNewRecord(@PathVariable("id") Long userId) {
        return "newRecord.html";

    }
//    public String displayProfile(@PathVariable("id") Long userId, Model model) {
//        if (sessionValidator.isUserLoggedIn(userId)) {
//            Optional<UserProfile> userToDisplay = this.userService.getUserById(userId);
//            if (userToDisplay.isPresent()) {
//                UserProfile user = userToDisplay.get();
//                model.addAttribute("firstName", user.getFirstName());
//                model.addAttribute("lastName", user.getLastName());
//                model.addAttribute("email", user.getEmail());
//                model.addAttribute("timeStamp", user.getCreatedTimestamp());
//
//                return "userProfile";
//            }
//        }
//        model.addAttribute("error", "Oops you're not allowed to that!");
//        return "forward:/error";
//    }
//}
}