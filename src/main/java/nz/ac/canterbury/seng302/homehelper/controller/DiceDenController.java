package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.record.DiceDenWagerRequest;
import nz.ac.canterbury.seng302.homehelper.record.DiceDenWagerResponse;
import nz.ac.canterbury.seng302.homehelper.record.InvalidDiceDenWagerResponse;
import nz.ac.canterbury.seng302.homehelper.service.DailyTicketService;
import nz.ac.canterbury.seng302.homehelper.service.DiceDenService;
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
public class DiceDenController {
    private final SessionValidator sessionValidator;
    private final WagerValidator wagerValidator;
    private final DailyTicketService dailyTicketService;
    private final DiceDenService diceDenService;
    Logger logger = LoggerFactory.getLogger(DiceDenController.class);

    @Autowired
    public DiceDenController(SessionValidator sessionValidator, WagerValidator wagerValidator, DailyTicketService dailyTicketService, DiceDenService diceDenService) {
        this.sessionValidator = sessionValidator;
        this.wagerValidator = wagerValidator;
        this.dailyTicketService = dailyTicketService;
        this.diceDenService = diceDenService;
    }

    /**
     * The post request for the user to submit their wager for a game of dice den
     *
     * @param wagerRequest contains the user id and the amount of points wagered
     * @return returns a {@link DiceDenWagerResponse} on success, containing the updated user ticket and point balance
     * after the wager deduction, as well as the id of the newly created game session id.
     */
    @PostMapping("/dice-wager")
    public ResponseEntity<DiceDenWagerResponse> submitDiceDenWager(@RequestBody DiceDenWagerRequest wagerRequest) {
        logger.info("POST /dice-wager user={} wager={}, winChance={}", wagerRequest.userID(), wagerRequest.wagerPoints(), wagerRequest.winChance());
        boolean isLoggedIn = this.sessionValidator.isUserLoggedIn(wagerRequest.userID());
        if (!isLoggedIn) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new InvalidDiceDenWagerResponse(NOT_LOGGED_IN));
        }

        String errorMessage = wagerValidator.validateDiceDenRoundRequest(wagerRequest.userID(), wagerRequest.wagerPoints(), wagerRequest.winChance());
        if (!errorMessage.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new InvalidDiceDenWagerResponse(errorMessage));
        }
        try {
            dailyTicketService.deductOneTicketFromUser(wagerRequest.userID());
            DiceDenWagerResponse outcome = diceDenService.handleValidDiceDenRequest(wagerRequest);
            return ResponseEntity.ok(outcome);
        } catch (Exception e) {
            logger.warn("Error spinning the wheel occurred: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new InvalidDiceDenWagerResponse(e.getMessage()));
        }
    }
}
