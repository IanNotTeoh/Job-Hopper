package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.persistence.OptimisticLockException;
import nz.ac.canterbury.seng302.homehelper.record.SpinOutcomeResponse;
import nz.ac.canterbury.seng302.homehelper.record.SpinRequest;
import nz.ac.canterbury.seng302.homehelper.service.SpinService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * This controller is EXCLUSIVELY meant for running the jackpot logic for the front end JS to call
 */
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

    /**
     * The spin post request for a user
     *
     * @param spinRequest contains the user id and the amount of points wagered
     * @return returns a {@link SpinOutcomeResponse}, containing the result and the wheel index to land on
     */
    @PostMapping("/spin")
    public ResponseEntity<SpinOutcomeResponse> spin(@RequestBody SpinRequest spinRequest) {
        logger.info("POST /spin");
        boolean isLoggedIn = this.sessionValidator.isUserLoggedIn(spinRequest.userID());
        if (!isLoggedIn) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(null);
        }
        // TODO: ADD SPIN VALIDATION HERE
        try {
            SpinOutcomeResponse outcome = spinService.spinForUser(spinRequest.userID(), spinRequest.wagerPoints());
            logger.info("result is {} and index is {}", outcome.result(), outcome.segmentIndex());
            return ResponseEntity.ok(outcome);
        } catch (OptimisticLockException | OptimisticLockingFailureException e) {
            logger.warn("Optimistic lock failure: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(null);
        }
    }
}
