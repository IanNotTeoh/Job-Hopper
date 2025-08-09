package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.record.SpinOutcomeResponse;
import nz.ac.canterbury.seng302.homehelper.record.SpinRequest;
import nz.ac.canterbury.seng302.homehelper.service.SpinService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GamblingLogicController {
    private final SessionValidator sessionValidator;
    private final SpinService spinService;

    @Autowired
    public GamblingLogicController(SessionValidator sessionValidator, SpinService spinService) {
        this.sessionValidator = sessionValidator;
        this.spinService = spinService;
    }

    @PostMapping("/spin")
    public ResponseEntity<SpinOutcomeResponse> spin(@RequestBody SpinRequest spinRequest) {
        boolean isLoggedIn = this.sessionValidator.isUserLoggedIn(spinRequest.userID());
        // TODO: INSERT WAGER AMOUNT VALIDATION HERE
        if (!isLoggedIn) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(null);
        }
        return ResponseEntity.ok(spinService.spinForUser(spinRequest.userID(), spinRequest.wagerPoints()));
    }
}
