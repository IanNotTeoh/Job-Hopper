package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.CarrotGame;
import nz.ac.canterbury.seng302.homehelper.record.*;
import nz.ac.canterbury.seng302.homehelper.service.CarrotCacheSessionService;
import nz.ac.canterbury.seng302.homehelper.service.DailyTicketService;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import nz.ac.canterbury.seng302.homehelper.validator.WagerValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.NOT_LOGGED_IN;

@RestController
public class CarrotCacheController {
    private final SessionValidator sessionValidator;
    private final WagerValidator wagerValidator;
    private final DailyTicketService dailyTicketService;
    private final CarrotCacheSessionService carrotCacheSessionService;
    Logger logger = LoggerFactory.getLogger(CarrotCacheController.class);


    @Autowired
    public CarrotCacheController(SessionValidator sessionValidator, WagerValidator wagerValidator, DailyTicketService dailyTicketService, CarrotCacheSessionService carrotCacheSessionService) {
        this.sessionValidator = sessionValidator;
        this.wagerValidator = wagerValidator;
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

        String errorMessage = wagerValidator.validateWagerRequest(wagerRequest.userID(), wagerRequest.wagerPoints());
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

    /**
     * Handles a tile click for a Carrot Cache game.
     * <p>
     * Validates the game session, user login, and tile index, then processes the click.
     * Returns:
     * <ul>
     *   <li>{@link ActiveClickResponse} – game still active</li>
     *   <li>{@link TerminalClickResponse} – game ended (WON/LOST)</li>
     *   <li>{@link ErrorClickResponse} – invalid or unauthorized request</li>
     * </ul>
     *
     * @param gameId        the game session ID
     * @param clickLocation the clicked tile index
     * @return a response entity with the game outcome
     */
    @PostMapping("/carrot-wager/{gameId}/click")
    public ResponseEntity<CarrotCacheClickResponse> submitCarrotCacheClickTile(@PathVariable UUID gameId, @RequestBody ClickTileRequest clickLocation) {
        logger.info("POST /carrot-wager/click");
        CarrotGame game = null;
        try {
            game = carrotCacheSessionService.getCarrotCacheSession(gameId);
        } catch (Exception e) {
            logger.warn("Game not found: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorClickResponse("Game not found"));
        }
        assert game != null;
        Long ownerId = game.getConnectedUser().getUid();
        boolean loggedIn = sessionValidator.isUserLoggedIn(ownerId);
        if (!loggedIn) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorClickResponse("Please login first"));
        }
        String errorMessage = wagerValidator.validateTileIndex(clickLocation.tileIndex());
        if (!errorMessage.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorClickResponse(errorMessage));
        }
        CarrotCacheClickResponse outcome = carrotCacheSessionService.playClick(game, clickLocation.tileIndex());
        return ResponseEntity.ok(outcome);
    }

    /**
     * Cashes out the current Carrot Cache game session.
     * Validates the game session and user login before processing the cashout.
     *
     * @param gameId the unique identifier for the Carrot Cache game session
     * @return a response entity containing a {@link CarrotCacheClickResponse} indicating the cashout outcome,
     *         or an error response if the game is not found or the user is unauthorized
     */
    @PostMapping("/carrot-wager/cashout/{gameId}")
    public ResponseEntity<CarrotCacheClickResponse> cashoutCarrotCache(@PathVariable UUID gameId) {
        logger.info("POST /carrot-wagercashout/{}", gameId);
        CarrotGame game = null;
        try {
            game = carrotCacheSessionService.getCarrotCacheSession(gameId);
        } catch (Exception e) {
            logger.warn("Game not found: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorClickResponse("Game not found"));
        }
        assert game != null;
        Long ownerId = game.getConnectedUser().getUid();
        boolean loggedIn = sessionValidator.isUserLoggedIn(ownerId);
        if (!loggedIn) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorClickResponse("Please login first"));
        }

        CarrotCacheClickResponse outcome = carrotCacheSessionService.handleGameWon(game, true);
        return ResponseEntity.ok(outcome);
    }
}
