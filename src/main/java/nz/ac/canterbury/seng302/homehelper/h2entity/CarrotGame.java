package nz.ac.canterbury.seng302.homehelper.h2entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
        name = "carrot_game",
        indexes = {
//                @Index(name = "CARROT_GAME_USER_INDEX", columnList = "user_id"),
                @Index(name = "CARROT_GAME_UPDATED_AT_INDEX", columnList = "updated_at")
        }
)
public class CarrotGame {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID gameSessionID;

    @CreatedDate
    @Column(name = "created_at", updatable = false, nullable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(nullable = false)
    private int numberOfBombsRemaining;

    @Column(nullable = false)
    private int numberOfCarrotsRemaining;

    @ElementCollection
    @CollectionTable(
            name = "revealed_tiles",
            joinColumns = @JoinColumn(name = "game_session_id")
    )
    @Column(nullable = false)
    private List<Integer> revealedTiles;

    protected CarrotGame() {
        // EMPTY CONSTRUCTOR FOR JPA
    }

    public CarrotGame(int numberOfBombs) {
        this.numberOfBombsRemaining = numberOfBombs;
        this.numberOfCarrotsRemaining = 25 - numberOfBombs;
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
        this.revealedTiles = new ArrayList<>(25);
    }

    public UUID getId() {
        return gameSessionID;
    }

    public void setId(UUID id) {
        this.gameSessionID = id;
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

    public boolean isInactive(Duration maxIdle) {
        if (updatedAt == null) return false;
        return updatedAt.isBefore(Instant.now().minus(maxIdle));
    }
}
