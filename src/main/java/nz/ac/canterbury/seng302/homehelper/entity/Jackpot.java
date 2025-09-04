package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.Instant;

/**
 * This is a single entity class to hold the jackpot amount
 */
@Entity
@Table(name = "jackpot",
        indexes = {@Index(name = "uk_jackpot_singleton", columnList = "singleton_key", unique = true)})
public class Jackpot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Enforce a single logical row (“GLOBAL_JACKPOT”) at the DB level
     */
    @Column(name = "singleton_key", nullable = false, updatable = false, unique = true)
    private String singletonKey = "GLOBAL_JACKPOT";

    @Column(name = "amount", nullable = false, precision = 23, scale = 2)
    private BigDecimal amount;

    /**
     * This column here is to make sure the jackpot maintains consistent.
     * While using it, each transaction that reads jackpot data holds the value of the version property. (when fetching)
     * Before the transaction wants to make an update, it checks the version property again. (calling .update() or .save())
     * If the value has changed in the meantime, an OptimisticLockException is thrown.
     * Otherwise, the transaction commits the update and increments a value version property.
     * <p>
     * DO NOT SET THE VALUE, SPRING JPA WILL HANDLE THE AUTOMATED SETTING
     */
    @Version
    private long version;

    @Column(name = "updated_at", nullable = false)
    private Timestamp updatedAt = Timestamp.from(Instant.now());

    protected Jackpot() {
    }

    public Jackpot(BigDecimal initialAmount) {
        this.amount = initialAmount.setScale(2, RoundingMode.FLOOR);
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount.setScale(2, RoundingMode.FLOOR);
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount.setScale(2, RoundingMode.FLOOR);
        this.updatedAt = Timestamp.from(Instant.now());
    }

    public long getVersion() {
        return version;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public String getSingletonKey() {
        return singletonKey;
    }

    /**
     * Add (or subtract if negative).
     */
    public void add(BigDecimal delta) {
        if (delta == null) {
            return;
        }
        delta = delta.setScale(2, RoundingMode.FLOOR);
        this.amount = this.amount.add(delta);
        if (this.amount.compareTo(BigDecimal.ZERO) < 0) {
            this.amount = BigDecimal.ZERO.setScale(2, RoundingMode.FLOOR);
        }
        this.updatedAt = Timestamp.from(Instant.now());
    }

}
