package nz.ac.canterbury.seng302.homehelper.integration.service;

import nz.ac.canterbury.seng302.homehelper.entity.CarrotGame;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.enums.CarrotGameStatus;
import nz.ac.canterbury.seng302.homehelper.record.ActiveClickResponse;
import nz.ac.canterbury.seng302.homehelper.record.CarrotCacheClickResponse;
import nz.ac.canterbury.seng302.homehelper.record.TerminalClickResponse;
import nz.ac.canterbury.seng302.homehelper.repository.CarrotGameRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.CarrotCacheSessionService;
import nz.ac.canterbury.seng302.homehelper.service.DailyTicketService;
import nz.ac.canterbury.seng302.homehelper.service.PointsService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Random;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@SpringBootTest
class CarrotCacheSessionServiceIntegrationTest {
    private static final String VALID_USER_PASSWORD = "Password123!";
    @Autowired
    UserService userService;
    @Autowired
    UserRepository userRepository;
    @Autowired
    PointsService pointsService;
    @Autowired
    DailyTicketService dailyTicketService;
    @Autowired
    CarrotGameRepository carrotGameRepository;
    UserProfile userProfile;
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private CarrotCacheSessionService carrotCacheSessionService;
    @Autowired
    private CarrotGameRepository gameRepository;

    private static int BOMB_FALSE = 24;
    private static int BOMB_TRUE = 0;

    @BeforeEach
    void setUp() {
        if (userProfile == null) {
            String uniqueEmail = "carrot_cache" + java.util.UUID.randomUUID() +
                    "@gmail.com";
            userProfile = userService.addUser(new UserProfile("Grey rat", "Lucy", uniqueEmail,
                    VALID_USER_PASSWORD, BigDecimal.valueOf(50)));
        }
    }
    private void setRandomReturning(int bombOnClick) {
        Random mockRandom = Mockito.mock(Random.class);
        when(mockRandom.nextInt(25)).thenReturn(bombOnClick);
        ReflectionTestUtils.setField(carrotCacheSessionService, "random", mockRandom);
    }


    @Test
    void createSession_userNotFound_ExceptionCatch() {
        long missingUserId = Long.MAX_VALUE;
        assertThrows(IllegalArgumentException.class, () ->
                carrotCacheSessionService.createCarrotCacheSession(BigDecimal.TEN, missingUserId, 3)
        );
    }

    @Test
    void createSession_userFound_success() {
        CarrotGame game = assertDoesNotThrow(() ->
                carrotCacheSessionService.createCarrotCacheSession(BigDecimal.TEN, userProfile.getUid(), 3)
        );
        assertNotNull(game.getId());
        assertTrue(game.isActive());
        assertEquals(BigDecimal.TEN, game.getWager());
        assertEquals(userProfile.getUid(), game.getConnectedUser().getUid());
        CarrotGame fromDb = assertDoesNotThrow(() ->
                carrotCacheSessionService.getCarrotCacheSession(game.getId())
        );
        assertEquals(game.getId(), fromDb.getId());
    }

    @Test
    void playOneClick_hitBomb_gameLost() {
        setRandomReturning(BOMB_TRUE);
        CarrotGame game = carrotCacheSessionService
                    .createCarrotCacheSession(BigDecimal.TEN, userProfile.getUid(), 3);

        CarrotCacheClickResponse response =
                carrotCacheSessionService.playClick(game, 1);
        assertTrue(response instanceof TerminalClickResponse);
        TerminalClickResponse term = (TerminalClickResponse) response;

        assertEquals(CarrotGameStatus.LOST, term.status());
        assertEquals(1, game.getRevealedTiles().get(0));
        assertEquals(0, game.getNumberOfBombsRemaining());
        assertEquals(0, game.getNumberOfCarrotsRemaining());
        assertTrue(
                game.getRevealedTiles().stream()
                        .allMatch(v -> v != null && (v == 0 || v == 1))
        );
    }

    @Test
    void playOneClick_hitBomb_gameNotInDB() {
        setRandomReturning(BOMB_TRUE);

        CarrotGame game = carrotCacheSessionService
                .createCarrotCacheSession(BigDecimal.TEN, userProfile.getUid(), 3);

        carrotCacheSessionService.playClick(game, 1);
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> carrotCacheSessionService.getCarrotCacheSession(game.getId())
        );
        assertTrue(exception.getMessage().contains("Game session not found: " + game.getId()));
    }

    @Test
    void playOneClick_hitCarrot_gameInProgress() {
        setRandomReturning(24);
        CarrotGame game = carrotCacheSessionService
                .createCarrotCacheSession(BigDecimal.TEN, userProfile.getUid(), 3);
        CarrotCacheClickResponse response = carrotCacheSessionService.playClick(game, 1);
        assertTrue(response instanceof ActiveClickResponse);
        ActiveClickResponse active = (ActiveClickResponse) response;

        assertEquals(CarrotGameStatus.ACTIVE, active.status());
        assertEquals(1, active.tileIndexClicked());
        assertFalse(active.isBomb());
        assertTrue(active.currentWinnings().compareTo(BigDecimal.ZERO) > 0);

        // persisted game state
        game = carrotCacheSessionService.getCarrotCacheSession(game.getId());
        assertEquals(0, game.getRevealedTiles().get(0));
        assertEquals(3, game.getNumberOfBombsRemaining());
        assertEquals(21, game.getNumberOfCarrotsRemaining());
        assertEquals(CarrotGameStatus.ACTIVE, game.getStatus());
        assertTrue(
                game.getRevealedTiles()
                        .subList(1, game.getRevealedTiles().size())
                        .stream().allMatch(Objects::isNull)
        );
    }


    @Test
    void playOneClick_hitCarrot_gameWon() {
        setRandomReturning(BOMB_FALSE);

        CarrotGame game = carrotCacheSessionService
                .createCarrotCacheSession(BigDecimal.TEN, userProfile.getUid(), 3);
        game.setNumberOfCarrotsRemaining(1);
        game.setNumberOfBombsRemaining(24);
        carrotGameRepository.save(game);

        CarrotCacheClickResponse response = carrotCacheSessionService.playClick(game, 1);
        assertTrue(response instanceof TerminalClickResponse);
        TerminalClickResponse term = (TerminalClickResponse) response;

        assertEquals(CarrotGameStatus.WON, term.status());
        assertEquals(0, game.getNumberOfBombsRemaining());
        assertEquals(0, game.getNumberOfCarrotsRemaining());
        assertTrue(
                game.getRevealedTiles().stream()
                        .allMatch(v -> v != null && (v == 0 || v == 1))
        );
        assertEquals(game.getRevealedTiles(), term.revealedTiles());
    }

    @Test
    void playOneClick_hitCarrot_gameWonNotInDB() {
        setRandomReturning(BOMB_FALSE);
        CarrotGame game = carrotCacheSessionService
                .createCarrotCacheSession(BigDecimal.TEN, userProfile.getUid(), 3);
        game.setNumberOfCarrotsRemaining(1);
        game.setNumberOfBombsRemaining(24);
        carrotGameRepository.save(game);

        carrotCacheSessionService.playClick(game, 1);
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> carrotCacheSessionService.getCarrotCacheSession(game.getId())
        );
        assertTrue(ex.getMessage().contains("Game session not found: " + game.getId()));
    }

    @Test
    void deletingGameSession_doesNotDeleteUser() {
        CarrotGame game = carrotCacheSessionService
                .createCarrotCacheSession(BigDecimal.ONE, userProfile.getUid(), 3);
        carrotGameRepository.delete(game);
        assertTrue(userRepository.findById(userProfile.getUid()).isPresent());
    }

    @Test
    void revealedTiles_persistedAndRestoredCorrectly() {
        CarrotGame game = carrotCacheSessionService
                .createCarrotCacheSession(BigDecimal.TEN, userProfile.getUid(), 3);
        game.setOneRevealedTile(2, 1);
        CarrotGame saved = carrotGameRepository.save(game);
        CarrotGame loaded = carrotGameRepository.findById(saved.getId()).orElseThrow();

        assertEquals(game.getRevealedTiles(), loaded.getRevealedTiles());
    }

    @Test
    void winGame_increasesWinnings_andCreditsUserPoints() {
        setRandomReturning(BOMB_FALSE);
        CarrotGame game = carrotCacheSessionService
                .createCarrotCacheSession(BigDecimal.TEN, userProfile.getUid(), 3);
        BigDecimal wager = game.getWager();
        BigDecimal startingPoints = userRepository.findById(userProfile.getUid())
                .orElseThrow()
                .getPoints();

        int initialCarrots = game.getNumberOfCarrotsRemaining();

        CarrotCacheClickResponse response = null;
        for (int tile = 1; tile <= game.getRevealedTiles().size(); tile++) {
            response = carrotCacheSessionService.playClick(game, tile);
            if (response instanceof TerminalClickResponse) break;
        }
        assertTrue(response instanceof TerminalClickResponse);
        TerminalClickResponse term = (TerminalClickResponse) response;
        assertEquals(CarrotGameStatus.WON, term.status());
        BigDecimal expectedWinnings = BigDecimal.valueOf(0.5)
                .multiply(BigDecimal.valueOf(initialCarrots));
        assertEquals(0, game.getWinnings().compareTo(expectedWinnings));
        BigDecimal expectedDelta = wager.add(expectedWinnings).setScale(0, java.math.RoundingMode.FLOOR);
        BigDecimal expectedFinal = startingPoints.add(expectedDelta);
        BigDecimal actualFinal = userRepository.findById(userProfile.getUid())
                .orElseThrow()
                .getPoints();
        assertEquals(0, actualFinal.compareTo(expectedFinal));
        assertThrows(IllegalArgumentException.class,
                () -> carrotCacheSessionService.getCarrotCacheSession(game.getId()));
    }
    @Test
    void LoseGame_increasesWinnings_andCreditsUserPoints() {
        setRandomReturning(BOMB_FALSE);
        CarrotGame game = carrotCacheSessionService
                .createCarrotCacheSession(BigDecimal.TEN, userProfile.getUid(), 3);
        BigDecimal wager = game.getWager();
        BigDecimal startingPoints = userRepository.findById(userProfile.getUid())
                .orElseThrow()
                .getPoints();

        int initialCarrots = game.getNumberOfCarrotsRemaining();

        CarrotCacheClickResponse response = null;
        for (int tile = 1; tile <= game.getRevealedTiles().size(); tile++) {
            response = carrotCacheSessionService.playClick(game, tile);
            if (response instanceof TerminalClickResponse) break;
        }
        assertTrue(response instanceof TerminalClickResponse);
        TerminalClickResponse term = (TerminalClickResponse) response;
        assertEquals(CarrotGameStatus.WON, term.status());
        BigDecimal expectedWinnings = BigDecimal.valueOf(0.5)
                .multiply(BigDecimal.valueOf(initialCarrots));
        assertEquals(0, game.getWinnings().compareTo(expectedWinnings));
        BigDecimal expectedDelta = wager.add(expectedWinnings).setScale(0, java.math.RoundingMode.FLOOR);
        BigDecimal expectedFinal = startingPoints.add(expectedDelta);
        BigDecimal actualFinal = userRepository.findById(userProfile.getUid())
                .orElseThrow()
                .getPoints();
        assertEquals(0, actualFinal.compareTo(expectedFinal));
        assertThrows(IllegalArgumentException.class,
                () -> carrotCacheSessionService.getCarrotCacheSession(game.getId()));
    }

    @Test
    void loseGame_zerosWinnings_andDoesNotCreditUserPoints() {
        setRandomReturning(BOMB_TRUE);
        long uid = userProfile.getUid();
        BigDecimal wager = BigDecimal.TEN;
        CarrotGame game = carrotCacheSessionService.createCarrotCacheSession(wager, uid, 3);
        BigDecimal startingPoints = userRepository.findById(uid)
                .orElseThrow()
                .getPoints();
        CarrotCacheClickResponse response = carrotCacheSessionService.playClick(game, 1);
        assertTrue(response instanceof TerminalClickResponse);
        TerminalClickResponse term = (TerminalClickResponse) response;
        assertEquals(CarrotGameStatus.LOST, term.status());
        assertEquals(0, game.getWinnings().compareTo(BigDecimal.ZERO));
        BigDecimal finalPoints = userRepository.findById(uid)
                .orElseThrow()
                .getPoints();
        assertEquals(0, finalPoints.compareTo(startingPoints));
        assertThrows(IllegalArgumentException.class,
                () -> carrotCacheSessionService.getCarrotCacheSession(game.getId()));
    }


}
