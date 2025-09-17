package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.record.SpinErrorResponse;
import nz.ac.canterbury.seng302.homehelper.record.SpinOutcomeResponse;
import nz.ac.canterbury.seng302.homehelper.record.SpinRequest;
import nz.ac.canterbury.seng302.homehelper.record.SpinResponse;
import nz.ac.canterbury.seng302.homehelper.service.DailyTicketService;
import nz.ac.canterbury.seng302.homehelper.service.SpinService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import nz.ac.canterbury.seng302.homehelper.validator.GamblingValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.math.RoundingMode;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.NOT_LOGGED_IN;

/**
 * This controller is EXCLUSIVELY meant for running the jackpot logic for the front end JS to call
 */
@RestController
public class GamblingLogicController {
    private final SessionValidator sessionValidator;
    private final SpinService spinService;
    private final DailyTicketService dailyTicketService;
    private final GamblingValidator gamblingValidator;
    Logger logger = LoggerFactory.getLogger(GamblingLogicController.class);


    @Autowired
    public GamblingLogicController(SessionValidator sessionValidator, SpinService spinService, DailyTicketService dailyTicketService, GamblingValidator gamblingValidator) {
        this.sessionValidator = sessionValidator;
        this.spinService = spinService;
        this.dailyTicketService = dailyTicketService;
        this.gamblingValidator = gamblingValidator;
    }

    /**
     * The spin post request for a user
     *
     * @param spinRequest contains the user id and the amount of points wagered
     * @return returns a {@link SpinOutcomeResponse}, containing the result and the wheel index to land on
     */
    @PostMapping("/spin")
    public ResponseEntity<SpinResponse> spin(@RequestBody SpinRequest spinRequest) {
        logger.info("POST /spin");
        boolean isLoggedIn = this.sessionValidator.isUserLoggedIn(spinRequest.userID());
        if (!isLoggedIn) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new SpinErrorResponse(NOT_LOGGED_IN));
        }
        String errorMessage = gamblingValidator.validateWagerRequest(spinRequest.userID(), spinRequest.wagerPoints());
        if (!errorMessage.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new SpinErrorResponse(errorMessage));
        }
        try {
            dailyTicketService.deductOneTicketFromUser(spinRequest.userID());
            SpinOutcomeResponse outcome = spinService.spinForUser(spinRequest.userID(), spinRequest.wagerPoints().setScale(2, RoundingMode.FLOOR));
            logger.info("result is {} and index is {}", outcome.result(), outcome.segmentIndex());
            return ResponseEntity.ok(outcome);
        } catch (Exception e) {
            logger.warn("Error spinning the wheel occurred: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new SpinErrorResponse(e.getMessage()));
        }
    }
}
