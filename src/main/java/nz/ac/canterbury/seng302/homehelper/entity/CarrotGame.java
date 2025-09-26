package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;
import nz.ac.canterbury.seng302.homehelper.enums.CarrotGameStatus;
import nz.ac.canterbury.seng302.homehelper.utility.RevealedTilesConverter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static java.lang.Math.abs;

@Entity
@Table(
        name = "carrot_game",
        indexes = {
                @Index(name = "CARROT_GAME_USER_INDEX", columnList = "user_id"),
                @Index(name = "CARROT_GAME_UPDATED_AT_INDEX", columnList = "updated_at")
        }
)
public class CarrotGame {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID gameSessionID;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserProfile connectedUser;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private CarrotGameStatus status;

    @CreatedDate
    @Column(name = "created_at", updatable = false, nullable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(nullable = false)
    private int numberOfBombsRemaining;

    @Column(nullable = false)
    private int maxMultiplier;

    @Column(nullable = false)
    private int numberOfCarrotsRemaining;

    @Column(nullable = false, precision = 21, scale = 2)
    private BigDecimal winnings;

    @Column(nullable = false, precision = 19)
    private BigDecimal wager;

    /**
     * A list of null/integers of length 25, representing the 25 tiles of the carrot cache game
     * If the tile is null, it means it is not revealed
     * If the tile is a bomb, it set to 1
     * If the tile is a carrot, it is set to 0
     */
    @Column(name = "revealed_tiles", columnDefinition = "TEXT", nullable = false)
    @Convert(converter = RevealedTilesConverter.class)
    private List<Integer> revealedTiles;

    protected CarrotGame() {
        // EMPTY CONSTRUCTOR FOR JPA
    }

    public CarrotGame(UserProfile user, BigDecimal wager, int numberOfBombs) {
        this.connectedUser = Objects.requireNonNull(user);
        this.numberOfBombsRemaining = numberOfBombs;
        this.numberOfCarrotsRemaining = 25 - numberOfBombs;
        this.maxMultiplier = 26 - (2 * abs(numberOfBombs - (numberOfBombs <= 12 ? 13 : 12)));
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
        this.revealedTiles = new ArrayList<>(java.util.Collections.nCopies(25, null));
        this.status = CarrotGameStatus.ACTIVE;
        this.winnings = BigDecimal.valueOf(0L, 2);
        this.wager = wager;
    }

    public UUID getId() {
        return gameSessionID;
    }

    public void setId(UUID id) {
        this.gameSessionID = id;
    }

    public void setUser(UserProfile user) {
        this.connectedUser = Objects.requireNonNull(user);
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void touch() {
        this.updatedAt = Instant.now();
    }

    public CarrotGameStatus getStatus() {
        return status;
    }

    public boolean isActive() {
        return status == CarrotGameStatus.ACTIVE;
    }

    public void markWon() {
        this.status = CarrotGameStatus.WON;
        touch();
    }

    public void markLost() {
        this.status = CarrotGameStatus.LOST;
        touch();
    }

    public UserProfile getConnectedUser() {
        return connectedUser;
    }

    public void setOneRevealedTile(int index, int outcome) {
        this.revealedTiles.set(index, outcome);
    }

    public List<Integer> getRevealedTiles() {
        return revealedTiles;
    }

    public int getNumberOfCarrotsRemaining() {
        return numberOfCarrotsRemaining;
    }

    public void setNumberOfCarrotsRemaining(int numberOfCarrotsRemaining) {
        this.numberOfCarrotsRemaining = numberOfCarrotsRemaining;
    }

    public int getNumberOfBombsRemaining() {
        return numberOfBombsRemaining;
    }

    public void setNumberOfBombsRemaining(int numberOfBombsRemaining) {
        this.numberOfBombsRemaining = numberOfBombsRemaining;
    }

    public int getMaxMultiplier() { return maxMultiplier; }

    public BigDecimal getWinnings() {
        return winnings;
    }

    public void setWinnings(BigDecimal winnings) {
        this.winnings = winnings;
    }

    public BigDecimal getWager() {
        return wager;
    }
}
