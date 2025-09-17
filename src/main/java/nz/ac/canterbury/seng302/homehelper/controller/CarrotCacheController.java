package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.record.CarrotCacheWagerRequest;
import nz.ac.canterbury.seng302.homehelper.record.CarrotCacheWagerResponse;
import nz.ac.canterbury.seng302.homehelper.record.InvalidCarrotWagerResponse;
import nz.ac.canterbury.seng302.homehelper.service.CarrotCacheSessionService;
import nz.ac.canterbury.seng302.homehelper.service.DailyTicketService;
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

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.NOT_LOGGED_IN;

@RestController
public class CarrotCacheController {
    private final SessionValidator sessionValidator;
    private final GamblingValidator gamblingValidator;
    private final DailyTicketService dailyTicketService;
    private final CarrotCacheSessionService carrotCacheSessionService;
    Logger logger = LoggerFactory.getLogger(CarrotCacheController.class);


    @Autowired
    public CarrotCacheController(SessionValidator sessionValidator, GamblingValidator gamblingValidator, DailyTicketService dailyTicketService, CarrotCacheSessionService carrotCacheSessionService) {
        this.sessionValidator = sessionValidator;
        this.gamblingValidator = gamblingValidator;
        this.dailyTicketService = dailyTicketService;
        this.carrotCacheSessionService = carrotCacheSessionService;
    }

    /**
     * The post request for the user to submit their wager for a game of carrot cache
     *
     * @param wagerRequest contains the user id and the amount of points wagered
     * @return returns a {@link CarrotCacheWagerResponse} on success, containing the updated user ticket and point balance
     * after the wager deduction, as well as the id of the newly created game session id.
     */
    @PostMapping("/carrot-wager")
    public ResponseEntity<CarrotCacheWagerResponse> submitCarrotCacheWager(@RequestBody CarrotCacheWagerRequest wagerRequest) {
        logger.info("POST /carrot-wager");
        boolean isLoggedIn = this.sessionValidator.isUserLoggedIn(wagerRequest.userID());
        if (!isLoggedIn) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new InvalidCarrotWagerResponse(NOT_LOGGED_IN));
        }

        String errorMessage = gamblingValidator.validateWagerRequest(wagerRequest.userID(), wagerRequest.wagerPoints());
        if (!errorMessage.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new InvalidCarrotWagerResponse(errorMessage));
        }
        try {
            dailyTicketService.deductOneTicketFromUser(wagerRequest.userID());
            CarrotCacheWagerResponse outcome = carrotCacheSessionService.handleValidCarrotWagerRequest(wagerRequest);
            return ResponseEntity.ok(outcome);
        } catch (Exception e) {
            logger.warn("Error spinning the wheel occurred: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new InvalidCarrotWagerResponse(e.getMessage()));
        }
    }
}
