package nz.ac.canterbury.seng302.homehelper.integration.service;

import nz.ac.canterbury.seng302.homehelper.entity.CarrotGame;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.enums.CarrotGameStatus;
import nz.ac.canterbury.seng302.homehelper.repository.CarrotGameRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.CarrotCacheSessionService;
import nz.ac.canterbury.seng302.homehelper.service.DailyTicketService;
import nz.ac.canterbury.seng302.homehelper.service.PointsService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mockConstruction;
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

    @BeforeEach
    void setUp() {
        if (userProfile == null) {
            String uniqueEmail = "carrot_cache" + java.util.UUID.randomUUID() +
                    "@gmail.com";
            userProfile = userService.addUser(new UserProfile("Grey rat", "Lucy", uniqueEmail,
                    VALID_USER_PASSWORD, BigDecimal.valueOf(50)));
        }
    }

    @Test
    void createSession_userNotFound_ExceptionCatch() {
        long missingUserId = Long.MAX_VALUE;
        assertThrows(IllegalArgumentException.class, () ->
                carrotCacheSessionService.createCarrotCacheSession(BigDecimal.TEN, missingUserId)
        );
    }

    @Test
    void createSession_userFound_success() {
        CarrotGame game = assertDoesNotThrow(() ->
                carrotCacheSessionService.createCarrotCacheSession(BigDecimal.TEN, userProfile.getUid())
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
        try (MockedConstruction<Random> mocked = mockConstruction(Random.class,
                (mock, context) -> when(mock.nextBoolean()).thenReturn(true))) {

            CarrotGame game = carrotCacheSessionService
                    .createCarrotCacheSession(BigDecimal.TEN, userProfile.getUid());

            int outcome = carrotCacheSessionService.playClick(game, 1);
            assertEquals(game.getRevealedTiles().get(0), outcome);

            assertEquals(1, outcome);
            assertEquals(0, game.getNumberOfBombsRemaining());
            assertEquals(0, game.getNumberOfCarrotsRemaining());
            assertEquals(CarrotGameStatus.LOST, game.getStatus());
            assertTrue(
                    game.getRevealedTiles()
                            .stream()
                            .allMatch(v -> v != null && (v == 0 || v == 1))
            );
        }
    }

    @Test
    void playOneClick_hitBomb_gameNotInDB() {
        try (MockedConstruction<Random> mocked = mockConstruction(Random.class,
                (mock, context) -> when(mock.nextBoolean()).thenReturn(true))) {

            CarrotGame game = carrotCacheSessionService
                    .createCarrotCacheSession(BigDecimal.TEN, userProfile.getUid());

            carrotCacheSessionService.playClick(game, 1);
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> carrotCacheSessionService.getCarrotCacheSession(game.getId())
            );
            assertTrue(exception.getMessage().contains("Game session not " +
                    "found: " + game.getId()));

        }
    }

    @Test
    void playOneClick_hitCarrot_gameInProgress() {
        try (MockedConstruction<Random> mocked = mockConstruction(Random.class,
                (mock, context) -> when(mock.nextBoolean()).thenReturn(false))) {

            CarrotGame game = carrotCacheSessionService
                    .createCarrotCacheSession(BigDecimal.TEN, userProfile.getUid());
            int outcome = carrotCacheSessionService.playClick(game, 1);
            game = carrotCacheSessionService.getCarrotCacheSession(game.getId());

            assertEquals(game.getRevealedTiles().get(0), outcome);

            assertEquals(0, outcome);
            assertEquals(13, game.getNumberOfBombsRemaining());
            assertEquals(11, game.getNumberOfCarrotsRemaining());
            assertEquals(CarrotGameStatus.ACTIVE, game.getStatus());
            assertTrue(
                    game.getRevealedTiles()
                            .subList(1, game.getRevealedTiles().size()) // skip index 0
                            .stream()
                            .allMatch(Objects::isNull)
            );
        }
    }

    @Test
    void playOneClick_hitCarrot_gameWon() {
        try (MockedConstruction<Random> mocked = mockConstruction(Random.class,
                (mock, context) -> when(mock.nextBoolean()).thenReturn(false))) {

            CarrotGame game = carrotCacheSessionService
                    .createCarrotCacheSession(BigDecimal.TEN, userProfile.getUid());
            game.setNumberOfCarrotsRemaining(1);
            game.setNumberOfBombsRemaining(24);
            gameRepository.save(game);
            game = carrotCacheSessionService.getCarrotCacheSession(game.getId());
            int outcome = carrotCacheSessionService.playClick(game, 1);

            assertEquals(game.getRevealedTiles().get(0), outcome);

            assertEquals(0, outcome);
            assertEquals(0, game.getNumberOfBombsRemaining());
            assertEquals(0, game.getNumberOfCarrotsRemaining());
            assertEquals(CarrotGameStatus.WON, game.getStatus());
            assertTrue(
                    game.getRevealedTiles()
                            .stream()
                            .allMatch(v -> v != null && (v == 0 || v == 1))
            );
        }
    }

    @Test
    void playOneClick_hitCarrot_gameWonNotInDB() {
        try (MockedConstruction<Random> mocked = mockConstruction(Random.class,
                (mock, context) -> when(mock.nextBoolean()).thenReturn(false))) {

            CarrotGame game = carrotCacheSessionService
                    .createCarrotCacheSession(BigDecimal.TEN, userProfile.getUid());
            game.setNumberOfCarrotsRemaining(1);
            game.setNumberOfBombsRemaining(24);
            gameRepository.save(game);

            carrotCacheSessionService.playClick(game, 1);
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> carrotCacheSessionService.getCarrotCacheSession(game.getId())
            );
            assertTrue(exception.getMessage().contains("Game session not " +
                    "found: " + game.getId()));

        }
    }

    @Test
    void deletingGameSession_doesNotDeleteUser() {
        CarrotGame game = carrotCacheSessionService.createCarrotCacheSession(BigDecimal.ONE, userProfile.getUid());
        gameRepository.delete(game);
        assertDoesNotThrow(
                () -> userRepository.findById(userProfile.getUid())
        );
    }

    @Test
    void revealedTiles_persistedAndRestoredCorrectly() {
        CarrotGame game = carrotCacheSessionService
                .createCarrotCacheSession(BigDecimal.TEN, userProfile.getUid());
        game.setOneRevealedTile(2, 1);
        CarrotGame saved = carrotGameRepository.save(game);
        CarrotGame loaded = carrotGameRepository.findById(saved.getId()).orElseThrow();

        assertEquals(game.getRevealedTiles(), loaded.getRevealedTiles());
    }
}
