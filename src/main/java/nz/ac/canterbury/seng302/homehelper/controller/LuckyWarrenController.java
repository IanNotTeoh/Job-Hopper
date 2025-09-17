package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.record.*;
import nz.ac.canterbury.seng302.homehelper.service.CarrotCacheSessionService;
import nz.ac.canterbury.seng302.homehelper.service.DailyTicketService;
import nz.ac.canterbury.seng302.homehelper.service.LuckyWarrenSessionService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import nz.ac.canterbury.seng302.homehelper.validator.WagerValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.NOT_LOGGED_IN;

@RestController
public class LuckyWarrenController {
    private final SessionValidator sessionValidator;
    private final WagerValidator wagerValidator;
    private final DailyTicketService dailyTicketService;
    private final LuckyWarrenSessionService luckyWarrenSessionService;
    Logger logger = LoggerFactory.getLogger(LuckyWarrenController.class);

    @Autowired
    public LuckyWarrenController(SessionValidator sessionValidator, WagerValidator wagerValidator, DailyTicketService dailyTicketService, LuckyWarrenSessionService luckyWarrenSessionService) {
        this.sessionValidator = sessionValidator;
        this.wagerValidator = wagerValidator;
        this.dailyTicketService = dailyTicketService;
        this.luckyWarrenSessionService = luckyWarrenSessionService;
    }

    /**
     * The post request for the user to submit their wager for a game of lucky warren
     *
     * @param wagerRequest contains the user id and the amount of points wagered
     * @return returns a {@link LuckyWarrenWagerResponse} on success, containing the updated user ticket and point balance
     * after the wager deduction, as well as the id of the newly created game session id.
     */
    @PostMapping("/warren-wager")
    public ResponseEntity<LuckyWarrenWagerResponse>submitLuckyWarrenWager(@RequestBody LuckyWarrenWagerRequest wagerRequest) {
        logger.info("POST /warren-wager user={} wager={} picks={}", wagerRequest.userID(), wagerRequest.wagerPoints(), wagerRequest.selectedNumbers());
        boolean isLoggedIn = this.sessionValidator.isUserLoggedIn(wagerRequest.userID());
        if (!isLoggedIn) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new InvalidLuckyWarrenWagerResponse(NOT_LOGGED_IN));
        }

        String errorMessage = wagerValidator.validateLuckyWarrenRoundRequest(wagerRequest.userID(), wagerRequest.wagerPoints(), wagerRequest.selectedNumbers());
        if (!errorMessage.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new InvalidLuckyWarrenWagerResponse(errorMessage));
        }
        try {
            dailyTicketService.deductOneTicketFromUser(wagerRequest.userID());
            LuckyWarrenWagerResponse outcome = luckyWarrenSessionService.handleValidLuckyWarrenRequest(wagerRequest);
            return ResponseEntity.ok(outcome);
        } catch (Exception e) {
            logger.warn("Error spinning the wheel occurred: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new InvalidLuckyWarrenWagerResponse(e.getMessage()));
        }
    }
}
