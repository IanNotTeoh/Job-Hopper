package nz.ac.canterbury.seng302.homehelper.unit.entity;

import nz.ac.canterbury.seng302.homehelper.entity.CarrotGame;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.enums.CarrotGameStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

public class CarrotGameDomainTest {
    UserProfile userProfile = new UserProfile();
    int numberBomb=5;
    BigDecimal wager=new BigDecimal("5.00");
    CarrotGame game = new CarrotGame(userProfile,wager,numberBomb);

    @Test
    void createSession_constructor_setDefaultValue() {
        assertEquals(CarrotGameStatus.ACTIVE ,game.getStatus());
        assertEquals(game.getWager(),wager);
        assertEquals(game.getNumberOfBombsRemaining(),5);
        assertEquals(game.getNumberOfCarrotsRemaining(),25-numberBomb);
        assertNotNull(game.getCreatedAt());
        assertNotNull(game.getUpdatedAt());
        assertEquals(25, game.getRevealedTiles().size());
        assertTrue(game.getRevealedTiles().stream().allMatch(Objects::isNull));
        assertEquals(game.getWinnings(),BigDecimal.valueOf(0L, 2));
    }

    @Test
    void markAsWon_ChangesLastUpdateTime() {
        assertEquals(CarrotGameStatus.ACTIVE ,game.getStatus());
        Instant updatedAt = game.getUpdatedAt();
        game.markWon();
        assertNotEquals(game.getUpdatedAt(),updatedAt);
    }
    @Test
    void markAsLost_ChangesLastUpdateTime() {
        Instant updatedAt = game.getUpdatedAt();
        game.markLost();
        assertNotEquals(game.getUpdatedAt(),updatedAt);
    }

}
