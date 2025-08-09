package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.record.SpinOutcomeResponse;
import nz.ac.canterbury.seng302.homehelper.record.SpinRequest;
import nz.ac.canterbury.seng302.homehelper.service.SpinService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    Logger logger = LoggerFactory.getLogger(GamblingLogicController.class);


    @Autowired
    public GamblingLogicController(SessionValidator sessionValidator, SpinService spinService) {
        this.sessionValidator = sessionValidator;
        this.spinService = spinService;
    }

    @PostMapping("/spin")
    public ResponseEntity<SpinOutcomeResponse> spin(@RequestBody SpinRequest spinRequest) {
        logger.info("POST /spin");
        boolean isLoggedIn = this.sessionValidator.isUserLoggedIn(spinRequest.userID());
        if (!isLoggedIn) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(null);
        }
        SpinOutcomeResponse outcome = spinService.spinForUser(spinRequest.userID(), spinRequest.wagerPoints());
        logger.info("result is {} and index is {}", outcome.result(), outcome.segmentIndex());
        return ResponseEntity.ok(outcome);
    }
}
